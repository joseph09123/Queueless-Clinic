package clinic;

import static org.junit.jupiter.api.Assertions.*;
import java.time.LocalDate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ClinicApplicationServiceTest {
    private ClinicService service;

    @BeforeEach
    void setUp() throws Exception {
        java.nio.file.Path testData = java.nio.file.Path.of("target", "test-clinic-data").toAbsolutePath();
        if (java.nio.file.Files.exists(testData)) {
            try (var paths = java.nio.file.Files.walk(testData)) {
                paths.sorted(java.util.Comparator.reverseOrder()).forEach(path -> {
                    try { java.nio.file.Files.deleteIfExists(path); } catch (java.io.IOException ex) { throw new RuntimeException(ex); }
                });
            }
        }
        System.setProperty("clinic.data.dir", testData.toString());
        service = new ClinicService();
    }

    @Test
    void patientAndStaffShareAbstractPersonContract() {
        Patient patient = new Patient(1, "Juan Dela Cruz", "Bulusan", "Poctol",
                "09123456789", "Regular", true);
        ClinicStaff staff = new ClinicStaff(2, "Maria Santos", "Receptionist");
        Person[] people = { patient, staff };
        assertEquals("Patient", people[0].getPersonType());
        assertEquals("Clinic Staff", people[1].getPersonType());
        assertNotSame(patient.getClass(), staff.getClass());
        assertTrue(java.lang.reflect.Modifier.isAbstract(Person.class.getModifiers()));
    }

    @Test
    void userAccountRemainsIndependentOfPerson() {
        UserAccount account = new UserAccount(1, "clinic", "secret", "Staff");
        assertFalse(Person.class.isAssignableFrom(UserAccount.class));
        assertTrue(account.login("clinic", "secret"));
    }

    @Test
    void sharedServiceRegistersAndChecksInPatient() {
        Patient patient = service.registerPatient("Juan Dela Cruz", "Bulusan", "Poctol",
                "09123456789", "Regular");
        QueueEntry queue = service.checkInPatient(patient.getPatientID());
        assertEquals(patient.getPatientID(), queue.getPatientID());
        assertEquals(1, queue.getQueueNumber());
        assertEquals("Waiting", queue.getQueueStatus());
    }

    @Test
    void serviceRejectsUnknownPatientAndInvalidPatientData() {
        assertThrows(IllegalArgumentException.class, () -> service.checkInPatient(999));
        assertThrows(IllegalArgumentException.class, () -> service.registerPatient(
                "", "Bulusan", "Poctol", "09123456789", "Regular"));
    }

    @Test
    void appointmentSlotCapacityIsEnforcedAndCancellationReleasesCapacity() {
        Patient patient = service.registerPatient("Juan", "Bulusan", "Poctol",
                "09123456789", "Regular");
        service.verifyPatient(patient.getPatientID());
        AppointmentSlot slot = service.createAppointmentSlot(LocalDate.now(), java.time.LocalTime.of(8, 0), java.time.LocalTime.of(9, 0), 1, "General Checkup");
        Appointment booked = service.bookAppointment(patient.getPatientID(), slot.getSlotID());
        assertThrows(IllegalArgumentException.class, () -> service.bookAppointment(patient.getPatientID(), slot.getSlotID()));
        service.updateAppointmentStatus(booked.getAppointmentID(), "Cancelled");
        assertEquals("Booked", service.bookAppointment(patient.getPatientID(), slot.getSlotID()).getStatus());
    }


    @Test
    void unverifiedPatientCannotBookUntilStaffVerification() {
        Patient patient = service.registerPatient("Unverified Patient", "Address", "Barangay",
                "09333333333", "Regular");
        AppointmentSlot slot = service.createAppointmentSlot(LocalDate.now(), java.time.LocalTime.of(8, 0),
                java.time.LocalTime.of(9, 0), 1, "General Checkup");
        assertThrows(IllegalArgumentException.class,
                () -> service.bookAppointment(patient.getPatientID(), slot.getSlotID()));
        service.verifyPatient(patient.getPatientID());
        assertEquals("Booked", service.bookAppointment(patient.getPatientID(), slot.getSlotID()).getStatus());
    }

    @Test
    void csvDataSurvivesServiceRestartAndRepeatedRequestsDoNotDuplicate() {
        service.setDesignatedBarangay("Zone 8");
        Patient patient = service.registerPatient("Lian Joseph Gamba", "Zone 8", "Zone 8", "09454755803", "Regular");
        service.verifyPatient(patient.getPatientID());
        QueueEntry firstQueue = service.checkInPatient(patient.getPatientID());
        assertEquals(firstQueue.getQueueID(), service.checkInPatient(patient.getPatientID()).getQueueID());
        AppointmentSlot slot = service.createAppointmentSlot(LocalDate.now(), java.time.LocalTime.of(8, 0), java.time.LocalTime.of(9, 0), 2, "General Checkup");
        Appointment firstBooking = service.bookAppointment(patient.getPatientID(), slot.getSlotID());
        assertEquals(firstBooking.getAppointmentID(), service.bookAppointment(patient.getPatientID(), slot.getSlotID()).getAppointmentID());

        ClinicService restarted = new ClinicService();
        assertEquals(1, restarted.getPatients().size());
        assertTrue(restarted.getPatient(patient.getPatientID()).isEligibilityVerified());
        assertEquals(1, restarted.getQueue().size());
        assertEquals(1, restarted.getAppointments().size());
        assertEquals(1, restarted.getAppointmentSlots().size());
    }

    @Test
    void configuredBarangayControlsPatientEligibility() {
        service.setDesignatedBarangay("Barangay Tagas");
        assertDoesNotThrow(() -> service.validateBarangayEligibility(" barangay tagas "));
        assertThrows(IllegalArgumentException.class,
                () -> service.validateBarangayEligibility("Barangay Poctol"));
        assertThrows(IllegalArgumentException.class,
                () -> service.validateBarangayEligibility(""));
    }

    @Test
    void registrationReportsSpecificValidationErrors() {
        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
                () -> service.registerPatient("", "Address", "Barangay", "09123456789", "Regular"));
        assertEquals("Full name is required.", error.getMessage());
        IllegalArgumentException contactError = assertThrows(IllegalArgumentException.class,
                () -> service.registerPatient("Juan", "Address", "Barangay", "123", "Regular"));
        assertEquals("Contact number must contain exactly 11 digits.", contactError.getMessage());
    }

    @Test
    void appointmentsUseSameServiceLayer() {
        Patient patient = service.registerPatient("Juan", "Bulusan", "Poctol",
                "09123456789", "Regular");
        service.verifyPatient(patient.getPatientID());
        AppointmentSlot slot = service.createAppointmentSlot(LocalDate.now(), java.time.LocalTime.of(9, 0), java.time.LocalTime.of(10, 0), 5, "Dental Consultation");
        Appointment appointment = service.bookAppointment(patient.getPatientID(), slot.getSlotID());
        assertEquals("Booked", appointment.getStatus());
        assertEquals("Dental Consultation", appointment.getConsultationService());
        assertThrows(IllegalArgumentException.class,
                () -> service.createAppointmentSlot(LocalDate.now().minusDays(1), java.time.LocalTime.of(9, 0), java.time.LocalTime.of(10, 0), 5, "Dental Consultation"));
    }

    @Test
    void staffDefinedAppointmentLengthCreatesExactPatientChoices() {
        java.time.LocalTime start = java.time.LocalTime.now().plusHours(2).withSecond(0).withNano(0);
        java.time.LocalTime end = start.plusHours(2);
        var slots = service.createAppointmentSchedule(LocalDate.now(), start, end, 30, 1, "General Checkup");

        assertEquals(4, slots.size());
        assertEquals(start, slots.get(0).getStartTime());
        assertEquals(start.plusMinutes(30), slots.get(1).getStartTime());
        assertEquals(start.plusMinutes(60), slots.get(2).getStartTime());
        assertEquals(start.plusMinutes(90), slots.get(3).getStartTime());
        assertThrows(IllegalArgumentException.class,
                () -> service.createAppointmentSchedule(LocalDate.now().plusDays(1), start, end, 45, 1, "General Checkup"));
    }

    @Test
    void checkedInAppointmentsAreQueuedByReservedTimeAndStatusesStaySynchronized() {
        java.time.LocalTime start = java.time.LocalTime.now().plusHours(2).withSecond(0).withNano(0);
        var slots = service.createAppointmentSchedule(LocalDate.now(), start, start.plusHours(1),
                30, 1, "General Checkup");
        Patient later = service.registerPatient("Later Patient", "Address", "Barangay",
                "09111111111", "Regular");
        Patient earlier = service.registerPatient("Earlier Patient", "Address", "Barangay",
                "09222222222", "Regular");
        service.verifyPatient(later.getPatientID());
        service.verifyPatient(earlier.getPatientID());
        service.bookAppointment(later.getPatientID(), slots.get(1).getSlotID());
        service.bookAppointment(earlier.getPatientID(), slots.get(0).getSlotID());

        service.checkInPatient(later.getPatientID());
        service.checkInPatient(earlier.getPatientID());
        var queue = service.getQueue();

        assertEquals(earlier.getPatientID(), queue.get(0).getPatientID());
        assertEquals(1, queue.get(0).getQueueNumber());
        assertEquals(2, queue.get(1).getQueueNumber());
        assertEquals("Check-in", service.getAppointmentsForPatient(earlier.getPatientID()).get(0).getStatus());
        service.updateQueueStatus(queue.get(0).getQueueID(), "Serving");
        assertEquals("In Consultation", service.getAppointmentsForPatient(earlier.getPatientID()).get(0).getStatus());
    }
}
