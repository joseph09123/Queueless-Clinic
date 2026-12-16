# ClinicQ OOP implementation guide

This guide points to the actual Java source. The domain classes are used by the current ClinicService workflow; the JPA model is in `clinic.entity`.

## Four principles

- **Encapsulation:** `Person`, `Patient`, `ClinicStaff`, and `Doctor` keep state in private fields and expose controlled methods. Patient profile and classification values are validated before assignment.
- **Inheritance:** `Patient`, `ClinicStaff`, and `Doctor` extend the abstract `Person` class. In the persistence model, `PatientEntity`, `StaffEntity`, and `DoctorEntity` extend `UserEntity` using JPA joined inheritance.
- **Polymorphism:** `getPersonType()` and `getPortalName()` are overridden by the three `Person` subclasses. `OopConceptDemo.describePortal(Person)` invokes the implementation belonging to the actual object.
- **Abstraction:** `Person` and `UserEntity` are abstract parent classes. `AppointmentManagement` and `QueueManagement` define workflow contracts implemented by `ClinicService`.

## Additional concepts

- **Method overloading:** `ClinicService.bookAppointment` and `AppointmentManagement.bookAppointment` accept date-only, date-plus-service, or slot-based arguments.
- **Method overriding:** `Patient`, `ClinicStaff`, and `Doctor` override the abstract methods in `Person`.
- **Upcasting:** A `Patient`, `ClinicStaff`, or `Doctor` can be assigned to a `Person` reference and passed to `OopConceptDemo.describePortal`.
- **Downcasting:** `OopConceptDemo.demonstrateSafeDowncast` checks `instanceof ClinicStaff` before casting.
- **instanceof:** `OopConceptDemo.safelyDescribeSpecificUser` checks the runtime type before accessing subclass-only methods.
- **ClassCastException:** `OopConceptDemo.explainClassCastException` isolates a demonstration cast and catches `ClassCastException`. This is a teaching demonstration only, not part of ordinary booking or queue processing.

## Example

```java
Person currentUser = new Patient(1, "Sample Patient", "12 Main Road", "Designated Barangay",
        "09123456789", "Regular", true); // upcasting
System.out.println(OopConceptDemo.describePortal(currentUser));
System.out.println(OopConceptDemo.safelyDescribeSpecificUser(currentUser));
System.out.println(OopConceptDemo.demonstrateSafeDowncast(currentUser));
System.out.println(OopConceptDemo.explainClassCastException(currentUser));
```

The JPA model uses `UserEntity` as the abstract persisted parent and `PatientEntity`, `StaffEntity`, and `DoctorEntity` as concrete role entities.
