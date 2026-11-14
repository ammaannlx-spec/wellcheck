# WellCheck – Feature to Canonical GitHub Repositories Architecture Map

This document attaches each feature of the **WellCheck AI-Powered Disaster Response & Management Platform** to its canonical, production-grade open-source GitHub repository and integration architecture.

---

## 1. Aerial Person Detection (YOLO & OpenCV)
- **Primary GitHub Repository:** [ultralytics/ultralytics](https://github.com/ultralytics/ultralytics) (YOLOv8 / YOLOv11)
  - *Secondary / Alternative:* [WongKinYiu/yolov7](https://github.com/WongKinYiu/yolov7)
- **Feature in WellCheck:** Aerial search module (`aerial-search.html`, `ai_service/yolo_detector.py`)
- **Integration Role:** Processes incoming drone video frames, identifies persons in challenging aerial perspectives, draws calibrated bounding boxes with confidence scores.
- **Microservice Layer:** Python REST endpoint `/ai/detect-drone-frame`.

---

## 2. Multi-Object Tracking Across Drone Frames (ByteTrack)
- **Primary GitHub Repository:** [ifzhang/ByteTrack](https://github.com/ifzhang/ByteTrack)
  - *Secondary / Alternative:* [nwojke/deep_sort](https://github.com/nwojke/deep_sort)
- **Feature in WellCheck:** Continuous person tracking without duplicate counts (`ai_service/tracker.py`)
- **Integration Role:** Associates low-score and high-score bounding boxes across video frames using motion model (Kalman filter) and bipartite matching (Hungarian algorithm), ensuring persistent candidate IDs (`Candidate 01`, `Candidate 02`).

---

## 3. Computer Vision & Frame Extraction (OpenCV)
- **Primary GitHub Repository:** [opencv/opencv-python](https://github.com/opencv/opencv-python)
- **Feature in WellCheck:** Video decoding, frame rendering, cropped candidate extraction (`ai_service/yolo_detector.py`)
- **Integration Role:** Extracts video frames, crops detection regions for verification cards, annotates video stream with telemetry overlays.

---

## 4. NLP Report Clustering & Duplicate Detection
- **Primary GitHub Repository:** [scikit-learn/scikit-learn](https://github.com/scikit-learn/scikit-learn) (TF-IDF, DBSCAN, Agglomerative Clustering)
  - *Semantic / Transformer Embeddings Alternative:* [UKPLab/sentence-transformers](https://github.com/UKPLab/sentence-transformers)
- **Feature in WellCheck:** Citizen report clustering & deduplication (`ai-analysis.html`, `ai_service/nlp_clustering.py`)
- **Integration Role:** Clusters semantic descriptions of emergency incidents within spatio-temporal thresholds (e.g. 15 citizens reporting water rise within 500m are aggregated into an Incident Cluster).

---

## 5. Transparent Disaster Risk Assessment & Priority Scoring
- **Primary GitHub Repository:** [SahanaSoftwareFoundation/eden](https://github.com/SahanaSoftwareFoundation/eden) (Sahana Eden Disaster Management System)
  - *Secondary Reference:* [ushahidi/platform](https://github.com/ushahidi/platform)
- **Feature in WellCheck:** Transparent priority queue (`Critical`, `High`, `Medium`, `Low`) with human-readable rationale (`ai_service/priority_model.py`, `ai-analysis.html`).
- **Integration Role:** Evaluates life-safety risks, infrastructure vulnerability, water-level spikes, road accessibility to generate transparent, auditable response priorities.

---

## 6. Drone Telemetry & Georeferencing
- **Primary GitHub Repository:** [OpenDroneMap/WebODM](https://github.com/OpenDroneMap/WebODM)
  - *Telemetry Geolocation Math Reference:* [dronekit/dronekit-python](https://github.com/dronekit/dronekit-python)
- **Feature in WellCheck:** Ground position estimation from drone camera pitch, yaw, altitude, and GPS (`ai_service/georeferencing.py`).
- **Integration Role:** Translates image coordinate offsets `(x, y)` to real-world WGS84 `(lat, lng)` coordinates, calculating estimated margin of error.

---

## 7. Interactive GIS Maps (Leaflet.js)
- **Primary GitHub Repository:** [Leaflet/Leaflet](https://github.com/Leaflet/Leaflet)
- **Feature in WellCheck:** Citizen Live Map (`citizen-map.html`), Admin Control Map (`admin-live-map.html`), Mini-maps.
- **Integration Role:** Lightweight, zero-framework interactive maps rendering OpenStreetMap tiles, disaster hazard polygons, incident markers, and relief centre clusters.

---

## 8. Road Conditions & Emergency Routing (OSRM)
- **Primary GitHub Repository:** [Project-OSRM/osrm-backend](https://github.com/Project-OSRM/osrm-backend)
  - *Frontend Leaflet Integration:* [perliedman/leaflet-routing-machine](https://github.com/perliedman/leaflet-routing-machine)
- **Feature in WellCheck:** Roads & Routes (`roads-routes.html`, `admin-roads-routes.html`)
- **Integration Role:** Computes viable transit paths avoiding reported flood blockages, fallen trees, and landslides to ensure safe evacuation and rescue vehicle routing.

---

## 9. Geocoding & Reverse Geocoding (Nominatim / OpenStreetMap)
- **Primary GitHub Repository:** [osm-search/Nominatim](https://github.com/osm-search/Nominatim)
- **Feature in WellCheck:** City, district, locality, and PIN code search across citizen and admin portals (`js/app.js`).
- **Integration Role:** Converts freeform text addresses into precise geographical coordinates and reverses GPS coordinates into friendly locality names.

---

## 10. Spatial Relational Database (PostgreSQL + PostGIS)
- **Primary GitHub Repository:** [postgis/postgis](https://github.com/postgis/postgis)
  - *ORM Integration:* [hibernate/hibernate-spatial](https://github.com/hibernate/hibernate-orm/tree/main/hibernate-spatial)
- **Feature in WellCheck:** Backend spatial indexing, radius queries (`ST_DWithin`, `ST_Distance`) for 1km/2km/5km/10km location analysis.
- **Integration Role:** Stores incident locations, relief centers, road blockages, and drone candidate detections with fast spatial indexing.

---

## 11. Backend Enterprise Core (Java Spring Boot)
- **Primary GitHub Repository:** [spring-projects/spring-boot](https://github.com/spring-projects/spring-boot)
  - *Security Layer:* [spring-projects/spring-security](https://github.com/spring-projects/spring-security)
  - *Data Layer:* [spring-projects/spring-data-jpa](https://github.com/spring-projects/spring-data-jpa)
- **Feature in WellCheck:** Main application backend (`backend/`), REST endpoints, RBAC, audit logging, session security.
- **Integration Role:** Coordinates business logic, enforces role-based access for citizens and administrators, maintains immutable audit trails, and proxies AI tasks.

---

## 12. Real-time Dashboard Analytics (Chart.js)
- **Primary GitHub Repository:** [chartjs/Chart.js](https://github.com/chartjs/Chart.js)
- **Feature in WellCheck:** Admin Control Room KPI breakdowns, severity distributions, rainfall trends (`admin-dashboard.html`).
- **Integration Role:** Visualizes disaster severity distributions, report submission trends, and rescue team allocations.
