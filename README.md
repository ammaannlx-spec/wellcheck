# WellCheck – AI-Powered Disaster Response & Management Platform

> **Tagline:** Stay Informed. Stay Prepared. Stay Safe.

WellCheck is a comprehensive, functional, and responsive disaster response and management platform that integrates ground-level crowdsourced citizen reports, government hydrometeorological sensor feeds (IMD, CWC), geospatial routing (OSRM), and aerial drone computer vision (YOLOv8 + ByteTrack).

---

## 🏛 Portals Architecture

The platform provides two dedicated, independent portals:

1. **Citizen Portal:** Designed for the public to monitor live disaster maps, receive official alerts, submit georeferenced incident reports, find relief shelters, view weather & river water levels, follow safe evacuation routes, and track complaint statuses.
2. **Admin Operations Control Room:** Designed for district disaster coordinators, field officers, and administrators to review and cluster incidents, inspect AI-detected persons from drone footage, assign NDRF/SDRF rescue teams, broadcast CAP emergency alerts, and monitor external data feeds.

---

## 🚀 Canonical GitHub Repositories Reference

Each core capability is mapped to its canonical open-source reference (detailed in [`GITHUB_REPOSITORIES.md`](file:///c:/Users/amana/OneDrive/Desktop/pbl/GITHUB_REPOSITORIES.md)):

| Feature | Canonical Open-Source GitHub Repository | Integration Role |
| :--- | :--- | :--- |
| **Drone Person Detection** | [ultralytics/ultralytics](https://github.com/ultralytics/ultralytics) | YOLOv8/YOLOv11 aerial person detection |
| **Multi-Object Tracking** | [ifzhang/ByteTrack](https://github.com/ifzhang/ByteTrack) | Tracking detected candidates without duplicate counts |
| **NLP Report Clustering** | [scikit-learn/scikit-learn](https://github.com/scikit-learn/scikit-learn) | TF-IDF + DBSCAN spatio-semantic aggregation |
| **Emergency GIS Routing** | [Project-OSRM/osrm-backend](https://github.com/Project-OSRM/osrm-backend) | Evacuation route calculation avoiding hazard blockages |
| **Geocoding & Location** | [osm-search/Nominatim](https://github.com/osm-search/Nominatim) | OpenStreetMap geocoding for cities, areas & PIN codes |
| **Interactive Maps** | [Leaflet/Leaflet](https://github.com/Leaflet/Leaflet) | Lightweight GIS mapping with incident overlays |
| **Spatial Database** | [postgis/postgis](https://github.com/postgis/postgis) | PostgreSQL spatial indexing & radius queries |
| **Backend Enterprise Core** | [spring-projects/spring-boot](https://github.com/spring-projects/spring-boot) | Secure REST APIs, RBAC, audit logging |
| **Data Analytics** | [chartjs/Chart.js](https://github.com/chartjs/Chart.js) | Severity and incident distribution charts |

---

## 📁 Page Structure

Every feature has its own dedicated HTML page adhering strictly to the clean government portal visual design (light theme, navy headings, medium-blue buttons, subtle borders, soft shadows):

### Citizen Pages (17 Pages)
1. [`index.html`](file:///c:/Users/amana/OneDrive/Desktop/pbl/index.html) – Homepage with angled disaster hero panels, geocoding search, and GPS detection
2. [`login.html`](file:///c:/Users/amana/OneDrive/Desktop/pbl/login.html) – Citizen authentication
3. [`register.html`](file:///c:/Users/amana/OneDrive/Desktop/pbl/register.html) – Citizen registration with password strength meter
4. [`forgot-password.html`](file:///c:/Users/amana/OneDrive/Desktop/pbl/forgot-password.html) – Password recovery
5. [`citizen-dashboard.html`](file:///c:/Users/amana/OneDrive/Desktop/pbl/citizen-dashboard.html) – Local situational dashboard with mini-map and quick actions
6. [`citizen-map.html`](file:///c:/Users/amana/OneDrive/Desktop/pbl/citizen-map.html) – Interactive Leaflet disaster map with category filters
7. [`report-incident.html`](file:///c:/Users/amana/OneDrive/Desktop/pbl/report-incident.html) – Georeferenced incident reporting with map coordinate picker
8. [`my-reports.html`](file:///c:/Users/amana/OneDrive/Desktop/pbl/my-reports.html) – Complaint tracking table with reference numbers
9. [`report-details.html`](file:///c:/Users/amana/OneDrive/Desktop/pbl/report-details.html) – Detailed dossier and verification timeline
10. [`alerts.html`](file:///c:/Users/amana/OneDrive/Desktop/pbl/alerts.html) – Official public warnings filtered by severity
11. [`weather-water.html`](file:///c:/Users/amana/OneDrive/Desktop/pbl/weather-water.html) – 24h rainfall, river water levels vs danger mark, reservoir telemetry
12. [`roads-routes.html`](file:///c:/Users/amana/OneDrive/Desktop/pbl/roads-routes.html) – Safe route guidance bypassing reported flood blockages
13. [`relief-centres.html`](file:///c:/Users/amana/OneDrive/Desktop/pbl/relief-centres.html) – Operational shelter directory with capacity occupancy meters
14. [`safety-guides.html`](file:///c:/Users/amana/OneDrive/Desktop/pbl/safety-guides.html) – Multi-hazard safety guides (before/during/after)
15. [`notifications.html`](file:///c:/Users/amana/OneDrive/Desktop/pbl/notifications.html) – Citizen notification centre
16. [`about.html`](file:///c:/Users/amana/OneDrive/Desktop/pbl/about.html) – Platform mission, architecture, and disclaimer
17. [`contact.html`](file:///c:/Users/amana/OneDrive/Desktop/pbl/contact.html) – Emergency helplines (112, 1070) & contact form

### Admin Operations Pages (18 Pages)
1. [`admin-login.html`](file:///c:/Users/amana/OneDrive/Desktop/pbl/admin-login.html) – Restricted login for disaster coordinators & field officers
2. [`admin-dashboard.html`](file:///c:/Users/amana/OneDrive/Desktop/pbl/admin-dashboard.html) – Operations command room with KPI stats & Chart.js severity breakdown
3. [`admin-live-map.html`](file:///c:/Users/amana/OneDrive/Desktop/pbl/admin-live-map.html) – Fullscreen GIS operational command map
4. [`incident-management.html`](file:///c:/Users/amana/OneDrive/Desktop/pbl/incident-management.html) – Review, verify, adjust priority, and resolve incidents
5. [`citizen-reports.html`](file:///c:/Users/amana/OneDrive/Desktop/pbl/citizen-reports.html) – Citizen submission triage queue
6. [`ai-analysis.html`](file:///c:/Users/amana/OneDrive/Desktop/pbl/ai-analysis.html) – AI Report Clustering (DBSCAN) & transparent priority scoring
7. [`location-analysis.html`](file:///c:/Users/amana/OneDrive/Desktop/pbl/location-analysis.html) – 1km/2km/5km/10km radius tactical area assessment
8. [`aerial-search.html`](file:///c:/Users/amana/OneDrive/Desktop/pbl/aerial-search.html) – Drone AI person detection, ByteTrack tracking, and observable rescue indicators
9. [`admin-weather-water.html`](file:///c:/Users/amana/OneDrive/Desktop/pbl/admin-weather-water.html) – Telemetry station management and river danger thresholds
10. [`admin-roads-routes.html`](file:///c:/Users/amana/OneDrive/Desktop/pbl/admin-roads-routes.html) – Road status coordination & green corridor management
11. [`rescue-teams.html`](file:///c:/Users/amana/OneDrive/Desktop/pbl/rescue-teams.html) – NDRF, SDRF, and Civil Defence unit roster
12. [`rescue-assignment.html`](file:///c:/Users/amana/OneDrive/Desktop/pbl/rescue-assignment.html) – Mission dispatch console matching teams to critical incidents
13. [`admin-relief-centres.html`](file:///c:/Users/amana/OneDrive/Desktop/pbl/admin-relief-centres.html) – Shelter logistics and supply replenishment
14. [`admin-alerts.html`](file:///c:/Users/amana/OneDrive/Desktop/pbl/admin-alerts.html) – CAP broadcast console for issuing official warnings
15. [`data-sources.html`](file:///c:/Users/amana/OneDrive/Desktop/pbl/data-sources.html) – External integration health monitor (IMD, CWC, SEOC)
16. [`audit-log.html`](file:///c:/Users/amana/OneDrive/Desktop/pbl/audit-log.html) – Immutable governance log of all administrative actions
17. [`user-management.html`](file:///c:/Users/amana/OneDrive/Desktop/pbl/user-management.html) – Role-based access control (RBAC) user administration
18. [`admin-settings.html`](file:///c:/Users/amana/OneDrive/Desktop/pbl/admin-settings.html) – System configuration & AI detection confidence thresholds

---

## 🛠 Running the Application

For local configuration, copy `.env.example` to `.env` and supply your own database credentials. Keep the local file out of version control.

### Option A: Zero-Setup Static Browser Mode
All pages include embedded resilience fallbacks. Simply double-click [`index.html`](file:///c:/Users/amana/OneDrive/Desktop/pbl/index.html) or [`admin-dashboard.html`](file:///c:/Users/amana/OneDrive/Desktop/pbl/admin-dashboard.html) in any browser to immediately test all UI flows, Leaflet maps, and search queries.

### Option B: Run Java Spring Boot Backend
```powershell
$env:JAVA_HOME = "C:\Program Files\Java\jdk-26"
.\mvnw.cmd spring-boot:run
```
The application will boot on `http://localhost:8080/`, automatically serving both the REST APIs and static portal pages.

### Option C: Run Python AI Microservice
```powershell
python ai_service/main.py
```
The AI microservice will start on `http://localhost:8000/`.

### Option D: Full Multi-Container Docker Deployment
```bash
docker compose up --build
```
This launches:
- `wellcheck-db`: PostgreSQL 15 + PostGIS 3.3
- `wellcheck-ai`: Python FastAPI/Flask AI Microservice
- `wellcheck-backend`: Java Spring Boot Backend (Serving REST APIs & Static Frontends on port 8080)
