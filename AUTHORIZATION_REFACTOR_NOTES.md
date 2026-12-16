# Authorization refactor notes

- Role assignment happens during account creation/login; an Admin-created Staff account authenticates as `STAFF` automatically.
- Role enforcement is centralized in Spring Security route matchers rather than repeated `requireStaff` checks inside every controller handler.
- `/api/staff/**` accepts `STAFF` and `ADMIN`; `/api/staff/accounts` and `/api/admin/**` require `ADMIN`; `/api/doctor/**` requires `DOCTOR`; `/api/patient/**` requires `PATIENT`.
- The session-role filter restores the authenticated role from the existing HTTP session on each request.
- Login rotates the session ID and stores both the role and username. The Staff UI confirms `/api/auth/me` after login before opening the dashboard.
- Anonymous `/api/auth/me` checks do not create sessions.

A full Maven build/runtime test is still required. This environment does not have Maven installed.
