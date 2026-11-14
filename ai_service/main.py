"""
WellCheck AI Microservice
Comprehensive Computer Vision, Tracking, NLP Clustering & Deduplication API
"""

import sys
import os
import json
import time

# Ensure local module imports work
sys.path.insert(0, os.path.dirname(__file__))

from yolo_detector import detect_persons_in_frame
from nlp_clustering import cluster_reports, detect_duplicates
from priority_model import compute_priority
from georeferencing import estimate_ground_coordinates
from video_processor import drone_pipeline, MISSIONS_DIR

from flask import Flask, request, jsonify, send_from_directory

app = Flask(__name__)

# Directory for uploaded drone mission media
UPLOAD_FOLDER = os.path.join(os.path.dirname(__file__), "uploaded_media")
os.makedirs(UPLOAD_FOLDER, exist_ok=True)

@app.after_request
def after_request(response):
    response.headers.add('Access-Control-Allow-Origin', '*')
    response.headers.add('Access-Control-Allow-Headers', 'Content-Type,Authorization')
    response.headers.add('Access-Control-Allow-Methods', 'GET,PUT,POST,DELETE,OPTIONS,PATCH')
    return response

@app.route('/ai/health', methods=['GET', 'OPTIONS'])
def health():
    if request.method == 'OPTIONS': return jsonify({})
    return jsonify({
        "status": "healthy",
        "service": "WellCheck AI Microservice",
        "version": "1.1.0",
        "engine": "Ultralytics YOLOv8 + OpenCV 5 + ByteTrack + NLP Clustering"
    })

# ─── Drone Aerial Missions API ────────────────────────────────────────

@app.route('/ai/drone/upload-mission', methods=['POST', 'OPTIONS'])
def upload_drone_mission():
    if request.method == 'OPTIONS': return jsonify({})
    file = request.files.get('file')
    if not file or not file.filename:
        return jsonify({"error": "No media file provided"}), 400

    mission_name = request.form.get('name')
    description = request.form.get('description')
    telemetry_raw = request.form.get('telemetry_json')
    telemetry = {}
    if telemetry_raw:
        try:
            telemetry = json.loads(telemetry_raw)
        except Exception:
            pass

    # Determine media type
    ext = file.filename.rsplit('.', 1)[-1].lower() if '.' in file.filename else ''
    is_video = ext in ('mp4', 'avi', 'mov', 'mkv', 'webm')
    media_type = "video" if is_video else "image"

    mission_id = f"MIS-{int(time.time() * 1000) % 1000000:06d}"
    save_path = os.path.join(UPLOAD_FOLDER, f"{mission_id}_{file.filename}")
    file.save(save_path)

    mission = drone_pipeline.create_mission(
        mission_id=mission_id,
        name=mission_name,
        description=description,
        media_path=save_path,
        telemetry=telemetry,
        media_type=media_type
    )

    # Start asynchronous background processing
    drone_pipeline.start_mission_async(mission_id)

    return jsonify({
        "mission_id": mission_id,
        "name": mission["name"],
        "status": "PROCESSING",
        "progress": 5,
        "message": "Drone mission received; asynchronous OpenCV + YOLOv8 pipeline initiated"
    })

@app.route('/ai/drone/missions', methods=['GET', 'OPTIONS'])
def list_drone_missions():
    if request.method == 'OPTIONS': return jsonify([])
    return jsonify(drone_pipeline.list_missions())

@app.route('/ai/drone/mission/<mission_id>/status', methods=['GET', 'OPTIONS'])
def get_mission_status(mission_id):
    if request.method == 'OPTIONS': return jsonify({})
    mission = drone_pipeline.get_mission(mission_id)
    if not mission:
        return jsonify({"error": "Mission not found"}), 404
    return jsonify({
        "mission_id": mission_id,
        "status": mission["status"],
        "progress": mission["progress"],
        "error": mission.get("error"),
        "total_tracks": len(mission["unique_tracks"]),
        "summary": mission.get("summary", {})
    })

@app.route('/ai/drone/mission/<mission_id>/results', methods=['GET', 'OPTIONS'])
def get_mission_results(mission_id):
    if request.method == 'OPTIONS': return jsonify({})
    mission = drone_pipeline.get_mission(mission_id)
    if not mission:
        return jsonify({"error": "Mission not found"}), 404
    return jsonify({
        "mission_id": mission["mission_id"],
        "name": mission["name"],
        "description": mission["description"],
        "status": mission["status"],
        "media_type": mission["media_type"],
        "video_metadata": mission["video_metadata"],
        "telemetry": mission["telemetry"],
        "unique_tracks": mission["unique_tracks"],
        "annotated_frames": mission["annotated_frames"],
        "summary": mission["summary"]
    })

@app.route('/ai/drone/mission/<mission_id>/action', methods=['POST', 'OPTIONS'])
def action_detection(mission_id):
    if request.method == 'OPTIONS': return jsonify({})
    data = request.get_json(silent=True) or {}
    candidate_id = data.get('candidate_id')
    action = data.get('action') # verify, reject, false_positive, rescue
    notes = data.get('notes')
    ok, msg = drone_pipeline.update_detection_action(mission_id, candidate_id, action, notes)
    if not ok:
        return jsonify({"error": msg}), 400
    return jsonify({"status": "success", "message": msg})

@app.route('/ai/drone/mission/<mission_id>/frames/<filename>', methods=['GET'])
def get_mission_frame(mission_id, filename):
    folder = os.path.join(MISSIONS_DIR, mission_id)
    return send_from_directory(folder, filename)

# Direct single-frame detection
@app.route('/ai/detect-drone-frame', methods=['POST', 'OPTIONS'])
def detect_drone():
    if request.method == 'OPTIONS': return jsonify({})
    telemetry = None
    telemetry_raw = request.form.get('telemetry_json')
    if telemetry_raw:
        try: telemetry = json.loads(telemetry_raw)
        except Exception: pass

    file = request.files.get('file')
    content = file.read() if file else b""
    result = detect_persons_in_frame(content, telemetry)
    return jsonify(result)

# ─── NLP Report Clustering & Deduplication API ───────────────────────

@app.route('/ai/cluster-reports', methods=['POST', 'OPTIONS'])
def cluster_api():
    if request.method == 'OPTIONS': return jsonify({})
    data = request.get_json(silent=True) or {}
    reports = data.get('reports', [])
    if not reports:
        return jsonify({
            "status": "success",
            "total_reports_processed": 0,
            "clusters_formed": 0,
            "clusters": []
        })
    clusters = cluster_reports(reports)
    return jsonify({
        "status": "success",
        "total_reports_processed": len(reports),
        "clusters_formed": len(clusters),
        "clusters": clusters
    })

@app.route('/ai/detect-duplicates', methods=['POST', 'OPTIONS'])
def duplicate_api():
    if request.method == 'OPTIONS': return jsonify([])
    data = request.get_json(silent=True) or {}
    reports = data.get('reports', [])
    return jsonify(detect_duplicates(reports))

@app.route('/ai/score-priority', methods=['POST', 'OPTIONS'])
def score_priority():
    if request.method == 'OPTIONS': return jsonify({})
    data = request.get_json(silent=True) or {}
    return jsonify(compute_priority(data))

@app.route('/ai/priorities', methods=['GET', 'POST', 'OPTIONS'])
def get_priorities():
    if request.method == 'OPTIONS': return jsonify([])
    data = request.get_json(silent=True) or {}
    incidents = data.get('incidents', [])
    results = []
    for inc in incidents:
        scored = compute_priority(inc)
        results.append({
            "incident_id": inc.get("id"),
            "category": inc.get("category"),
            "priority": scored["priority"],
            "score": scored["score"],
            "recommended_action": scored["recommended_action"],
            "rationale": scored["rationale"]
        })
    return jsonify(results)

if __name__ == "__main__":
    app.run(host="0.0.0.0", port=8000, debug=False)
