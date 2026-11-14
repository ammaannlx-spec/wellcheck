# WellCheck API contract (Spring Boot, all under /api)
Auth: POST /auth/login | /auth/register | /auth/forgot | /auth/reset | /auth/logout
Citizen: GET /dashboard?lat&lng | /map?lat&lng | /alerts | /weather | /roads | /relief | /notifications | /my-reports ; POST /reports (multipart) ; POST /contact
Admin: GET /admin/summary | /admin/incidents | /admin/reports | /admin/locations | /admin/weather | /admin/roads | /admin/teams | /admin/relief | /admin/alerts | /admin/sources | /admin/users | /admin/audit
Admin writes: PATCH /admin/{resource}/{id} {action} ; POST /admin/{resource} ; POST /admin/settings
AI: POST /admin/ai/run ; GET /admin/ai/priorities | /admin/ai/location?q=
Aerial: GET /aerial/detections -> [{id,lat,lng,c,p:[label,severity],x,y}]
Severity values: critical|high|medium|low
