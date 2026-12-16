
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
public class ClinicCoreTest {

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

                testClinicServiceValidInput();
                testClinicServiceInvalidInput();

                testConsultationHistoryOutput();

                testInheritanceAndPolymorphism();

                // Display test summary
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

        // ================= PATIENT TESTS =================

        private static void testPatientValidInput() {

                Patient patient = new Patient(
                        1, "Juan Dela Cruz", "Bulusan", "Poctol",
                        "09123456789", "Regular", true
                );

                check("Patient: valid constructor",
                        patient.getPatientID() == 1
                        && "Juan Dela Cruz".equals(patient.getFullName())
                        && "Bulusan".equals(patient.getAddress())
                        && "Poctol".equals(patient.getBarangay())
                        && "09123456789".equals(patient.getContactNumber())
                        && "Regular".equals(patient.getClassification())
                        && patient.isEligibilityVerified());
        }

        private static void testPatientInvalidInput() {

                Patient invalidID = new Patient(
                        0, "Juan", "Bulusan", "Poctol",
                        "09123456789", "Regular", true
                );

                check("Patient: invalid ID rejected",
                        invalidID.getPatientID() == 0
                        && invalidID.getFullName() == null);

                Patient invalidContact = new Patient(
                        2, "Juan", "Bulusan", "Poctol",
                        "123", "Regular", true
                );

                check("Patient: invalid contact rejected",
                        invalidContact.getPatientID() == 0
                        && invalidContact.getContactNumber() == null);

                Patient invalidClassification = new Patient(
                        3, "Juan", "Bulusan", "Poctol",
                        "09123456789", "Unknown", true
                );

                check("Patient: invalid classification rejected",
                        invalidClassification.getPatientID() == 0
                        && invalidClassification.getClassification() == null);
        }

        private static void testPatientProfileUpdate() {

                Patient patient = new Patient(
                        4, "Juan", "Bulusan", "Poctol",
                        "09123456789", "Regular", false
                );

                patient.updateProfile(
                        "Juan Dela Cruz", "Bulan", "Zone 1", "09987654321"
                );

                check("Patient: valid profile update",
                        "Juan Dela Cruz".equals(patient.getFullName())
                        && "Bulan".equals(patient.getAddress())
                        && "Zone 1".equals(patient.getBarangay())
                        && "09987654321".equals(patient.getContactNumber()));

                patient.updateProfile(
                        "", "Bulan", "Zone 1", "09987654321"
                );

                check("Patient: invalid profile update rejected",
                        "Juan Dela Cruz".equals(patient.getFullName()));

                patient.updateEligibility(true);

                check("Patient: eligibility can be updated",
                        patient.isEligibilityVerified());
        }

        // ================= USER ACCOUNT TESTS =================

        private static void testUserAccountValidInput() {

                UserAccount account = new UserAccount(
                        1, "admin", "admin123", "Staff"
                );

                check("UserAccount: valid constructor",
                        account.getAccountID() == 1
                        && "admin".equals(account.getUsername())
                        && "Staff".equals(account.getRole())
                        && account.login("admin", "admin123"));
        }

        private static void testUserAccountInvalidInputAndUpdates() {

                UserAccount invalid = new UserAccount(
                        0, "admin", "admin123", "Staff"
                );

                check("UserAccount: invalid ID rejected",
                        invalid.getAccountID() == 0
                        && invalid.getUsername() == null);

                UserAccount account = new UserAccount(
                        2, "user", "pass", "Patient"
                );

                account.updateAccount("newUser", "newPass", "Patient");

                check("UserAccount: account update and login",
                        "newUser".equals(account.getUsername())
                        && "Patient".equals(account.getRole())
                        && account.login("newUser", "newPass")
                        && !account.login("newUser", "wrong"));

                account.updateAccount("", "newPass", "Patient");

                check("UserAccount: invalid account update rejected",
                        "newUser".equals(account.getUsername())
                        && account.login("newUser", "newPass"));
        }

        // ================= APPOINTMENT TESTS =================

        private static void testAppointmentValidInputAndStatusChanges() {

                Appointment appointment = new Appointment(
                        1, LocalDate.now(), "Booked"
                );

                appointment.bookAppointment();

                check("Appointment: booking sets status",
                        "Booked".equals(appointment.getStatus()));

                appointment.updateStatus("Check-in");
                appointment.updateStatus("In Consultation");
                appointment.updateStatus("Done");

                check("Appointment: valid status progression",
                        "Done".equals(appointment.getStatus()));

                appointment.updateStatus("");

                check("Appointment: invalid status update rejected",
                        "Done".equals(appointment.getStatus()));

                Appointment cancelled = new Appointment(2, LocalDate.now(), "Booked");
                cancelled.cancelAppointment();
                check("Appointment: cancellation sets status",
                        "Cancelled".equals(cancelled.getStatus()));
        }

        private static void testAppointmentInvalidInput() {

                Appointment invalid = new Appointment(
                        -1, LocalDate.now(), "Booked"
                );

                check("Appointment: invalid ID rejected",
                        invalid.getAppointmentID() == 0
                        && invalid.getAppointmentDate() == null);

                Appointment nullDate = new Appointment(
                        2, null, "Booked"
                );

                check("Appointment: null date rejected",
                        nullDate.getAppointmentID() == 0
                        && nullDate.getAppointmentDate() == null);

                Appointment emptyStatus = new Appointment(
                        3, LocalDate.now(), ""
                );

                check("Appointment: empty status rejected",
                        emptyStatus.getAppointmentID() == 0
                        && emptyStatus.getStatus() == null);
        }

        // ================= APPOINTMENT SLOT TESTS =================

        private static void testAppointmentSlotReservationAndRelease() {

                AppointmentSlot slot = new AppointmentSlot(
                        1,
                        LocalDate.now(),
                        LocalTime.of(8, 0),
                        LocalTime.of(8, 30),
                        2,
                        0
                );

                check("AppointmentSlot: initially available",
                        slot.checkAvailability());

                check("AppointmentSlot: first reservation succeeds",
                        slot.reserveSlot() && slot.getBookedCount() == 1);

                check("AppointmentSlot: second reservation succeeds",
                        slot.reserveSlot() && slot.getBookedCount() == 2);

                check("AppointmentSlot: full slot unavailable",
                        !slot.checkAvailability() && !slot.reserveSlot());

                slot.releaseSlot();

                check("AppointmentSlot: release reduces booked count",
                        slot.getBookedCount() == 1
                        && slot.checkAvailability());
        }

        private static void testAppointmentSlotInvalidInput() {

                AppointmentSlot invalidCapacity = new AppointmentSlot(
                        1,
                        LocalDate.now(),
                        LocalTime.of(8, 0),
                        LocalTime.of(8, 30),
                        0,
                        0
                );

                check("AppointmentSlot: invalid capacity rejected",
                        invalidCapacity.getSlotID() == 0
                        && invalidCapacity.getCapacity() == 0);

                AppointmentSlot invalidTime = new AppointmentSlot(
                        2,
                        LocalDate.now(),
                        LocalTime.of(9, 0),
                        LocalTime.of(8, 0),
                        2,
                        0
                );

                check("AppointmentSlot: invalid time rejected",
                        invalidTime.getSlotID() == 0
                        && invalidTime.getStartTime() == null);

                AppointmentSlot overbooked = new AppointmentSlot(
                        3,
                        LocalDate.now(),
                        LocalTime.of(8, 0),
                        LocalTime.of(8, 30),
                        2,
                        3
                );

                check("AppointmentSlot: overbooking rejected",
                        overbooked.getSlotID() == 0
                        && overbooked.getBookedCount() == 0);
        }

        // ================= QUEUE ENTRY TESTS =================

        private static void testQueueEntryValidInputAndStatusUpdate() {

                QueueEntry entry = new QueueEntry(
                        1, 5, "Waiting", LocalDateTime.now()
                );

                entry.updateQueueStatus("Serving");

                check("QueueEntry: valid entry and status update",
                        entry.getQueueID() == 1
                        && entry.getQueueNumber() == 5
                        && "Serving".equals(entry.getQueueStatus())
                        && entry.getCheckInTime() != null);

                entry.updateQueueStatus("");

                check("QueueEntry: invalid status update rejected",
                        "Serving".equals(entry.getQueueStatus()));
        }

        private static void testQueueEntryInvalidInput() {

                QueueEntry invalidID = new QueueEntry(
                        0, 1, "Waiting", LocalDateTime.now()
                );

                check("QueueEntry: invalid ID rejected",
                        invalidID.getQueueID() == 0
                        && invalidID.getQueueNumber() == 0);

                QueueEntry invalidNumber = new QueueEntry(
                        1, 0, "Waiting", LocalDateTime.now()
                );

                check("QueueEntry: invalid queue number rejected",
                        invalidNumber.getQueueID() == 0
                        && invalidNumber.getQueueNumber() == 0);

                QueueEntry nullTime = new QueueEntry(
                        2, 3, "Waiting", null
                );

                check("QueueEntry: null check-in time rejected",
                        nullTime.getQueueID() == 0
                        && nullTime.getCheckInTime() == null);
        }

        // ================= CLINIC STAFF TESTS =================

        private static void testClinicStaffValidInput() {

                ClinicStaff staff = new ClinicStaff(
                        1, "Maria Santos", "Receptionist"
                );

                check("ClinicStaff: valid constructor",
                        staff.getStaffID() == 1
                        && "Maria Santos".equals(staff.getFullName())
                        && "Receptionist".equals(staff.getPosition()));
        }

        private static void testClinicStaffInvalidInput() {

                ClinicStaff invalidID = new ClinicStaff(
                        -1, "Maria", "Receptionist"
                );

                check("ClinicStaff: invalid ID rejected",
                        invalidID.getStaffID() == 0
                        && invalidID.getFullName() == null);

                ClinicStaff emptyName = new ClinicStaff(
                        2, "", "Receptionist"
                );

                check("ClinicStaff: empty name rejected",
                        emptyName.getStaffID() == 0
                        && emptyName.getFullName() == null);

                ClinicStaff emptyPosition = new ClinicStaff(
                        3, "Maria", ""
                );

                check("ClinicStaff: empty position rejected",
                        emptyPosition.getStaffID() == 0
                        && emptyPosition.getPosition() == null);
        }

        // ================= CLINIC POLICY TESTS =================

        private static void testClinicPolicyStoresValues() {

                ClinicPolicy policy = new ClinicPolicy(
                        "Barangay eligibility rules",
                        "Patient verification rules",
                        "Slot capacity rules",
                        "Medical urgency rules"
                );

                check("ClinicPolicy: policy values stored",
                        "Barangay eligibility rules".equals(policy.getBarangayEligibility())
                        && "Patient verification rules".equals(policy.getPatientVerification())
                        && "Slot capacity rules".equals(policy.getSlotCapacity())
                        && "Medical urgency rules".equals(policy.getMedicalUrgency()));
        }

        // ================= CLINIC SERVICE TESTS =================

        private static void testClinicServiceValidInput() {

                ClinicService service = new ClinicService();

                service.selectService(new Scanner("2\n"));

                check("ClinicService: valid service selection",
                        "Dental Consultation".equals(service.getServiceName()));

                service.selectService(new Scanner("5\n"));

                check("ClinicService: selecting another valid service",
                        "Immunization".equals(service.getServiceName()));
        }

        private static void testClinicServiceInvalidInput() {

                ClinicService service = new ClinicService();

                service.selectService(null);

                check("ClinicService: null Scanner handled",
                        "".equals(service.getServiceName()));

                service.selectService(new Scanner("0\n"));

                check("ClinicService: invalid choice handled",
                        "".equals(service.getServiceName()));

                service.selectService(new Scanner("abc\n"));

                check("ClinicService: non-numeric input handled",
                        "".equals(service.getServiceName()));
        }

    // ================= CONSULTATION HISTORY TESTS =================

        private static void testConsultationHistoryOutput() {

                PrintStream originalOut = System.out;
                ByteArrayOutputStream captured = new ByteArrayOutputStream();

                try {
                System.setOut(new PrintStream(captured));

                new ConsultationHistory().displayHistory();

                } finally {
                System.setOut(originalOut);
                }

                check("ConsultationHistory: displays empty-history message",
                        captured.toString().contains("No previous consultation records."));
        }

    // ================= OOP TESTS =================

        private static void testInheritanceAndPolymorphism() {

                Patient patient = new Patient(
                        1, "Juan Dela Cruz", "Bulusan", "Poctol",
                        "09123456789", "Regular", true
                );

                ClinicStaff staff = new ClinicStaff(
                        2, "Maria Santos", "Receptionist"
                );

                // Both classes are treated as Person objects
                Person[] people = {patient, staff};

                check("OOP: Patient inherits from Person",
                        patient instanceof Person);

                check("OOP: ClinicStaff inherits from Person",
                        staff instanceof Person);

                check("OOP: polymorphism identifies different person types",
                        "Patient".equals(people[0].getPersonType())
                        && "Clinic Staff".equals(people[1].getPersonType()));
                }

    // ================= TEST RESULT METHOD =================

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
