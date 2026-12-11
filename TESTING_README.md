# Task 2.05 - Core Class Tests (Updated project version)

This standalone Java test runner matches the currently updated project classes. It has 41 checks.

## Latest verified results
- Passed: 41
- Failed: 0
- Total: 41

**Important:** Some updated core classes no longer validate invalid input. Tests labeled `validation absent` are characterization tests documenting that invalid values are currently stored/accepted. They pass by verifying the current behavior; they do NOT mean the classes reject invalid input. If the acceptance criteria require invalid inputs to be rejected, the corresponding source classes need validation added by the responsible team member and tests should be updated to expect rejection.

## Run tests
From the project root in VS Code terminal:

```bash
mkdir -p test-output
javac -d test-output src/clinic/Patient.java src/clinic/UserAccount.java src/clinic/Appointment.java src/clinic/AppointmentSlot.java src/clinic/QueueEntry.java src/clinic/ClinicStaff.java src/clinic/ClinicPolicy.java test/clinic/ConsultationService.java test/ClinicQ/ConsultationHistory.java test/clinic/ClinicCoreTests.java
java -cp test-output clinic.ClinicCoreTests
```

`ConsultationService.java` and `ConsultationHistory.java` under the test folders are test-support copies used to compile around the existing source naming/package inconsistencies. Original source classes are not modified.
