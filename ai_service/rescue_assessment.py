"""
Observable Rescue-Need Assessment Module
Analyzes contextual visual and spatial cues to highlight observable indicators
for emergency coordinators:
- Person on rooftop surrounded by floodwater
- Person in isolated area
- Person in dangerous-looking water
- Person near debris or collapsed structures
- Person visibly signalling for help

DISCLAIMER: AI only flags observable risk indicators; it does not claim to diagnose
medical status or autonomously determine definitive rescue need without coordinator review.
"""

def assess_observable_indicators(detection_context):
    """
    detection_context: dict containing contextual visual attributes:
    - surrounded_by_water (bool)
    - on_rooftop (bool)
    - signaling_gestures (bool)
    - debris_proximity (bool)
    - in_water_current (bool)
    """
    indicators = []
    severity = "medium"
    review_priority = "Medium Priority Review"

    surrounded = detection_context.get("surrounded_by_water", False)
    rooftop = detection_context.get("on_rooftop", False)
    signaling = detection_context.get("signaling_gestures", False)
    debris = detection_context.get("debris_proximity", False)
    water_flow = detection_context.get("in_water_current", False)

    if rooftop and surrounded:
        indicators.append("Person on rooftop surrounded by floodwater")
        severity = "critical"
        review_priority = "Urgent Review Required"

    if water_flow or (surrounded and not rooftop):
        indicators.append("Person in dangerous floodwater current")
        severity = "critical"
        review_priority = "Urgent Review Required"

    if signaling:
        indicators.append("Person visibly waving/signaling for assistance")
        if severity != "critical":
            severity = "high"
            review_priority = "High Priority Review"

    if debris:
        indicators.append("Person near structural debris or collapsed building")
        if severity != "critical":
            severity = "high"
            review_priority = "High Priority Review"

    if not indicators:
        indicators.append("Individual observed in disaster-affected area")
        severity = "low"
        review_priority = "Routine Review"

    return {
        "indicators": indicators,
        "indicators_summary": "; ".join(indicators),
        "suggested_review_priority": review_priority,
        "severity": severity,
        "human_verification_required": True,
        "disclaimer": "AI identifies observable visual indicators only. Human verification required before rescue dispatch."
    }
