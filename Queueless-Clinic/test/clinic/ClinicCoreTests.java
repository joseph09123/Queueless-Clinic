package clinic;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.Scanner;

/**
 * Simple test runner for the Queueless Clinic core classes.
 * Run with assertions implemented in this class (no JUnit dependency required).
 */
public class ClinicCoreTests {
    private static int passed = 0;
    private static int failed = 0;

    public static void main(String[] args) {
        testPatientValidInput();
        testPatientInvalidInput();
        testPatientProfileUpdate();
        testUserAccountValidInput();
        testUserAccountInvalidInputAndUpdates();
        testAppointmentValidInputAndStatusChanges();
        testAppointmentInvalidInput();
        testAppointmentSlotReservationAndRelease();
        testAppointmentSlotInvalidInput();
        testQueueEntryValidInputAndStatusUpdate();
        testQueueEntryInvalidInput();
        testClinicStaffValidInput();
        testClinicStaffInvalidInput();
        testClinicPolicyStoresValues();
        testConsultationServiceValidInput();
        testConsultationServiceInvalidInput();
        testConsultationHistoryOutput();

        System.out.println("\n========== TEST SUMMARY ==========");
        System.out.println("Passed: " + passed);
        System.out.println("Failed: " + failed);
        System.out.println("Total:  " + (passed + failed));
        if (failed > 0) {
            System.out.println("Some tests failed.");
            System.exit(1);
        }
        System.out.println("All tests passed!");
    }

    private static void testPatientValidInput() {
        Patient patient = new Patient(1, "Juan Dela Cruz", "Bulusan", "Poctol",
                "09123456789", "Regular", true);
        check("Patient: valid constructor", patient.getPatientID() == 1
                && "Juan Dela Cruz".equals(patient.getFullName())
                && "Bulusan".equals(patient.getAddress())
                && "Poctol".equals(patient.getBarangay())
                && "09123456789".equals(patient.getContactNumber())
                && "Regular".equals(patient.getClassification())
                && patient.isEligibilityVerified());
    }

    private static void testPatientInvalidInput() {
        Patient invalidID = new Patient(0, "Juan", "Bulusan", "Poctol",
                "09123456789", "Regular", true);
        check("Patient: invalid ID is stored (validation absent)", invalidID.getPatientID() == 0
                && "Juan".equals(invalidID.getFullName()));

        Patient invalidContact = new Patient(2, "Juan", "Bulusan", "Poctol",
                "123", "Regular", true);
        check("Patient: invalid contact is stored (validation absent)", invalidContact.getPatientID() == 2
                && "123".equals(invalidContact.getContactNumber()));

        Patient invalidClassification = new Patient(3, "Juan", "Bulusan", "Poctol",
                "09123456789", "Unknown", true);
        check("Patient: invalid classification is stored (validation absent)", invalidClassification.getPatientID() == 3
                && "Unknown".equals(invalidClassification.getClassification()));
    }

    private static void testPatientProfileUpdate() {
        Patient patient = new Patient(4, "Juan", "Bulusan", "Poctol",
                "09123456789", "Regular", false);
        patient.updateProfile("Juan Dela Cruz", "Bulan", "Zone 1", "09987654321");
        check("Patient: valid profile update", "Juan Dela Cruz".equals(patient.getFullName())
                && "Bulan".equals(patient.getAddress())
                && "Zone 1".equals(patient.getBarangay())
                && "09987654321".equals(patient.getContactNumber()));

        patient.updateProfile("", "Bulan", "Zone 1", "09987654321");
        check("Patient: invalid profile update values are stored (validation absent)", "".equals(patient.getFullName()));
        patient.updateEligibility(true);
        check("Patient: eligibility can be updated", patient.isEligibilityVerified());
    }

    private static void testUserAccountValidInput() {
        UserAccount account = new UserAccount(1, "admin", "admin123", "Staff");
        check("UserAccount: valid constructor", account.getAccountID() == 1
                && "admin".equals(account.getUsername())
                && "Staff".equals(account.getRole())
                && account.login("admin", "admin123"));
    }

    private static void testUserAccountInvalidInputAndUpdates() {
        UserAccount invalid = new UserAccount(0, "admin", "admin123", "Staff");
        check("UserAccount: invalid ID is stored (validation absent)", invalid.getAccountID() == 0
                && "admin".equals(invalid.getUsername()));

        UserAccount account = new UserAccount(2, "user", "pass", "Patient");
        account.updateAccount("newUser", "newPass", "Patient");
        check("UserAccount: account update and login", "newUser".equals(account.getUsername())
                && "Patient".equals(account.getRole()) && account.login("newUser", "newPass")
                && !account.login("newUser", "wrong"));
    }

    private static void testAppointmentValidInputAndStatusChanges() {
        Appointment appointment = new Appointment(1, LocalDate.of(2026, 12, 1), "Pending");
        appointment.bookAppointment();
        check("Appointment: booking sets status", "Booked".equals(appointment.getStatus()));
        appointment.cancelAppointment();
        check("Appointment: cancellation sets status", "Cancelled".equals(appointment.getStatus()));
        appointment.updateStatus("Completed");
        check("Appointment: valid status update", "Completed".equals(appointment.getStatus()));
        appointment.updateStatus("");
        check("Appointment: empty status is stored (validation absent)", "".equals(appointment.getStatus()));
    }

    private static void testAppointmentInvalidInput() {
        Appointment invalid = new Appointment(-1, LocalDate.now(), "Booked");
        check("Appointment: invalid ID and values stored (validation absent)", invalid.getAppointmentID() == -1
                && invalid.getAppointmentDate() != null && "Booked".equals(invalid.getStatus()));
        Appointment nullDate = new Appointment(2, null, "Booked");
        check("Appointment: null date stored (validation absent)", nullDate.getAppointmentID() == 2
                && nullDate.getAppointmentDate() == null);
        Appointment emptyStatus = new Appointment(3, LocalDate.now(), "");
        check("Appointment: empty status stored (validation absent)", emptyStatus.getAppointmentID() == 3
                && "".equals(emptyStatus.getStatus()));
    }

    private static void testAppointmentSlotReservationAndRelease() {
        AppointmentSlot slot = new AppointmentSlot(1, LocalDate.now(), LocalTime.of(8, 0),
                LocalTime.of(8, 30), 2);
        check("AppointmentSlot: initially available", slot.checkAvailability());
        check("AppointmentSlot: first reservation succeeds", slot.reserveSlot() && slot.getBookedCount() == 1);
        check("AppointmentSlot: second reservation succeeds", slot.reserveSlot() && slot.getBookedCount() == 2);
        check("AppointmentSlot: full slot unavailable", !slot.checkAvailability() && !slot.reserveSlot());
        slot.releaseSlot();
        check("AppointmentSlot: release reduces booked count", slot.getBookedCount() == 1
                && slot.checkAvailability());
    }

    private static void testAppointmentSlotInvalidInput() {
        AppointmentSlot invalidCapacity = new AppointmentSlot(1, LocalDate.now(), LocalTime.of(8, 0),
                LocalTime.of(8, 30), 0);
        check("AppointmentSlot: capacity value stored", invalidCapacity.getCapacity() == 0 && invalidCapacity.getSlotID() == 1);
        AppointmentSlot invalidTime = new AppointmentSlot(2, LocalDate.now(), LocalTime.of(9, 0),
                LocalTime.of(8, 0), 2);
        check("AppointmentSlot: time values stored", invalidTime.getStartTime().isAfter(invalidTime.getEndTime()));
        AppointmentSlot overbooked = new AppointmentSlot(3, LocalDate.now(), LocalTime.of(8, 0),
                LocalTime.of(8, 30), 2);
        check("AppointmentSlot: constructor initializes booked count", overbooked.getBookedCount() == 0);
    }

    private static void testQueueEntryValidInputAndStatusUpdate() {
        QueueEntry entry = new QueueEntry(1, 5, "Waiting", LocalDateTime.now());
        entry.updateQueueStatus("Called");
        check("QueueEntry: valid entry and status update", entry.getQueueID() == 1
                && entry.getQueueNumber() == 5 && "Called".equals(entry.getQueueStatus())
                && entry.getCheckInTime() != null);
        entry.updateQueueStatus("");
        check("QueueEntry: empty status stored (validation absent)", "".equals(entry.getQueueStatus()));
    }

    private static void testQueueEntryInvalidInput() {
        QueueEntry invalidID = new QueueEntry(0, 1, "Waiting", LocalDateTime.now());
        check("QueueEntry: invalid ID is stored (validation absent)", invalidID.getQueueID() == 0
                && invalidID.getQueueNumber() == 1);
        QueueEntry invalidNumber = new QueueEntry(1, 0, "Waiting", LocalDateTime.now());
        check("QueueEntry: invalid queue number is stored (validation absent)", invalidNumber.getQueueID() == 1
                && invalidNumber.getQueueNumber() == 0);
        QueueEntry nullTime = new QueueEntry(2, 3, "Waiting", null);
        check("QueueEntry: null check-in time stored (validation absent)", nullTime.getQueueID() == 2
                && nullTime.getCheckInTime() == null);
    }

    private static void testClinicStaffValidInput() {
        ClinicStaff staff = new ClinicStaff(1, "Maria Santos", "Receptionist");
        check("ClinicStaff: valid constructor", staff.getStaffID() == 1
                && "Maria Santos".equals(staff.getFullName())
                && "Receptionist".equals(staff.getPosition()));
    }

    private static void testClinicStaffInvalidInput() {
        ClinicStaff invalidID = new ClinicStaff(-1, "Maria", "Receptionist");
        check("ClinicStaff: invalid ID is stored (validation absent)", invalidID.getStaffID() == -1
                && "Maria".equals(invalidID.getFullName()));
        ClinicStaff emptyName = new ClinicStaff(2, "", "Receptionist");
        check("ClinicStaff: empty name stored (validation absent)", emptyName.getStaffID() == 2
                && "".equals(emptyName.getFullName()));
        ClinicStaff emptyPosition = new ClinicStaff(3, "Maria", "");
        check("ClinicStaff: empty position stored (validation absent)", emptyPosition.getStaffID() == 3
                && "".equals(emptyPosition.getPosition()));
    }

    private static void testClinicPolicyStoresValues() {
        ClinicPolicy policy = new ClinicPolicy(1, "Cancellation rules", "Queue rules", "Slot capacity rules");
        check("ClinicPolicy: policy values stored", policy.getPolicyID() == 1
                && "Cancellation rules".equals(policy.getCancellationRules())
                && "Queue rules".equals(policy.getQueueRules())
                && "Slot capacity rules".equals(policy.getSlotCapacityRules()));
    }


    private static void testConsultationServiceValidInput() {
        ConsultationService service = new ConsultationService();
        service.selectService(new Scanner("2\n"));
        check("ConsultationService: valid service selection",
                "Dental Consultation".equals(service.getServiceName()));
        service.selectService(new Scanner("5\n"));
        check("ConsultationService: selecting another valid service",
                "Immunization".equals(service.getServiceName()));
    }

    private static void testConsultationServiceInvalidInput() {
        ConsultationService service = new ConsultationService();
        service.selectService(null);
        check("ConsultationService: null Scanner handled", "".equals(service.getServiceName()));
        service.selectService(new Scanner("0\n"));
        check("ConsultationService: invalid choice does not change service",
                "".equals(service.getServiceName()));
        service.selectService(new Scanner("abc\n"));
        check("ConsultationService: non-numeric input handled",
                "".equals(service.getServiceName()));
    }

    private static void testConsultationHistoryOutput() {
        PrintStream originalOut = System.out;
        ByteArrayOutputStream captured = new ByteArrayOutputStream();
        try {
            System.setOut(new PrintStream(captured));
            new ClinicQ.ConsultationHistory().displayHistory();
        } finally {
            System.setOut(originalOut);
        }
        check("ConsultationHistory: displays empty-history message",
                captured.toString().contains("No previous consultation records."));
    }

    private static void check(String testName, boolean condition) {
        if (condition) {
            passed++;
            System.out.println("[PASS] " + testName);
        } else {
            failed++;
            System.out.println("[FAIL] " + testName);
        }
    }
}
