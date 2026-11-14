"""
Drone Telemetry & Ground Georeferencing Module
Calculates ground latitude and longitude for detected objects using:
- Drone GPS (lat, lng)
- Drone Altitude (meters AGL)
- Gimbal / Camera Pitch, Yaw, Heading
- Frame geometry (normalized x, y offset from optical center)
"""

import math

EARTH_RADIUS_METERS = 6378137.0

def estimate_ground_coordinates(drone_lat, drone_lng, altitude_m, heading_deg, pitch_deg, norm_x, norm_y, fov_deg=84.0):
    """
    Estimates real-world ground GPS coordinates of a detected bounding box center.
    norm_x: [0.0, 1.0], 0.5 is optical center
    norm_y: [0.0, 1.0], 0.5 is optical center
    pitch_deg: typically negative downwards (-90 for nadir, -45 for oblique)
    """
    if drone_lat is None or drone_lng is None or altitude_m is None:
        return {
            "lat": None,
            "lng": None,
            "accuracy_m": None,
            "status": "Location estimation unavailable – insufficient telemetry."
        }

    # Pixel angle offsets relative to camera principal axis
    half_fov = math.radians(fov_deg / 2.0)
    dx_angle = (norm_x - 0.5) * 2.0 * half_fov
    dy_angle = (norm_y - 0.5) * 2.0 * half_fov

    # Total effective tilt
    eff_pitch = math.radians(abs(pitch_deg if pitch_deg is not None else 45.0)) + dy_angle
    eff_heading = math.radians((heading_deg if heading_deg is not None else 0.0)) + dx_angle

    # Ground distance from ground projection of drone
    ground_dist_m = altitude_m * math.tan(eff_pitch)

    # Offset in North and East meters
    d_north = ground_dist_m * math.cos(eff_heading)
    d_east = ground_dist_m * math.sin(eff_heading)

    # Convert meter offsets to delta latitude / delta longitude
    d_lat = (d_north / EARTH_RADIUS_METERS) * (180.0 / math.pi)
    d_lng = (d_east / (EARTH_RADIUS_METERS * math.cos(math.radians(drone_lat)))) * (180.0 / math.pi)

    est_lat = round(drone_lat + d_lat, 6)
    est_lng = round(drone_lng + d_lng, 6)

    # Estimated error margin based on GPS accuracy and altitude
    accuracy_m = round(max(3.0, altitude_m * 0.08 + 2.5), 1)

    return {
        "lat": est_lat,
        "lng": est_lng,
        "accuracy_m": accuracy_m,
        "status": f"Estimated via photogrammetry (±{accuracy_m}m error margin)"
    }
