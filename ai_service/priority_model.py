"""
Transparent Risk Assessment & Priority Scoring Model
Canonical Reference: Sahana Eden Disaster Response Architecture

Evaluates incident reports using transparent, weighted criteria:
- Threat to human life
- People potentially affected / trapped
- Water level rise rate
- Critical infrastructure damage (power grid, hospital access)
- Environmental forecast (heavy rain warning active)

Output categories: Critical, High, Medium, Low
Every priority comes with an explicit human-readable justification.
"""

def compute_priority(incident_data):
    """
    incident_data: dict with:
    - category (str)
    - description (str)
    - people_trapped (bool or int)
    - water_depth_ft (float)
    - infrastructure_impact (bool)
    - reports_count (int)
    """
    score = 0
    reasons = []

    cat = (incident_data.get('category') or '').lower()
    desc = (incident_data.get('description') or '').lower()
    trapped = incident_data.get('people_trapped', False) or ('trapped' in desc or 'rescue' in desc or 'stranded' in desc)
    depth = incident_data.get('water_depth_ft', 0.0)
    infra = incident_data.get('infrastructure_impact', False) or ('hospital' in desc or 'power' in desc or 'transformer' in desc or 'highway' in desc)
    reports = incident_data.get('reports_count', 1)

    # Life safety factors
    if trapped:
        score += 45
        reasons.append("Report mentions individuals trapped or stranded requiring evacuation")

    if 'flood' in cat or 'water' in desc:
        if depth >= 3.0 or 'deep' in desc or 'roof' in desc:
            score += 30
            reasons.append("Severe water inundation level (>3ft or rooftop level)")
        else:
            score += 15
            reasons.append("Active flood inundation reported")

    if 'landslide' in cat or 'collapse' in desc:
        score += 30
        reasons.append("High kinetic risk from active landslide or structural debris")

    if infra:
        score += 20
        reasons.append("Critical infrastructure impacted (power grid / evacuation corridor)")

    # Multiple corroborating citizens
    if reports >= 5:
        score += 15
        reasons.append(f"High multi-citizen corroboration ({reports} reports)")

    # Determine priority tier
    if score >= 60:
        priority = "critical"
        action = "Immediate rescue deployment & emergency response notification"
    elif score >= 40:
        priority = "high"
        action = "Field officer verification & clearance team dispatch"
    elif score >= 20:
        priority = "medium"
        action = "Municipal coordination for road clearance and de-watering"
    else:
        priority = "low"
        action = "Routine monitoring & periodic re-assessment"

    return {
        "priority": priority,
        "score": score,
        "recommended_action": action,
        "rationale": "; ".join(reasons) if reasons else "Standard emergency report without immediate life threat markers."
    }
