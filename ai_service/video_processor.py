"""
Drone Aerial Video & Image Processing Pipeline
Canonical GitHub Reference: https://github.com/ultralytics/ultralytics
Canonical GitHub Reference: https://github.com/opencv/opencv
Canonical GitHub Reference: https://github.com/ifzhang/ByteTrack

Asynchronous processing of prerecorded aerial drone video footage and aerial imagery:
1. Validates and extracts media metadata (duration, FPS, resolution).
2. Samples frames at configurable intervals.
3. Detects multi-class objects (people, vehicles, infrastructure/road obstructions) using YOLOv8 + OpenCV.
4. Tracks persistent object identities across frames with ByteTrack.
5. Photogrammetrically calculates ground GPS coordinates using drone telemetry.
6. Assesses observable indicators (rescue indicators, flood isolation).
7. Renders annotated visualization frames and generates mission summary reports.
"""

import os
import time
import math
import threading
import cv2
import numpy as np

from yolo_detector import detect_raw_objects
from tracker import ByteTracker
from georeferencing import estimate_ground_coordinates
from rescue_assessment import assess_observable_indicators

MISSIONS_DIR = os.path.join(os.path.dirname(__file__), "missions_data")
os.makedirs(MISSIONS_DIR, exist_ok=True)

class DroneVideoPipeline:
    def __init__(self):
        self.missions = {}
        self.lock = threading.Lock()

    def create_mission(self, mission_id, name, description, media_path, telemetry=None, media_type="video"):
        mission = {
            "mission_id": mission_id,
            "name": name or f"Aerial Search Mission {mission_id}",
            "description": description or "Aerial reconnaissance survey",
            "media_path": media_path,
            "media_type": media_type,
            "telemetry": telemetry or {},
            "status": "PENDING",
            "progress": 0,
            "error": None,
            "created_at": time.strftime("%Y-%m-%d %H:%M:%S"),
            "completed_at": None,
            "video_metadata": {},
            "annotated_frames": [],
            "unique_tracks": [],
            "summary": {
                "total_frames_sampled": 0,
                "total_raw_detections": 0,
                "unique_persons_count": 0,
                "unique_vehicles_count": 0,
                "unique_obstructions_count": 0,
                "critical_cases_count": 0,
                "georeferenced_count": 0
            }
        }
        with self.lock:
            self.missions[mission_id] = mission
        return mission

    def start_mission_async(self, mission_id):
        t = threading.Thread(target=self._process_mission, args=(mission_id,), daemon=True)
        t.start()

    def get_mission(self, mission_id):
        with self.lock:
            return self.missions.get(mission_id)

    def list_missions(self):
        with self.lock:
            return [
                {
                    "mission_id": m["mission_id"],
                    "name": m["name"],
                    "description": m["description"],
                    "status": m["status"],
                    "progress": m["progress"],
                    "media_type": m["media_type"],
                    "created_at": m["created_at"],
                    "unique_tracks_count": len(m["unique_tracks"]),
                    "critical_count": m["summary"].get("critical_cases_count", 0)
                }
                for m in self.missions.values()
            ]

    def update_detection_action(self, mission_id, candidate_id, action, admin_notes=None):
        with self.lock:
            mission = self.missions.get(mission_id)
            if not mission:
                return False, "Mission not found"
            for t in mission["unique_tracks"]:
                if str(t.get("track_id")) == str(candidate_id) or str(t.get("candidate_id")) == str(candidate_id):
                    if action == "verify":
                        t["verification_status"] = "Verified"
                    elif action == "reject":
                        t["verification_status"] = "Rejected"
                    elif action == "false_positive":
                        t["verification_status"] = "False Positive"
                    elif action == "rescue":
                        t["verification_status"] = "Rescue Incident Dispatched"
                    if admin_notes:
                        t["admin_notes"] = admin_notes
                    return True, "Updated successfully"
        return False, "Candidate not found"

    def _process_mission(self, mission_id):
        mission = self.get_mission(mission_id)
        if not mission:
            return

        mission["status"] = "PROCESSING"
        mission["progress"] = 5

        media_path = mission["media_path"]
        telemetry = mission["telemetry"]
        mission_output_dir = os.path.join(MISSIONS_DIR, mission_id)
        os.makedirs(mission_output_dir, exist_ok=True)

        try:
            tracker = ByteTracker(track_thresh=0.25, match_thresh=0.20, max_time_lost=20)
            annotated_frames_rel = []
            total_raw_detections = 0

            is_video = mission["media_type"] == "video"

            if is_video:
                cap = cv2.VideoCapture(media_path)
                if not cap.isOpened():
                    # Fallback to image decode if video format unsupported
                    img = cv2.imread(media_path)
                    if img is None:
                        raise ValueError("Unable to open media file with OpenCV VideoCapture or ImageReader.")
                    is_video = False
                else:
                    fps = cap.get(cv2.CAP_PROP_FPS) or 25.0
                    total_frames = int(cap.get(cv2.CAP_PROP_FRAME_COUNT) or 1)
                    width = int(cap.get(cv2.CAP_PROP_FRAME_WIDTH) or 960)
                    height = int(cap.get(cv2.CAP_PROP_FRAME_HEIGHT) or 540)
                    duration_sec = round(total_frames / max(1.0, fps), 1)

                    mission["video_metadata"] = {
                        "fps": round(fps, 1),
                        "total_frames": total_frames,
                        "duration_seconds": duration_sec,
                        "resolution": f"{width}x{height}",
                        "width": width,
                        "height": height
                    }

                    # Sample 1 frame every second (or at least 5 frames total)
                    sample_step = max(1, int(fps * 1.0))
                    if total_frames / sample_step > 40:
                        sample_step = max(1, total_frames // 40)

                    frame_idx = 0
                    sampled_count = 0

                    while cap.isOpened():
                        ret, frame = cap.read()
                        if not ret:
                            break

                        if frame_idx % sample_step == 0:
                            timestamp_sec = frame_idx / fps
                            raw_dets = detect_raw_objects(frame, conf_thresh=0.25)
                            total_raw_detections += len(raw_dets)

                            active_tracks = tracker.update(raw_dets, frame_idx=sampled_count, timestamp_sec=timestamp_sec)

                            # Annotate frame
                            annotated_frame = self._annotate_frame(frame.copy(), active_tracks)
                            frame_filename = f"frame_{sampled_count:04d}.jpg"
                            frame_save_path = os.path.join(mission_output_dir, frame_filename)
                            cv2.imwrite(frame_save_path, annotated_frame)
                            annotated_frames_rel.append(f"/api/aerial/missions/{mission_id}/frames/{frame_filename}")

                            sampled_count += 1
                            progress = min(90, 10 + int((frame_idx / max(1, total_frames)) * 80))
                            mission["progress"] = progress

                        frame_idx += 1

                    cap.release()
                    mission["summary"]["total_frames_sampled"] = sampled_count

            if not is_video:
                # Process single image
                img = cv2.imread(media_path)
                if img is None:
                    raise ValueError("Cannot read image file")
                h, w = img.shape[:2]
                mission["video_metadata"] = {
                    "fps": 1.0,
                    "total_frames": 1,
                    "duration_seconds": 1.0,
                    "resolution": f"{w}x{h}",
                    "width": w,
                    "height": h
                }
                raw_dets = detect_raw_objects(img, conf_thresh=0.25)
                total_raw_detections += len(raw_dets)
                active_tracks = tracker.update(raw_dets, frame_idx=0, timestamp_sec=0.0)

                annotated_frame = self._annotate_frame(img.copy(), active_tracks)
                frame_filename = "frame_0000.jpg"
                frame_save_path = os.path.join(mission_output_dir, frame_filename)
                cv2.imwrite(frame_save_path, annotated_frame)
                annotated_frames_rel.append(f"/api/aerial/missions/{mission_id}/frames/{frame_filename}")
                mission["summary"]["total_frames_sampled"] = 1

            mission["progress"] = 92
            w = mission["video_metadata"].get("width", 960)
            h = mission["video_metadata"].get("height", 540)

            # Aggregate all unique tracks across the video
            unique_tracks_objs = tracker.get_all_unique_tracks()
            formatted_tracks = []
            persons_count = 0
            vehicles_count = 0
            obstructions_count = 0
            critical_count = 0
            georeferenced_count = 0

            for t in unique_tracks_objs:
                x1, y1, x2, y2 = t.bbox
                norm_center_x = ((x1 + x2) / 2.0) / float(max(1, w))
                norm_center_y = ((y1 + y2) / 2.0) / float(max(1, h))

                coords = estimate_ground_coordinates(
                    telemetry.get("drone_lat"),
                    telemetry.get("drone_lng"),
                    telemetry.get("altitude_m"),
                    telemetry.get("heading_deg"),
                    telemetry.get("pitch_deg"),
                    norm_center_x,
                    norm_center_y
                )

                if coords.get("lat") is not None:
                    georeferenced_count += 1

                assessment = assess_observable_indicators({
                    "surrounded_by_water": (t.category == "person" and telemetry.get("near_water", False)),
                    "on_rooftop": (t.category == "person" and norm_center_y < 0.45),
                    "debris_proximity": (t.category in ("person", "road obstruction")),
                    "in_water_current": (t.category == "person" and telemetry.get("flood_sector", False))
                })

                if assessment["severity"] == "critical":
                    critical_count += 1

                cat = t.category.lower()
                if cat == "person":
                    persons_count += 1
                elif cat in ("car", "truck", "bus", "motorcycle", "bicycle", "boat"):
                    vehicles_count += 1
                else:
                    obstructions_count += 1

                duration = round(t.last_seen_sec - t.first_seen_sec + 0.5, 1)

                formatted_tracks.append({
                    "candidate_id": t.track_id,
                    "track_id": f"BT-{100 + t.track_id}",
                    "category": t.category,
                    "confidence": round(t.max_score, 2),
                    "bbox": [x1, y1, x2, y2],
                    "first_seen_sec": t.first_seen_sec,
                    "last_seen_sec": t.last_seen_sec,
                    "duration_sec": duration,
                    "estimated_lat": coords.get("lat"),
                    "estimated_lng": coords.get("lng"),
                    "accuracy_m": coords.get("accuracy_m"),
                    "geolocation_status": coords.get("status"),
                    "indicators": assessment["indicators"],
                    "severity": assessment["severity"],
                    "review_priority": assessment["suggested_review_priority"],
                    "verification_status": "Awaiting Review",
                    "admin_notes": ""
                })

            mission["annotated_frames"] = annotated_frames_rel
            mission["unique_tracks"] = formatted_tracks
            mission["summary"] = {
                "total_frames_sampled": mission["summary"]["total_frames_sampled"],
                "total_raw_detections": total_raw_detections,
                "unique_persons_count": persons_count,
                "unique_vehicles_count": vehicles_count,
                "unique_obstructions_count": obstructions_count,
                "critical_cases_count": critical_count,
                "georeferenced_count": georeferenced_count
            }
            mission["progress"] = 100
            mission["status"] = "COMPLETED"
            mission["completed_at"] = time.strftime("%Y-%m-%d %H:%M:%S")

        except Exception as e:
            mission["status"] = "FAILED"
            mission["error"] = str(e)
            mission["progress"] = 0

    def _annotate_frame(self, frame, tracks):
        """Draws bounding boxes and metadata overlays on the frame."""
        for t in tracks:
            bbox = t['bbox']
            x1, y1, x2, y2 = bbox
            cat = t.get('category', 'person')
            score = t.get('score', 0.5)
            tid = t.get('track_id', 1)

            # Colors (BGR)
            if cat == 'person':
                color = (0, 0, 230)  # Red
            elif cat in ('car', 'truck', 'bus', 'boat'):
                color = (235, 100, 37)  # Blue
            else:
                color = (0, 180, 240)  # Amber

            cv2.rectangle(frame, (x1, y1), (x2, y2), color, 2)
            label = f"{cat.upper()} #{tid} ({int(score*100)}%)"
            t_size = cv2.getTextSize(label, cv2.FONT_HERSHEY_SIMPLEX, 0.45, 1)[0]
            cv2.rectangle(frame, (x1, max(0, y1 - 18)), (x1 + t_size[0] + 4, max(0, y1)), color, -1)
            cv2.putText(frame, label, (x1 + 2, max(12, y1 - 4)), cv2.FONT_HERSHEY_SIMPLEX, 0.45, (255, 255, 255), 1)

        return frame

# Global pipeline instance
drone_pipeline = DroneVideoPipeline()
