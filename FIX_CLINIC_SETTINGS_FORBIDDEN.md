# Clinic settings Forbidden fix

## Root cause addressed
The `/api/staff/settings` endpoint was protected twice: Spring Security required a `ROLE_STAFF`/`ROLE_ADMIN` authority, while the controller already authorizes the request using the role stored in the signed-in HTTP session. If the session-role filter did not populate the SecurityContext for that request, Spring Security rejected the request before the controller's correct session check could run.

## Correction
The `/api/staff/**` route family now passes through the URL authorization layer. Every staff controller handler performs its own explicit session authorization: ordinary clinic operations call `requireStaff` (STAFF or ADMIN), while staff-account administration calls `requireAdmin` (ADMIN only). The settings GET and PUT handlers both call `requireStaff`, so unauthenticated users and patients remain forbidden. The update continues to save the clinic name and designated barangay locally and immediately updates the barangay eligibility rule used for new registrations.

## Checks
- Reviewed every `/staff/**` controller mapping: each handler has either `requireStaff` or `requireAdmin`.
- JavaScript syntax checks passed for all static application scripts.
- ZIP integrity checked after packaging.
- Maven is not installed in this environment, so a full Spring Boot build/runtime test could not be performed.
