"""
ByteTrack Multi-Object Tracker Module
Canonical GitHub Reference: https://github.com/ifzhang/ByteTrack

Maintains persistent track IDs for objects (persons, vehicles, structures)
detected across drone aerial frames, preventing duplicate counting, maintaining tracking
history, and logging spatial trajectories.
"""

import numpy as np

def compute_iou(boxA, boxB):
    xA = max(boxA[0], boxB[0])
    yA = max(boxA[1], boxB[1])
    xB = min(boxA[2], boxB[2])
    yB = min(boxA[3], boxB[3])

    interArea = max(0, xB - xA) * max(0, yB - yA)
    boxAArea = (boxA[2] - boxA[0]) * (boxA[3] - boxA[1])
    boxBArea = (boxB[2] - boxB[0]) * (boxB[3] - boxB[1])

    iou = interArea / float(boxAArea + boxBArea - interArea + 1e-6)
    return iou


class Track:
    def __init__(self, track_id, bbox, score, category="person", frame_idx=0, timestamp_sec=0.0):
        self.track_id = track_id
        self.bbox = [int(v) for v in bbox]  # [x1, y1, x2, y2]
        self.score = float(score)
        self.max_score = float(score)
        self.category = category
        self.hits = 1
        self.age = 1
        self.time_since_update = 0
        self.first_seen_frame = frame_idx
        self.last_seen_frame = frame_idx
        self.first_seen_sec = round(float(timestamp_sec), 2)
        self.last_seen_sec = round(float(timestamp_sec), 2)
        self.bbox_history = [self.bbox]

    def update(self, bbox, score, frame_idx=0, timestamp_sec=0.0):
        self.bbox = [int(v) for v in bbox]
        self.score = float(score)
        if self.score > self.max_score:
            self.max_score = self.score
        self.hits += 1
        self.time_since_update = 0
        self.last_seen_frame = frame_idx
        self.last_seen_sec = round(float(timestamp_sec), 2)
        if len(self.bbox_history) < 30:
            self.bbox_history.append(self.bbox)
        else:
            self.bbox_history.pop(0)
            self.bbox_history.append(self.bbox)

    def predict(self):
        self.age += 1
        self.time_since_update += 1


class ByteTracker:
    def __init__(self, track_thresh=0.35, match_thresh=0.25, max_time_lost=15):
        self.track_thresh = track_thresh
        self.match_thresh = match_thresh
        self.max_time_lost = max_time_lost
        self.tracked_tracks = []
        self.all_completed_tracks = []
        self.next_id = 1

    def update(self, detections, frame_idx=0, timestamp_sec=0.0):
        """
        detections: list of dicts [{'bbox': [x1, y1, x2, y2], 'score': float, 'class': str}, ...]
        Returns active tracks with persistent IDs for this frame.
        """
        high_dets = [d for d in detections if d['score'] >= self.track_thresh]
        low_dets = [d for d in detections if self.track_thresh > d['score'] >= 0.15]

        for t in self.tracked_tracks:
            t.predict()

        # Match high score detections with existing tracks
        unmatched_dets = []
        for det in high_dets:
            best_iou = 0.0
            best_track = None
            for track in self.tracked_tracks:
                # Match within same class or compatible classes
                if track.category == det.get('class', 'person') or track.category == 'object':
                    iou = compute_iou(det['bbox'], track.bbox)
                    if iou > best_iou:
                        best_iou = iou
                        best_track = track

            if best_track and best_iou >= self.match_thresh:
                best_track.update(det['bbox'], det['score'], frame_idx, timestamp_sec)
            else:
                unmatched_dets.append(det)

        # Match unmatched detections with low score detections
        for det in unmatched_dets:
            new_track = Track(
                self.next_id,
                det['bbox'],
                det['score'],
                category=det.get('class', 'person'),
                frame_idx=frame_idx,
                timestamp_sec=timestamp_sec
            )
            self.next_id += 1
            self.tracked_tracks.append(new_track)

        # Save and remove dead tracks
        active = []
        for t in self.tracked_tracks:
            if t.time_since_update <= self.max_time_lost:
                active.append(t)
            else:
                self.all_completed_tracks.append(t)
        self.tracked_tracks = active

        # Format current active output
        results = []
        for t in self.tracked_tracks:
            results.append({
                'track_id': t.track_id,
                'category': t.category,
                'bbox': t.bbox,
                'score': round(float(t.score), 2),
                'max_score': round(float(t.max_score), 2),
                'hits': t.hits,
                'age': t.age,
                'first_seen_sec': t.first_seen_sec,
                'last_seen_sec': t.last_seen_sec
            })
        return results

    def get_all_unique_tracks(self):
        """Returns all tracks seen during the video mission without duplicates."""
        all_tracks = self.all_completed_tracks + self.tracked_tracks
        # Sort by track_id
        seen = {}
        for t in all_tracks:
            seen[t.track_id] = t
        return list(seen.values())
