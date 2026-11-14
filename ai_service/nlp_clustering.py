"""
NLP Citizen Report Clustering & Deduplication Engine
Canonical GitHub Reference: https://github.com/scikit-learn/scikit-learn

Clusters crowdsourced citizen disaster reports sharing:
1. Spatial proximity (Haversine geographic distance within threshold e.g. 500m)
2. Semantic similarity (TF-IDF text representation of report descriptions)
3. Detects potential duplicate reports across citizens
"""

import math
from sklearn.feature_extraction.text import TfidfVectorizer
from sklearn.metrics.pairwise import cosine_similarity

def haversine_distance_meters(lat1, lon1, lat2, lon2):
    R = 6371000.0
    phi1 = math.radians(lat1)
    phi2 = math.radians(lat2)
    delta_phi = math.radians(lat2 - lat1)
    delta_lambda = math.radians(lon2 - lon1)

    a = math.sin(delta_phi / 2.0)**2 + math.cos(phi1) * math.cos(phi2) * math.sin(delta_lambda / 2.0)**2
    c = 2.0 * math.atan2(math.sqrt(a), math.sqrt(1.0 - a))
    return R * c

def cluster_reports(reports, max_distance_meters=600, min_text_similarity=0.25):
    """
    reports: list of dicts with:
    [{'id': ..., 'title': ..., 'description': ..., 'lat': ..., 'lng': ..., 'category': ...}]
    """
    if not reports:
        return []

    texts = [r.get('description', '') + " " + r.get('title', '') for r in reports]
    try:
        vec = TfidfVectorizer(stop_words='english', max_features=100)
        tfidf_matrix = vec.fit_transform(texts)
        sim_matrix = cosine_similarity(tfidf_matrix)
    except Exception:
        sim_matrix = [[1.0 if i == j else 0.5 for j in range(len(reports))] for i in range(len(reports))]

    clusters = []
    visited = set()

    for i, rep in enumerate(reports):
        if i in visited:
            continue

        cluster_members = [rep]
        visited.add(i)

        for j in range(i + 1, len(reports)):
            if j in visited:
                continue

            other = reports[j]
            dist = haversine_distance_meters(
                rep.get('lat', 12.97), rep.get('lng', 77.59),
                other.get('lat', 12.97), other.get('lng', 77.59)
            )

            sim = sim_matrix[i][j]
            same_cat = rep.get('category') == other.get('category')
            if dist <= max_distance_meters and (same_cat or sim >= min_text_similarity):
                cluster_members.append(other)
                visited.add(j)

        center_lat = sum(m.get('lat', 12.97) for m in cluster_members) / len(cluster_members)
        center_lng = sum(m.get('lng', 77.59) for m in cluster_members) / len(cluster_members)

        clusters.append({
            "cluster_id": f"CL-{100 + len(clusters) + 1}",
            "primary_category": cluster_members[0].get('category', 'Disaster Incident'),
            "title_summary": cluster_members[0].get('title', 'Aggregated Hazard Event'),
            "report_count": len(cluster_members),
            "center_lat": round(center_lat, 5),
            "center_lng": round(center_lng, 5),
            "radius_meters": round(min(max_distance_meters, 150 + len(cluster_members) * 40)),
            "confidence": round(min(0.98, 0.75 + len(cluster_members) * 0.04), 2),
            "reports": [m.get('id') for m in cluster_members]
        })

    return clusters

def detect_duplicates(reports, max_distance_meters=800, min_text_similarity=0.35):
    """
    Identifies pairs of reports likely describing the exact same event.
    Evaluates:
    - Spatial distance <= max_distance_meters
    - Semantic text similarity >= min_text_similarity
    - Category match
    """
    if len(reports) < 2:
        return []

    texts = [r.get('description', '') + " " + r.get('title', '') for r in reports]
    try:
        vec = TfidfVectorizer(stop_words='english', max_features=100)
        tfidf_matrix = vec.fit_transform(texts)
        sim_matrix = cosine_similarity(tfidf_matrix)
    except Exception:
        sim_matrix = [[1.0 if i == j else 0.0 for j in range(len(reports))] for i in range(len(reports))]

    duplicates = []
    for i in range(len(reports)):
        for j in range(i + 1, len(reports)):
            r1 = reports[i]
            r2 = reports[j]

            dist = haversine_distance_meters(
                r1.get('lat', 0.0), r1.get('lng', 0.0),
                r2.get('lat', 0.0), r2.get('lng', 0.0)
            )

            text_sim = float(sim_matrix[i][j])
            same_category = (r1.get('category') == r2.get('category'))

            is_duplicate = False
            score = 0.0

            if same_category and dist <= max_distance_meters:
                score = 0.5 * (1.0 - min(1.0, dist / max_distance_meters)) + 0.5 * text_sim
                if score >= 0.45 or text_sim >= min_text_similarity:
                    is_duplicate = True
            elif dist <= 200.0 and text_sim >= 0.3:
                score = 0.7 * text_sim + 0.3
                is_duplicate = True

            if is_duplicate:
                duplicates.append({
                    "primary_id": r1.get('id'),
                    "duplicate_id": r2.get('id'),
                    "primary_title": r1.get('title'),
                    "duplicate_title": r2.get('title'),
                    "category": r1.get('category'),
                    "distance_meters": round(dist, 1),
                    "text_similarity": round(text_sim, 2),
                    "confidence": round(min(0.99, score + 0.2), 2),
                    "recommendation": "Merge into primary incident and link secondary report"
                })

    return duplicates
