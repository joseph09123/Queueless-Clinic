# Staff session authorization fix

The staff workspace was able to switch its dashboard UI into the signed-in state while staff API calls returned `Staff authorization is required.`

The `/api/auth/me` endpoint previously accepted `HttpSession`. Spring creates a session when that argument is injected, even for an anonymous page-load check. The staff page performs this check asynchronously during startup. An anonymous check could therefore issue a new `JSESSIONID` after a successful login response and replace the authenticated browser cookie, leaving the dashboard open with an anonymous session.

The endpoint now accepts `HttpServletRequest` and reads `getSession(false)`. Anonymous checks no longer create sessions or issue replacement session cookies. Authenticated sessions continue to be read normally. The staff API still enforces STAFF/ADMIN roles in the controller; patient, doctor, and anonymous users do not gain staff access.

The staff API helper also explicitly preserves same-origin credentials while merging request headers.

The existing weekly schedule defaults remain Monday-Saturday, 7:00 AM-5:00 PM, lunch 12:00 PM-1:00 PM, 60-minute appointments, Sunday closed. The existing walk-in slot assignment continues to create an appointment against the selected slot, so it appears in appointment management/history rather than being inserted into the immediate live queue.
