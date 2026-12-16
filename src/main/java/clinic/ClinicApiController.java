
package clinic;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import jakarta.servlet.http.HttpSession;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api")
public class ClinicApiController {
    private final ClinicService clinicService;
    private final ClinicAuthService authService;
    private final ClinicSettingsStore settingsStore;

    public ClinicApiController(ClinicService clinicService, ClinicAuthService authService,
                               ClinicSettingsStore settingsStore) {
        this.clinicService = clinicService;
        this.authService = authService;
        this.settingsStore = settingsStore;
        this.clinicService.setDesignatedBarangay(settingsStore.getSettings().designatedBarangay());
    }

    @GetMapping("/clinic-settings")
    public ClinicSettingsStore.ClinicSettings publicClinicSettings() {
        return settingsStore.getSettings();
    }

    @GetMapping("/services")
    public List<String> services() {
        return clinicService.getAvailableServices();
    }

    @PostMapping("/auth/patient/register")
    @ResponseStatus(HttpStatus.CREATED)
    public AuthResponse registerPatient(@RequestBody PatientRegistrationRequest request,
                                        HttpSession session,
                                        HttpServletRequest servletRequest) {
        try {
            authService.validateNewPatientAccount(request.username(), request.password());
            clinicService.validateBarangayEligibility(request.barangay());

            Patient patient = clinicService.registerPatient(
                    request.fullName(),
                    request.address(),
                    request.barangay(),
                    request.contactNumber(),
                    request.classification()
            );

            authService.createPatientAccount(request.username(), request.password(), patient.getPatientID());

            servletRequest.changeSessionId();
            session.setAttribute("role", "PATIENT");
            session.setAttribute("username", request.username().trim().toLowerCase());
            session.setAttribute("patientId", patient.getPatientID());

            return new AuthResponse("PATIENT", patient.getPatientID(), patient.getFullName());
        } catch (IllegalArgumentException ex) {
            throw badRequest(ex);
        }
    }

    @PostMapping("/auth/patient/login")
    public AuthResponse patientLogin(@RequestBody LoginRequest request,
                                     HttpSession session,
                                     HttpServletRequest servletRequest) {
        try {
            int patientId = authService.authenticatePatient(request.username(), request.password());
            Patient patient = clinicService.getPatient(patientId);

            servletRequest.changeSessionId();
            session.setAttribute("role", "PATIENT");
            session.setAttribute("username", request.username().trim().toLowerCase());
            session.setAttribute("patientId", patientId);

            return new AuthResponse("PATIENT", patientId, patient.getFullName());
        } catch (IllegalArgumentException ex) {
            throw unauthorized(ex);
        }
    }

    @PostMapping("/auth/staff/login")
    public AuthResponse staffLogin(@RequestBody LoginRequest request,
                                   HttpSession session,
                                   HttpServletRequest servletRequest) {
        String role = authService.authenticateStaffRole(request.username(), request.password());

        if (role == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid staff credentials.");
        }

        servletRequest.changeSessionId();
        session.setAttribute("role", role);
        session.setAttribute("username", request.username().trim().toLowerCase());
        session.removeAttribute("patientId");

        return new AuthResponse(
                role,
                null,
                role.equals("ADMIN") ? "Clinic Administrator" : "Clinic Staff"
        );
    }

    @PostMapping("/auth/doctor/login")
    public AuthResponse doctorLogin(@RequestBody LoginRequest request,
                                    HttpSession session,
                                    HttpServletRequest servletRequest) {
        String role = authService.authenticateDoctor(request.username(), request.password());

        if (role == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid doctor credentials.");
        }

        servletRequest.changeSessionId();
        session.setAttribute("role", "DOCTOR");
        session.setAttribute("username", request.username().trim().toLowerCase());
        session.removeAttribute("patientId");

        return new AuthResponse("DOCTOR", null, getDoctorDisplayName(request.username()));
    }

    @PostMapping("/admin/accounts/staff")
    @ResponseStatus(HttpStatus.CREATED)
    public MessageResponse createAdminStaffAccount(@RequestBody StaffAccountRequest request,
                                                   HttpSession session) {
        try {
            authService.createStaffAccount(request.username(), request.password());
            return new MessageResponse("Staff account created successfully.");
        } catch (IllegalArgumentException ex) {
            throw badRequest(ex);
        }
    }

    @PostMapping("/admin/accounts/doctor")
    @ResponseStatus(HttpStatus.CREATED)
    public MessageResponse createAdminDoctorAccount(@RequestBody StaffAccountRequest request,
                                                    HttpSession session) {
        try {
            authService.createDoctorAccount(request.username(), request.password());
            return new MessageResponse("Doctor account created successfully.");
        } catch (IllegalArgumentException ex) {
            throw badRequest(ex);
        }
    }

    @DeleteMapping("/admin/accounts/staff/{username}")
    public MessageResponse deleteAdminStaffAccount(@PathVariable String username,
                                                   HttpSession session) {
        try {
            authService.deleteStaffAccount(username);
            return new MessageResponse("Staff account deleted.");
        } catch (IllegalArgumentException ex) {
            throw badRequest(ex);
        }
    }

    @DeleteMapping("/admin/accounts/doctor/{username}")
    public MessageResponse deleteAdminDoctorAccount(@PathVariable String username,
                                                    HttpSession session) {
        try {
            authService.deleteDoctorAccount(username);
            return new MessageResponse("Doctor account deleted.");
        } catch (IllegalArgumentException ex) {
            throw badRequest(ex);
        }
    }

    @GetMapping("/admin/accounts")
    public EmployeeAccounts adminAccounts(HttpSession session) {
        return new EmployeeAccounts(
                authService.getStaffUsernames(),
                authService.getDoctorUsernames()
        );
    }

    @GetMapping("/doctor/appointments")
    public List<Appointment> doctorAppointments(HttpSession session) {
        requireDoctor(session);
        return clinicService.getAppointments();
    }

    @GetMapping("/doctor/queue")
    public List<QueueEntry> doctorQueue(HttpSession session) {
        requireDoctor(session);
        return clinicService.getQueue();
    }

    @GetMapping("/doctor/patients/{id}")
    public Patient doctorPatient(@PathVariable int id, HttpSession session) {
        requireDoctor(session);

        try {
            return clinicService.getPatient(id);
        } catch (IllegalArgumentException ex) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, ex.getMessage());
        }
    }

    @PatchMapping("/doctor/appointments/{id}")
    public Appointment doctorUpdateAppointment(@PathVariable int id,
                                               @RequestBody StatusRequest request,
                                               HttpSession session) {
        requireDoctor(session);

        if (request == null || request.status() == null ||
                !List.of("In Consultation", "Done").contains(request.status())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Doctors may only start or complete a consultation. Staff handles check-in and cancellations."
            );
        }

        try {
            return clinicService.updateAppointmentStatus(id, request.status());
        } catch (IllegalArgumentException ex) {
            throw badRequest(ex);
        }
    }

    @PostMapping("/auth/logout")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void logout(HttpSession session) {
        session.invalidate();
    }

    @GetMapping("/auth/me")
    public AuthResponse currentUser(HttpServletRequest request) {
        // Do not create an anonymous session while checking whether the visitor is signed in.
        HttpSession session = request.getSession(false);

        String role = session == null ? null : (String) session.getAttribute("role");

        if (role == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Please sign in.");
        }

        if ("PATIENT".equals(role)) {
            Patient patient = clinicService.getPatient(
                    (Integer) session.getAttribute("patientId")
            );

            return new AuthResponse(
                    role,
                    patient.getPatientID(),
                    patient.getFullName()
            );
        }

        String displayName = switch (role) {
            case "ADMIN" -> "Clinic Administrator";
            case "STAFF" -> "Clinic Staff";
            case "DOCTOR" -> getDoctorDisplayName(
                    (String) session.getAttribute("username")
            );
            default -> "Clinic User";
        };

        return new AuthResponse(role, null, displayName);
    }

    @GetMapping("/patient/profile")
    public Patient patientProfile(HttpSession session) {
        return clinicService.getPatient(requirePatient(session));
    }

    @PutMapping("/patient/profile")
    public Patient updatePatientProfile(@RequestBody PatientProfileRequest request,
                                        HttpSession session) {
        try {
            return clinicService.updatePatientProfile(
                    requirePatient(session),
                    request.fullName(),
                    request.address(),
                    request.barangay(),
                    request.contactNumber()
            );
        } catch (IllegalArgumentException ex) {
            throw badRequest(ex);
        }
    }

    @GetMapping("/patient/appointments")
    public List<Appointment> myAppointments(HttpSession session) {
        return clinicService.getAppointmentsForPatient(requirePatient(session));
    }

    @GetMapping("/patient/queue")
    public List<QueueEntry> myQueue(HttpSession session) {
        return clinicService.getQueueForPatient(requirePatient(session));
    }

    @GetMapping("/patient/slots")
    public List<AppointmentSlot> availableSlots(
            @RequestParam LocalDate date,
            @RequestParam String consultationService,
            HttpSession session) {
        requirePatient(session);
        return clinicService.getAvailableSlots(date, consultationService);
    }

    @PostMapping("/patient/appointments")
    @ResponseStatus(HttpStatus.CREATED)
    public Appointment bookAppointment(@RequestBody PatientAppointmentRequest request,
                                       HttpSession session) {
        requirePatient(session);

        try {
            return clinicService.bookAppointment(
                    requirePatient(session),
                    request.slotId()
            );
        } catch (IllegalArgumentException ex) {
            throw badRequest(ex);
        }
    }

    @PatchMapping("/patient/appointments/{id}/cancel")
    public Appointment cancelOwnAppointment(@PathVariable int id, HttpSession session) {
        try {
            return clinicService.cancelPatientAppointment(
                    requirePatient(session),
                    id
            );
        } catch (IllegalArgumentException ex) {
            throw badRequest(ex);
        }
    }

    @GetMapping("/staff/services")
    public List<ServiceOption> staffServices(HttpSession session) {
        List<String> active = clinicService.getAvailableServices();

        return clinicService.getAllServices()
                .stream()
                .map(name -> new ServiceOption(name, active.contains(name)))
                .toList();
    }

    @PutMapping("/staff/services")
    public MessageResponse updateServices(@RequestBody ServicesRequest request,
                                          HttpSession session) {
        try {
            clinicService.setAvailableServices(request.availableServices());
            return new MessageResponse("Consultation services updated.");
        } catch (IllegalArgumentException ex) {
            throw badRequest(ex);
        }
    }

    @GetMapping("/staff/settings")
    public ClinicSettingsStore.ClinicSettings staffSettings(HttpSession session) {
        return settingsStore.getSettings();
    }

    @PutMapping("/staff/settings")
    public ClinicSettingsStore.ClinicSettings updateStaffSettings(
            @RequestBody ClinicSettingsRequest request,
            HttpSession session) {
        try {
            ClinicSettingsStore.ClinicSettings saved =
                    settingsStore.updateSettings(
                            request.clinicName(),
                            request.designatedBarangay()
                    );

            clinicService.setDesignatedBarangay(saved.designatedBarangay());
            return saved;
        } catch (IllegalArgumentException ex) {
            throw badRequest(ex);
        }
    }

    @GetMapping("/staff/weekly-schedule")
    public List<ClinicWeeklyScheduleStore.DaySchedule> weeklySchedule(HttpSession session) {
        return clinicService.getWeeklySchedule();
    }

    @PutMapping("/staff/weekly-schedule")
    public List<ClinicWeeklyScheduleStore.DaySchedule> updateWeeklySchedule(
            @RequestBody WeeklyScheduleRequest request,
            HttpSession session) {
        if (request == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Weekly schedule details are required."
            );
        }

        try {
            return clinicService.updateWeeklySchedule(request.days());
        } catch (IllegalArgumentException ex) {
            throw badRequest(ex);
        }
    }

    @GetMapping("/staff/patients")
    public List<Patient> patients(HttpSession session) {
        return clinicService.getPatients();
    }

    @PatchMapping("/staff/patients/{id}/verify")
    public Patient verifyPatient(@PathVariable int id, HttpSession session) {
        try {
            return clinicService.verifyPatient(id);
        } catch (IllegalArgumentException ex) {
            throw badRequest(ex);
        }
    }

    @PostMapping("/staff/walkins")
    @ResponseStatus(HttpStatus.CREATED)
    public WalkInResponse registerWalkIn(@RequestBody WalkInRequest request,
                                         HttpSession session) {
        try {
            clinicService.validateBarangayEligibility(request.barangay());

            Patient patient = clinicService.findMatchingPatient(
                    request.fullName(),
                    request.address(),
                    request.contactNumber()
            );

            if (patient == null) {
                patient = clinicService.registerPatient(
                        request.fullName(),
                        request.address(),
                        request.barangay(),
                        request.contactNumber(),
                        request.classification()
                );
            }

            if (!patient.isEligibilityVerified()) {
                patient = clinicService.verifyPatient(patient.getPatientID());
            }

            if (request.slotId() != null) {
                Appointment appointment = clinicService.bookAppointment(
                        patient.getPatientID(),
                        request.slotId()
                );

                return new WalkInResponse(patient, null, appointment);
            }

            QueueEntry entry = clinicService.checkInPatient(patient.getPatientID());
            return new WalkInResponse(patient, entry, null);

        } catch (IllegalArgumentException ex) {
            throw badRequest(ex);
        }
    }

    @PostMapping("/staff/queue")
    @ResponseStatus(HttpStatus.CREATED)
    public QueueEntry checkIn(@RequestBody CheckInRequest request,
                              HttpSession session) {
        try {
            if (request.slotId() != null) {
                clinicService.bookAppointment(
                        request.patientId(),
                        request.slotId()
                );
                return null;
            }

            return clinicService.checkInPatient(request.patientId());
        } catch (IllegalArgumentException ex) {
            throw badRequest(ex);
        }
    }

    @GetMapping("/staff/queue")
    public List<QueueEntry> queue(HttpSession session) {
        return clinicService.getQueue();
    }

    @PatchMapping("/staff/queue/{id}")
    public QueueEntry updateQueue(@PathVariable int id,
                                  @RequestBody StatusRequest request,
                                  HttpSession session) {
        try {
            return clinicService.updateQueueStatus(id, request.status());
        } catch (IllegalArgumentException ex) {
            throw badRequest(ex);
        }
    }

    @GetMapping("/staff/slots")
    public List<AppointmentSlot> staffSlots(HttpSession session) {
        return clinicService.getAppointmentSlots();
    }

    @PostMapping("/staff/slots/generate")
    public MessageResponse generateSlots(
            @RequestParam(defaultValue = "7") int days,
            HttpSession session) {
        try {
            int generated = clinicService.generateSlotsForNextDays(days);

            return new MessageResponse(
                    "Generated " + generated +
                    " new appointment time slots for the next " + days +
                    " days. Existing slots and bookings were kept."
            );
        } catch (IllegalArgumentException ex) {
            throw badRequest(ex);
        }
    }

    @PostMapping("/staff/slots")
    @ResponseStatus(HttpStatus.CREATED)
    public List<AppointmentSlot> createSlot(@RequestBody SlotRequest request,
                                            HttpSession session) {
        try {
            return clinicService.createAppointmentSchedule(
                    request.date(),
                    request.startTime(),
                    request.endTime(),
                    request.durationMinutes(),
                    request.capacity(),
                    request.consultationService()
            );
        } catch (IllegalArgumentException ex) {
            throw badRequest(ex);
        }
    }

    @PatchMapping("/staff/slots/{id}")
    public MessageResponse updateSlot(@PathVariable int id,
                                    @RequestBody SlotCapacityRequest request,
                                    HttpSession session) {
        try {
            clinicService.updateAppointmentSlot(id, request.capacity());
            return new MessageResponse("Slot capacity updated.");
        } catch (IllegalArgumentException ex) {
            throw badRequest(ex);
        }
    }

    @DeleteMapping("/staff/slots/{id}")
    public MessageResponse deleteSlot(@PathVariable int id,
                                      HttpSession session) {
        try {
            clinicService.deleteAppointmentSlot(id);
            return new MessageResponse("Time slot deleted.");
        } catch (IllegalArgumentException ex) {
            throw badRequest(ex);
        }
    }

    @GetMapping("/staff/appointments")
    public List<Appointment> appointments(HttpSession session) {
        return clinicService.getAppointments();
    }

    @PatchMapping("/staff/appointments/{id}")
    public Appointment updateAppointment(@PathVariable int id,
                                         @RequestBody StatusRequest request,
                                         HttpSession session) {
        try {
            return clinicService.updateAppointmentStatus(id, request.status());
        } catch (IllegalArgumentException ex) {
            throw badRequest(ex);
        }
    }

    private int requirePatient(HttpSession session) {
        if (session == null || !"PATIENT".equals(session.getAttribute("role"))) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Please sign in to your patient account."
            );
        }

        Object patientId = session.getAttribute("patientId");

        if (!(patientId instanceof Integer id)) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Your patient session is incomplete. Please sign out and sign in again."
            );
        }

        return id;
    }

    private void requireDoctor(HttpSession session) {
        if (session == null || !"DOCTOR".equals(session.getAttribute("role"))) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Please sign in to your doctor account."
            );
        }
    }

    private String getDoctorDisplayName(String username) {
        if (username == null || username.isBlank()) {
            return "Doctor";
        }

        String formattedUsername = username.trim();

        if (formattedUsername.regionMatches(true, 0, "Dr. ", 0, 4)) {
            return formattedUsername;
        }

        return "Dr. " + formattedUsername;
    }

    private ResponseStatusException badRequest(IllegalArgumentException ex) {
        return new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                ex.getMessage()
        );
    }

    private ResponseStatusException unauthorized(IllegalArgumentException ex) {
        return new ResponseStatusException(
                HttpStatus.UNAUTHORIZED,
                ex.getMessage()
        );
    }

    public record LoginRequest(String username, String password) {}
    public record StaffAccountRequest(String username, String password) {}
    public record EmployeeAccounts(List<String> staff, List<String> doctors) {}
    public record SlotRequest(LocalDate date, LocalTime startTime, LocalTime endTime,
                            int durationMinutes, int capacity, String consultationService) {}
    public record SlotCapacityRequest(int capacity) {}
    public record WeeklyScheduleRequest(List<ClinicWeeklyScheduleStore.DaySchedule> days) {}
    public record ServiceOption(String name, boolean enabled) {}
    public record ServicesRequest(List<String> availableServices) {}
    public record MessageResponse(String message) {}
    public record PatientRegistrationRequest(String fullName, String address, String barangay,
                                            String contactNumber, String classification,
                                            String username, String password) {}
    public record PatientAppointmentRequest(int slotId) {}
    public record PatientProfileRequest(String fullName, String address,
                                        String barangay, String contactNumber) {}
    public record CheckInRequest(int patientId, Integer slotId) {}
    public record WalkInRequest(String fullName, String address, String barangay,
                                String contactNumber, String classification, Integer slotId) {}
    public record WalkInResponse(Patient patient, QueueEntry queueEntry,
                                Appointment appointment) {}
    public record StatusRequest(String status) {}
    public record ClinicSettingsRequest(String clinicName, String designatedBarangay) {}
    public record AuthResponse(String role, Integer patientId, String displayName) {}
}
