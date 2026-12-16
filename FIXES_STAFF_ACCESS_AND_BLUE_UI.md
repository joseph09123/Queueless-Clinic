# ClinicQ Staff Access and Blue UI Fix

## Staff authorization correction
- Disabled the accidental servlet-container auto-registration of `SessionRoleAuthenticationFilter` while keeping it inside the Spring Security filter chain.
- This prevents the `OncePerRequestFilter` from running once outside the security chain and marking itself as already filtered before Spring Security performs role authorization.
- Admin-created Staff accounts continue to authenticate as `STAFF` and can use the staff operations guarded by `requireStaff`.
- Admin-only account creation and employee account listing remain restricted to `ADMIN`.
- Doctor and Patient routes retain their separate role checks.

## UI refresh
- Updated the public landing page and all four portals to a consistent blue and navy palette.
- Refined cards, panels, stat boxes, forms, buttons, borders, shadows, focus states, and subtle hover feedback.
- Kept the existing page structure and workflows intact.

## Verification
- JavaScript syntax checked with Node.js for every static JavaScript file.
- CSS color tokens checked for valid hex lengths.
- ZIP archive integrity checked after packaging.
- A Maven build could not be run in this environment because Maven is not installed.
