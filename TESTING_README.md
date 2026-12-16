# ClinicQ — Build and Testing Guide

## Automated tests

The project uses JUnit 5 through `spring-boot-starter-test`.

Run the complete Maven test suite from the project root:

```bash
mvn clean test
```

Build the runnable application:

```bash
mvn clean package
```

Start the web application:

```bash
mvn spring-boot:run
```

Open `http://localhost:8080` after startup.

## Test coverage

`ClinicApplicationServiceTest` covers:

- `Person` remains abstract.
- `Patient` and `ClinicStaff` inherit from `Person` and implement different person types.
- `UserAccount` remains independent of `Person` and can authenticate against its stored credentials.
- Patient registration and queue check-in use the shared application service.
- Invalid patient information and unknown patient check-ins are rejected.
- Configured barangay eligibility accepts a trimmed, case-insensitive exact match and rejects a different or empty barangay.
- Registration reports specific missing-name and invalid-contact-number errors.
- Appointment booking validates the patient, date, and consultation service.
- Appointment slot capacity is enforced and cancellation releases the reserved slot.

`ClinicCoreTest` is retained as the original standalone regression runner for the domain classes. It covers constructors, validation, updates, appointment slots, queue entries, clinic policies, consultation service selection, consultation history output, inheritance, and polymorphism. To run it manually after compiling the core classes, use:

```bash
mkdir -p test-output
javac -d test-output \
  src/main/java/clinic/Person.java \
  src/main/java/clinic/Patient.java \
  src/main/java/clinic/ClinicStaff.java \
  src/main/java/clinic/UserAccount.java \
  src/main/java/clinic/Appointment.java \
  src/main/java/clinic/AppointmentSlot.java \
  src/main/java/clinic/ClinicPolicy.java \
  src/main/java/clinic/QueueEntry.java \
  src/main/java/clinic/ConsultationHistory.java \
  src/main/java/clinic/ClinicCsvStore.java \
  src/main/java/clinic/ClinicService.java \
  src/test/java/clinic/ClinicCoreTest.java
java -cp test-output clinic.ClinicCoreTest
```

## Interface smoke checks

1. Start the Web UI and confirm the portal selector loads at `http://localhost:8080`.
2. Configure `CLINIC_ADMIN_USERNAME` and `CLINIC_ADMIN_PASSWORD`, then sign in through the Admin Portal. There is no default Staff account; the administrator must create Staff accounts from Admin account management.
3. In the staff dashboard, open Clinic Settings and save the clinic name and the official designated barangay.
4. Open the Patient Portal. Confirm the registration notice shows the configured barangay and the barangay field is prefilled.
5. Register a test patient using the designated barangay, an 11-digit contact number, and one of the supported classifications. Confirm successful registration.
6. Try a different barangay and confirm registration is rejected with a message naming the designated barangay.
7. Confirm the patient appears in the staff directory. Verify the patient, add a walk-in queue entry, and update its status.
8. Book an appointment for today or a future date. Confirm the patient sees the appointment status and any queue entry belonging to that patient.
9. Restart the app and confirm clinic settings, patient accounts, patient records, queue entries, appointments, service selections, and schedules remain loaded from the `clinicq-data` CSV files.
10. Start the Console UI using `mvn spring-boot:run -Dspring-boot.run.main-class=clinic.ClinicQApp` (or launch the packaged JAR with `--clinic.mode=console --spring.main.web-application-type=none`). Register a patient, view the directory, check in a patient, and book an appointment.

## Environment / verification record

The project was reorganized to Maven/Spring Boot and the original standalone domain regression runner was compiled and executed in the editing environment. It reported **45 passed, 0 failed**. The editing environment did not have Maven installed and could not resolve Maven Central, so the Spring Boot dependency-backed Maven build and JUnit suite could not be executed there. Run `mvn clean test` in an environment with Maven and dependency access before treating the full Spring Boot build as verified.

## Current limitations

- CSV persistence is local to the project/application working directory. Back up `clinicq-data` before replacing or moving the project.
- CSV storage is suitable for a local school demonstration, not simultaneous multi-computer use or a real clinic deployment.
- The full Spring Boot/JUnit build still needs to be run with Maven and dependency access on the user's computer.
- The Web UI uses the shared `ClinicService` and persists its data through the local CSV store. The CSV files are not a replacement for a secure production database.
