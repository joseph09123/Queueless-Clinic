# ClinicQ — Final Project Specification

## Project identity

**ClinicQ: A Java-Based Web Clinic Queue and Appointment Management System with Online Patient Booking**

Build a working, responsive clinic website using Java Spring Boot, HTML, CSS, JavaScript, and MySQL. MySQL is the primary application data store. CSV is limited to import/export, backups, and reports. The project must run from VS Code and must not be a static mock-up or console-only application.

## Public website

Provide working Home, About, Doctors, Services, Contact, Sign In, and Create Account sections/pages. Home is a dedicated landing page. Navigation, links, buttons, and forms must work. Use a professional blue clinic theme, clean responsive layouts, readable typography, rounded cards, restrained shadows, and subtle hover glow effects.

## Portals and permissions

### Admin
- Initial administrator account is configured privately and cannot be created through public registration.
- Create, view, and manage Staff and Doctor accounts.
- Oversee clinic operations and account administration.
- Admin-only account-management functions are unavailable to ordinary Staff.

### Staff
- Admin-created Staff accounts automatically receive the `STAFF` role.
- Staff can sign in and immediately use all Staff operations. No separate permission assignment, approval, or manual authorization step is required.
- Manage patient verification and records, walk-ins, queue, appointment statuses, consultation services, recurring clinic hours, appointment slots, and clinic settings.

### Doctor
- Doctor accounts are created by Admin.
- Doctors can view assigned appointments and relevant queue information and update consultation progress.
- Doctors do not receive Staff or Admin access.

### Patient
- Patients can self-register and sign in.
- Patients can manage permitted profile information, view available services and appointment slots, book appointments, view their own appointment/consultation history, and cancel eligible bookings.
- Patients cannot access Staff, Doctor, or Admin functions.

## Patient information and eligibility

Collect full name, address, barangay, contact number, classification, username, and password. The clinic's designated barangay determines registration eligibility. Staff can verify patient information. Prevent duplicate accounts and patient records with backend validation and database constraints.

## Consultation services

Support General Checkup, Dental Consultation, Maternal/Prenatal Consultation, Pediatric Consultation, and Immunization. Staff can enable or disable offered services; at least one must remain active. Patient booking options must show only active services.

## Final recurring schedule

- Open Monday through Saturday only; Sunday is closed.
- Opening: 7:00 AM. Closing: 5:00 PM.
- Lunch break: 12:00 PM–1:00 PM; no appointments may overlap it.
- Default appointment duration: one hour.
- Default capacity: one patient per service/time slot.
- Default hourly starts: 7:00, 8:00, 9:00, 10:00, 11:00 AM and 1:00, 2:00, 3:00, 4:00 PM.
- No appointments before opening, at/after closing, during lunch, or on Sunday.
- Staff can manage recurring weekly hours and capacity. Schedule changes must not silently rewrite already-created bookings.

## Booking and walk-ins

Patients select an active service, date, and exact available hourly slot. Validate availability and capacity on the server and prevent overbooking under concurrent requests. Staff can register a new walk-in or select an existing patient. Staff can either add the walk-in directly to today's live queue or assign the walk-in to a specific available appointment time. A slot-assigned walk-in is saved as an appointment and appears in appointment management/history; it is not inserted into the immediate queue. Walk-ins and online bookings share slot capacity.

## Queue and appointment management

Staff can view patient records, today's live queue, appointments, walk-ins, and consultation history. Agreed appointment statuses: Booked, Cancelled, Checked-in, In Consultation, Completed, and No-show. Patients can book and cancel eligible bookings. Staff manages check-in, consultation progress, completion, and no-show. Queue priority must follow an explicit clinic-approved policy; classification alone must not silently determine priority.

## Database and persistence

MySQL is the source of truth for accounts, roles, patient records, staff/doctors, services, weekly schedules, date-specific closures, slots/capacities, appointments, appointment status history, queue entries/status history, clinic settings, consultation history, and activity logs. Use primary/foreign keys, unique constraints, transactions, and concurrency safeguards. Data must survive application restarts. CSV is only for import/export, backups, and reports.

## OOP requirements

Demonstrate through actual Java classes and system operations: encapsulation, abstraction, inheritance, polymorphism, upcasting, safe downcasting, `instanceof`, and prevention/controlled demonstration of `ClassCastException`. Use abstract classes/methods and a template method where appropriate. OOP examples must be meaningful to the clinic domain, not disconnected demonstrations.

## Security

Hash passwords. Public registration is for patients only. Admin creates Staff and Doctor accounts. Assign the account role automatically at account creation. Enforce permissions on the backend: Staff operations for `STAFF`/`ADMIN`; account administration for `ADMIN`; Doctor operations for `DOCTOR`; Patient operations for `PATIENT`. Staff must not need an additional permission or approval after Admin creates the account.

## Verification and delivery

Test Maven build, application startup, MySQL connectivity, account creation/login, role separation, Staff access to every Staff operation, patient/doctor/anonymous denial from Staff APIs, schedule generation, lunch/Sunday exclusion, walk-in slot assignment and history, capacity/overbooking, cancellation, status transitions, persistence after restart, and every UI action. Deliver the complete updated project with working pages and documented setup.
