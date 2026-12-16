package clinic;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Scanner;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

/** Shared application logic used by both the console and web interfaces. */
public class ClinicService implements AppointmentManagement, QueueManagement {

    private static final List<String> SERVICES = List.of(
            "General Checkup", "Dental Consultation",
            "Maternal/Prenatal Consultation", "Pediatric Consultation", "Immunization");

    private final Map<Integer, Patient> patients = new ConcurrentHashMap<>();
    private final Map<Integer, QueueEntry> queueEntries = new ConcurrentHashMap<>();
    private final Map<Integer, Appointment> appointments = new ConcurrentHashMap<>();
    private final Map<Integer, AppointmentSlot> appointmentSlots = new ConcurrentHashMap<>();
    private final AtomicInteger slotIds = new AtomicInteger(1);
    private final java.util.Set<String> activeServices = ConcurrentHashMap.newKeySet();
    private final AtomicInteger patientIds = new AtomicInteger(1);
    private final AtomicInteger queueIds = new AtomicInteger(1);
    private final AtomicInteger appointmentIds = new AtomicInteger(1);
    private final AtomicInteger queueNumbers = new AtomicInteger(1);
    private volatile String serviceName = "";
    private volatile String designatedBarangay = "";
    private volatile ClinicWeeklyScheduleStore weeklyScheduleStore;

    public ClinicService() {
        activeServices.addAll(SERVICES);
        loadData();
    }

    private void loadData() {
        int maxPatient=0, maxQueue=0, maxQueueNo=0, maxAppointment=0, maxSlot=0;
        for (List<String> r : ClinicCsvStore.read("patients.csv")) {
            Patient p = new Patient(Integer.parseInt(r.get(0)), r.get(1), r.get(2), r.get(3), r.get(4), r.get(5), Boolean.parseBoolean(r.get(6)));
            patients.put(p.getPatientID(), p); maxPatient=Math.max(maxPatient,p.getPatientID());
        }
        for (List<String> r : ClinicCsvStore.read("queue.csv")) {
            QueueEntry q = new QueueEntry(Integer.parseInt(r.get(0)), Integer.parseInt(r.get(1)), Integer.parseInt(r.get(2)), r.get(3), LocalDateTime.parse(r.get(4)));
            queueEntries.put(q.getQueueID(),q); maxQueue=Math.max(maxQueue,q.getQueueID()); maxQueueNo=Math.max(maxQueueNo,q.getQueueNumber());
        }
        for (List<String> r : ClinicCsvStore.read("slots.csv")) {
            AppointmentSlot a = new AppointmentSlot(Integer.parseInt(r.get(0)), LocalDate.parse(r.get(1)), LocalTime.parse(r.get(2)), LocalTime.parse(r.get(3)), Integer.parseInt(r.get(4)), Integer.parseInt(r.get(5)), r.get(6));
            appointmentSlots.put(a.getSlotID(),a); maxSlot=Math.max(maxSlot,a.getSlotID());
        }
        for (List<String> r : ClinicCsvStore.read("appointments.csv")) {
            Appointment a = new Appointment(Integer.parseInt(r.get(0)),Integer.parseInt(r.get(1)),LocalDate.parse(r.get(2)),r.get(3),r.get(4),Integer.parseInt(r.get(5)),r.get(6).isBlank()?null:LocalTime.parse(r.get(6)),r.get(7).isBlank()?null:LocalTime.parse(r.get(7)));
            appointments.put(a.getAppointmentID(),a); maxAppointment=Math.max(maxAppointment,a.getAppointmentID());
        }
        for (QueueEntry entry : queueEntries.values()) {
            if (!entry.getCheckInTime().toLocalDate().equals(LocalDate.now())
                    || !List.of("Waiting", "Serving").contains(entry.getQueueStatus())) continue;
            appointments.values().stream()
                    .filter(a -> a.getPatientID() == entry.getPatientID()
                            && a.getAppointmentDate().equals(LocalDate.now())
                            && "Booked".equals(a.getStatus()))
                    .min(Comparator.comparing(Appointment::getAppointmentStartTime,
                            Comparator.nullsLast(Comparator.naturalOrder())))
                    .ifPresent(a -> a.updateStatus("Check-in"));
        }
        List<List<String>> serviceRows=ClinicCsvStore.read("services.csv");
        if (!serviceRows.isEmpty()) { activeServices.clear(); for(List<String> r:serviceRows) if(Boolean.parseBoolean(r.get(1))) activeServices.add(r.get(0)); }
        patientIds.set(maxPatient+1); queueIds.set(maxQueue+1); queueNumbers.set(maxQueueNo+1); slotIds.set(maxSlot+1); appointmentIds.set(maxAppointment+1);
    }

    private synchronized void saveData() {
        ClinicCsvStore.write("patients.csv", "patient_id,full_name,address,barangay,contact_number,classification,verified", patients.values().stream().sorted(Comparator.comparingInt(Patient::getPatientID)).map(p -> List.of(""+p.getPatientID(),p.getFullName(),p.getAddress(),p.getBarangay(),p.getContactNumber(),p.getClassification(),""+p.isEligibilityVerified())).toList());
        ClinicCsvStore.write("queue.csv", "queue_id,queue_number,patient_id,status,check_in_time", queueEntries.values().stream().sorted(Comparator.comparingInt(QueueEntry::getQueueID)).map(q -> List.of(""+q.getQueueID(),""+q.getQueueNumber(),""+q.getPatientID(),q.getQueueStatus(),q.getCheckInTime().toString())).toList());
        ClinicCsvStore.write("slots.csv", "slot_id,date,start_time,end_time,capacity,booked_count,service", appointmentSlots.values().stream().sorted(Comparator.comparingInt(AppointmentSlot::getSlotID)).map(a -> List.of(""+a.getSlotID(),a.getSlotDate().toString(),a.getStartTime().toString(),a.getEndTime().toString(),""+a.getCapacity(),""+a.getBookedCount(),a.getConsultationService())).toList());
        ClinicCsvStore.write("appointments.csv", "appointment_id,patient_id,date,status,service,slot_id,start_time,end_time", appointments.values().stream().sorted(Comparator.comparingInt(Appointment::getAppointmentID)).map(a -> List.of(""+a.getAppointmentID(),""+a.getPatientID(),a.getAppointmentDate().toString(),a.getStatus(),a.getConsultationService(),""+a.getSlotID(),a.getAppointmentStartTime()==null?"":a.getAppointmentStartTime().toString(),a.getAppointmentEndTime()==null?"":a.getAppointmentEndTime().toString())).toList());
        ClinicCsvStore.write("services.csv", "service,enabled", SERVICES.stream().map(v -> List.of(v,""+activeServices.contains(v))).toList());
    }

    public synchronized void setWeeklyScheduleStore(ClinicWeeklyScheduleStore store) {
        this.weeklyScheduleStore = store;
    }

    public List<ClinicWeeklyScheduleStore.DaySchedule> getWeeklySchedule() {
        if (weeklyScheduleStore == null) return List.of();
        return weeklyScheduleStore.getSchedules();
    }

    public synchronized List<ClinicWeeklyScheduleStore.DaySchedule> updateWeeklySchedule(List<ClinicWeeklyScheduleStore.DaySchedule> schedule) {
        if (weeklyScheduleStore == null) throw new IllegalStateException("Weekly schedule service is unavailable.");
        if (schedule == null) throw new IllegalArgumentException("Configure all seven days of the week.");
        Map<java.time.DayOfWeek, ClinicWeeklyScheduleStore.DaySchedule> proposed = new java.util.EnumMap<>(java.time.DayOfWeek.class);
        for (ClinicWeeklyScheduleStore.DaySchedule day : schedule) {
            if (day != null && day.day() != null) proposed.put(day.day(), day);
        }
        for (Appointment appointment : appointments.values()) {
            if (!List.of("Booked", "Check-in", "In Consultation").contains(appointment.getStatus())) continue;
            ClinicWeeklyScheduleStore.DaySchedule day = proposed.get(appointment.getAppointmentDate().getDayOfWeek());
            LocalTime start = appointment.getAppointmentStartTime();
            LocalTime end = appointment.getAppointmentEndTime();
            if (day == null || !day.open() || start == null || end == null || start.isBefore(day.openingTime())
                    || end.isAfter(day.closingTime()) || (start.isBefore(day.lunchEnd()) && end.isAfter(day.lunchStart()))) {
                throw new IllegalArgumentException("This schedule change conflicts with an existing active appointment. Resolve that appointment before changing the operating hours.");
            }
        }
        return weeklyScheduleStore.update(schedule);
    }

    private synchronized void ensureWeeklySlots(LocalDate date, String service) {
        if (weeklyScheduleStore == null || date == null || !activeServices.contains(service)) return;
        ClinicWeeklyScheduleStore.DaySchedule day = weeklyScheduleStore.getSchedules().stream()
                .filter(item -> item.day() == date.getDayOfWeek()).findFirst().orElse(null);
        if (day == null || !day.open()) return;
        createPeriodSlots(date, day.openingTime(), day.lunchStart(), day, service);
        createPeriodSlots(date, day.lunchEnd(), day.closingTime(), day, service);
        saveData();
    }

    private void createPeriodSlots(LocalDate date, LocalTime start, LocalTime end,
                                   ClinicWeeklyScheduleStore.DaySchedule schedule, String service) {
        LocalTime current = start;
        while (current.isBefore(end)) {
            LocalTime next = current.plusMinutes(schedule.durationMinutes());
            LocalTime slotStart = current;
            LocalTime slotEnd = next;
            boolean exists = appointmentSlots.values().stream().anyMatch(slot -> slot.getSlotDate().equals(date)
                    && slot.getConsultationService().equals(service)
                    && slot.getStartTime().equals(slotStart) && slot.getEndTime().equals(slotEnd));
            if (!exists) {
                AppointmentSlot slot = new AppointmentSlot(slotIds.getAndIncrement(), date, current, next,
                        schedule.capacity(), 0, service);
                appointmentSlots.put(slot.getSlotID(), slot);
            }
            current = next;
        }
    }

    public synchronized void setDesignatedBarangay(String barangay) {
        designatedBarangay = barangay == null ? "" : barangay.trim();
    }

    public String getDesignatedBarangay() {
        return designatedBarangay;
    }

    public String getServiceName() {
        return serviceName;
    }

    public List<String> getAvailableServices() {
        return SERVICES.stream().filter(activeServices::contains).toList();
    }

    public List<String> getAllServices() { return SERVICES; }

    public synchronized void setAvailableServices(List<String> services) {
        if (services == null || services.isEmpty()) throw new IllegalArgumentException("At least one consultation service must remain available.");
        if (!SERVICES.containsAll(services)) throw new IllegalArgumentException("One or more consultation services are invalid.");
        activeServices.clear();
        activeServices.addAll(services);
        saveData();
    }

    // Retained for the original console workflow.
    public void selectService(Scanner input) {
        System.out.println("\n===== CONSULTATION SERVICES =====");
        for (int i = 0; i < SERVICES.size(); i++) {
            System.out.println("[" + (i + 1) + "] " + SERVICES.get(i));
        }
        System.out.print("Select service: ");
        if (input == null || !input.hasNextInt()) {
            System.out.println("Please enter a number.");
            if (input != null && input.hasNextLine()) input.nextLine();
            serviceName = "";
            return;
        }
        int choice = input.nextInt();
        if (choice < 1 || choice > SERVICES.size()) {
            serviceName = "";
            System.out.println("Invalid service selection.");
            return;
        }
        serviceName = SERVICES.get(choice - 1);
        System.out.println("Selected service: " + serviceName);
    }

    public synchronized Patient registerPatient(String fullName, String address, String barangay,
                                   String contactNumber, String classification) {
        if (fullName == null || fullName.isBlank()) {
            throw new IllegalArgumentException("Full name is required.");
        }
        if (address == null || address.isBlank()) {
            throw new IllegalArgumentException("Address is required.");
        }
        if (barangay == null || barangay.isBlank()) throw new IllegalArgumentException("Barangay is required.");
        if (!designatedBarangay.isBlank()) {
            validateBarangayEligibility(barangay);
        }
        if (contactNumber == null || !contactNumber.matches("[0-9]{11}")) {
            throw new IllegalArgumentException("Contact number must contain exactly 11 digits.");
        }
        if (classification == null || !List.of("Regular", "Senior", "PWD", "Pregnant", "Child", "Infant").contains(classification)) {
            throw new IllegalArgumentException("Please select a valid patient classification.");
        }
        Patient duplicate = findMatchingPatient(fullName, address, contactNumber);
        if (duplicate != null) throw new IllegalArgumentException("A patient with the same name, address, and contact number is already registered (Patient #" + duplicate.getPatientID() + "). Use the existing patient record instead.");
        int id = patientIds.getAndIncrement();
        Patient patient = new Patient(id, fullName.trim(), address.trim(), barangay.trim(), contactNumber,
                classification, false);
        if (patient.getPersonID() == 0 || patient.getAddress() == null) {
            patients.remove(id);
            throw new IllegalArgumentException("Invalid patient information.");
        }
        patients.put(id, patient);
        saveData();
        return patient;
    }


    public Patient findMatchingPatient(String fullName, String address, String contactNumber) {
        if (fullName == null || address == null || contactNumber == null) return null;
        return patients.values().stream().filter(p -> p.getContactNumber().equals(contactNumber.trim())
                && p.getFullName().equalsIgnoreCase(fullName.trim())
                && p.getAddress().equalsIgnoreCase(address.trim())).findFirst().orElse(null);
    }

    public void validateBarangayEligibility(String barangay) {
        if (designatedBarangay.isBlank()) {
            throw new IllegalArgumentException("Clinic barangay is not configured. Set CLINIC_BARANGAY_NAME before enabling registration.");
        }
        if (barangay == null || !designatedBarangay.equalsIgnoreCase(barangay.trim())) {
            throw new IllegalArgumentException("Registration is limited to residents of " + designatedBarangay + ".");
        }
    }

    public List<Patient> getPatients() {
        return patients.values().stream().sorted(Comparator.comparingInt(Patient::getPatientID)).toList();
    }

    public Patient getPatient(int id) {
        Patient patient = patients.get(id);
        if (patient == null) throw new IllegalArgumentException("Patient not found.");
        return patient;
    }

    public synchronized QueueEntry checkInPatient(int patientId) {
        getPatient(patientId);
        QueueEntry existing = queueEntries.values().stream().filter(q -> q.getPatientID() == patientId
                && q.getCheckInTime().toLocalDate().equals(LocalDate.now())
                && List.of("Waiting", "Serving").contains(q.getQueueStatus())).findFirst().orElse(null);
        if (existing != null) return existing;
        Appointment todaysBooking = appointments.values().stream()
                .filter(a -> a.getPatientID() == patientId
                        && a.getAppointmentDate().equals(LocalDate.now())
                        && "Booked".equals(a.getStatus()))
                .min(Comparator.comparing(Appointment::getAppointmentStartTime,
                        Comparator.nullsLast(Comparator.naturalOrder())))
                .orElse(null);
        if (todaysBooking != null) todaysBooking.updateStatus("Check-in");
        int id = queueIds.getAndIncrement();
        QueueEntry entry = new QueueEntry(id, queueNumbers.getAndIncrement(), patientId, "Waiting", LocalDateTime.now());
        queueEntries.put(id, entry);
        renumberTodayQueueByAppointmentTime();
        saveData();
        return entry;
    }

    private void renumberTodayQueueByAppointmentTime() {
        List<QueueEntry> todaysEntries = queueEntries.values().stream()
                .filter(entry -> entry.getCheckInTime().toLocalDate().equals(LocalDate.now()))
                .sorted(Comparator.comparing(this::getQueueSortTime)
                        .thenComparing(QueueEntry::getCheckInTime)
                        .thenComparingInt(QueueEntry::getQueueID))
                .toList();
        for (int index = 0; index < todaysEntries.size(); index++) {
            todaysEntries.get(index).setQueueNumber(index + 1);
        }
    }

    public List<QueueEntry> getQueue() {
        return queueEntries.values().stream().filter(entry -> entry.getCheckInTime().toLocalDate().equals(LocalDate.now()))
                .filter(entry -> List.of("Waiting", "Serving").contains(entry.getQueueStatus()))
                .sorted(Comparator.comparingInt(QueueEntry::getQueueNumber))
                .toList();
    }

    public List<QueueEntry> getQueueForPatient(int patientId) {
        getPatient(patientId);
        return queueEntries.values().stream()
                .filter(entry -> entry.getPatientID() == patientId && entry.getCheckInTime().toLocalDate().equals(LocalDate.now())
                        && List.of("Waiting", "Serving").contains(entry.getQueueStatus()))
                .sorted(Comparator.comparingInt(QueueEntry::getQueueNumber)).toList();
    }

    private Appointment getCheckedInAppointment(int patientId) {
        return appointments.values().stream()
                .filter(a -> a.getPatientID() == patientId && a.getAppointmentDate().equals(LocalDate.now())
                        && List.of("Check-in", "In Consultation").contains(a.getStatus()))
                .min(Comparator.comparing(Appointment::getAppointmentStartTime,
                        Comparator.nullsLast(Comparator.naturalOrder())))
                .orElse(null);
    }

    private LocalDateTime getQueueSortTime(QueueEntry entry) {
        Appointment appointment = appointments.values().stream()
                .filter(item -> item.getPatientID() == entry.getPatientID()
                        && item.getAppointmentDate().equals(entry.getCheckInTime().toLocalDate())
                        && item.getAppointmentStartTime() != null
                        && !List.of("Cancelled").contains(item.getStatus()))
                .min(Comparator.comparing(Appointment::getAppointmentStartTime))
                .orElse(null);
        if (appointment == null) return entry.getCheckInTime();
        LocalDateTime reservedTime = LocalDateTime.of(appointment.getAppointmentDate(),
                appointment.getAppointmentStartTime());
        return reservedTime.isAfter(entry.getCheckInTime()) ? reservedTime : entry.getCheckInTime();
    }

    public QueueEntry updateQueueStatus(int queueId, String status) {
        QueueEntry entry = queueEntries.get(queueId);
        if (entry == null) throw new IllegalArgumentException("Queue entry not found.");
        if (!List.of("Waiting", "Serving", "Completed", "Cancelled").contains(status)) {
            throw new IllegalArgumentException("Invalid queue status.");
        }
        entry.updateQueueStatus(status);
        Appointment appointment = getCheckedInAppointment(entry.getPatientID());
        if (appointment != null) {
            if ("Serving".equals(status)) {
                appointment.updateStatus("In Consultation");
            } else if ("Completed".equals(status)) {
                appointment.updateStatus("Done");
            } else if ("Cancelled".equals(status)) {
                appointment.updateStatus("Cancelled");
                AppointmentSlot slot = appointmentSlots.get(appointment.getSlotID());
                if (slot != null) slot.releaseSlot();
            }
        }
        saveData();
        return entry;
    }

    public Appointment bookAppointment(int patientId, LocalDate date) {
        String selectedService = SERVICES.contains(serviceName) ? serviceName : SERVICES.get(0);
        return bookAppointment(patientId, date, selectedService);
    }

    public synchronized Appointment bookAppointment(int patientId, LocalDate date, String consultationService) {
        throw new IllegalArgumentException("Choose an exact available appointment time before booking.");
    }

    public synchronized Appointment bookAppointment(int patientId, int slotId) {
        Patient patient = getPatient(patientId);
        if (!patient.isEligibilityVerified()) {
            throw new IllegalArgumentException("Your patient information must be verified by clinic staff before booking an appointment.");
        }
        Appointment existing = appointments.values().stream().filter(a -> a.getPatientID() == patientId && a.getSlotID() == slotId
                && List.of("Booked", "Check-in", "In Consultation").contains(a.getStatus())).findFirst().orElse(null);
        if (existing != null) return existing;
        AppointmentSlot slot = appointmentSlots.get(slotId);
        if (slot == null) throw new IllegalArgumentException("The selected appointment time is no longer available.");
        if (slot.getSlotDate().isBefore(LocalDate.now())) throw new IllegalArgumentException("Appointment date must be today or later.");
        if (!activeServices.contains(slot.getConsultationService())) throw new IllegalArgumentException("This consultation service is no longer available. Choose another service.");
        if (weeklyScheduleStore != null) {
            ClinicWeeklyScheduleStore.DaySchedule day = weeklyScheduleStore.getSchedules().stream()
                    .filter(item -> item.day() == slot.getSlotDate().getDayOfWeek()).findFirst().orElse(null);
            if (day == null || !day.open() || slot.getStartTime().isBefore(day.openingTime())
                    || slot.getEndTime().isAfter(day.closingTime())
                    || (slot.getStartTime().isBefore(day.lunchEnd()) && slot.getEndTime().isAfter(day.lunchStart()))) {
                throw new IllegalArgumentException("This appointment time is outside clinic hours or overlaps the lunch break.");
            }
        }
        if (slot.getSlotDate().equals(LocalDate.now()) && !slot.getStartTime().isAfter(LocalTime.now())) {
            throw new IllegalArgumentException("This appointment time has already passed. Please choose another available time.");
        }
        if (!slot.reserveSlot()) throw new IllegalArgumentException("This time slot is full. Please choose another time.");
        int id = appointmentIds.getAndIncrement();
        Appointment appointment = new Appointment(id, patient.getPatientID(), slot.getSlotDate(), "Booked",
                slot.getConsultationService(), slot.getSlotID(), slot.getStartTime(), slot.getEndTime());
        appointments.put(id, appointment);
        saveData();
        return appointment;
    }

    public synchronized AppointmentSlot createAppointmentSlot(LocalDate date, LocalTime start, LocalTime end, int capacity, String service) {
        if (date == null || date.isBefore(LocalDate.now())) throw new IllegalArgumentException("Choose today or a future date.");
        if (service == null || service.isBlank() || !activeServices.contains(service)) throw new IllegalArgumentException("Select an active consultation service.");
        if (start == null || end == null || !end.isAfter(start)) throw new IllegalArgumentException("End time must be later than start time.");
        if (capacity < 1 || capacity > 500) throw new IllegalArgumentException("Slot capacity must be between 1 and 500.");
        boolean overlap = appointmentSlots.values().stream().anyMatch(slot -> slot.getSlotDate().equals(date)
                && slot.getConsultationService().equals(service)
                && start.isBefore(slot.getEndTime()) && end.isAfter(slot.getStartTime()));
        if (overlap) throw new IllegalArgumentException("This consultation already has an overlapping time slot on that date.");
        AppointmentSlot slot = new AppointmentSlot(slotIds.getAndIncrement(), date, start, end, capacity, 0, service);
        appointmentSlots.put(slot.getSlotID(), slot);
        saveData();
        return slot;
    }

    public synchronized List<AppointmentSlot> createAppointmentSchedule(LocalDate date, LocalTime start,
            LocalTime end, int durationMinutes, int capacity, String service) {
        if (durationMinutes < 5 || durationMinutes > 240) {
            throw new IllegalArgumentException("Appointment length must be between 5 and 240 minutes.");
        }
        if (date == null || start == null || end == null || !end.isAfter(start)) {
            throw new IllegalArgumentException("Enter a valid date and clinic time range.");
        }
        if (weeklyScheduleStore != null) {
            ClinicWeeklyScheduleStore.DaySchedule day = weeklyScheduleStore.getSchedules().stream()
                    .filter(item -> item.day() == date.getDayOfWeek()).findFirst().orElse(null);
            if (day == null || !day.open() || start.isBefore(day.openingTime()) || end.isAfter(day.closingTime())
                    || (start.isBefore(day.lunchEnd()) && end.isAfter(day.lunchStart()))) {
                throw new IllegalArgumentException("The selected schedule must be within clinic hours and cannot include the lunch break.");
            }
        }
        long totalMinutes = java.time.Duration.between(start, end).toMinutes();
        if (totalMinutes % durationMinutes != 0) {
            throw new IllegalArgumentException("The clinic time range must divide evenly by the appointment length. Adjust the end time or duration.");
        }
        boolean overlapsExisting = appointmentSlots.values().stream().anyMatch(slot ->
                slot.getSlotDate().equals(date) && slot.getConsultationService().equals(service)
                        && start.isBefore(slot.getEndTime()) && end.isAfter(slot.getStartTime()));
        if (overlapsExisting) {
            throw new IllegalArgumentException("This schedule overlaps an existing schedule for the selected consultation service.");
        }
        if (date.equals(LocalDate.now()) && !start.isAfter(LocalTime.now())) {
            throw new IllegalArgumentException("For today's schedule, the start time must still be in the future.");
        }
        List<AppointmentSlot> created = new ArrayList<>();
        LocalTime current = start;
        while (current.isBefore(end)) {
            LocalTime next = current.plusMinutes(durationMinutes);
            created.add(createAppointmentSlot(date, current, next, capacity, service));
            current = next;
        }
        return List.copyOf(created);
    }

    public synchronized int generateSlotsForNextDays(int days) {
        if (days < 1 || days > 30) {
            throw new IllegalArgumentException("Choose a generation period from 1 to 30 days.");
        }
        int before = appointmentSlots.size();
        LocalDate start = LocalDate.now();
        for (int offset = 0; offset < days; offset++) {
            LocalDate date = start.plusDays(offset);
            for (String service : getAvailableServices()) {
                ensureWeeklySlots(date, service);
            }
        }
        saveData();
        return appointmentSlots.size() - before;
    }

    public synchronized List<AppointmentSlot> getAvailableSlots(LocalDate date, String service) {
        if (date == null || date.isBefore(LocalDate.now()) || service == null || !activeServices.contains(service)) return List.of();
        // Patient availability is read-only. Staff must publish slots explicitly.
        return appointmentSlots.values().stream()
                .filter(slot -> slot.getSlotDate().equals(date) && slot.getConsultationService().equals(service)
                        && slot.checkAvailability() && (!date.equals(LocalDate.now()) || slot.getStartTime().isAfter(LocalTime.now())))
                .sorted(Comparator.comparing(AppointmentSlot::getStartTime)).toList();
    }

    public List<AppointmentSlot> getAppointmentSlots() {
        return appointmentSlots.values().stream().sorted(Comparator.comparing(AppointmentSlot::getSlotDate).thenComparing(AppointmentSlot::getStartTime)).toList();
    }

    public synchronized void updateAppointmentSlot(int slotId, int capacity) {
        AppointmentSlot slot = appointmentSlots.get(slotId);
        if (slot == null) throw new IllegalArgumentException("Time slot not found.");
        if (capacity < slot.getBookedCount() || capacity > 500) throw new IllegalArgumentException("Capacity cannot be lower than existing bookings and cannot exceed 500.");
        AppointmentSlot updated = new AppointmentSlot(slotId, slot.getSlotDate(), slot.getStartTime(), slot.getEndTime(), capacity, slot.getBookedCount(), slot.getConsultationService());
        appointmentSlots.put(slotId, updated);
        saveData();
    }

    public synchronized void deleteAppointmentSlot(int slotId) {
        AppointmentSlot slot = appointmentSlots.get(slotId);
        if (slot == null) throw new IllegalArgumentException("Time slot not found.");
        if (slot.getBookedCount() > 0) throw new IllegalArgumentException("A slot with existing bookings cannot be deleted.");
        appointmentSlots.remove(slotId);
        saveData();
    }

    public List<Appointment> getAppointments() {
        return appointments.values().stream()
                .sorted(Comparator.comparing(Appointment::getAppointmentDate)
                        .thenComparing(Appointment::getAppointmentStartTime,
                                Comparator.nullsLast(Comparator.naturalOrder()))
                        .thenComparingInt(Appointment::getAppointmentID))
                .toList();
    }

    public List<Appointment> getAppointmentsForPatient(int patientId) {
        getPatient(patientId);
        return appointments.values().stream()
                .filter(appointment -> appointment.getPatientID() == patientId)
                .sorted(Comparator.comparing(Appointment::getAppointmentDate)
                        .thenComparing(Appointment::getAppointmentStartTime,
                                Comparator.nullsLast(Comparator.naturalOrder()))
                        .thenComparingInt(Appointment::getAppointmentID))
                .toList();
    }

    public synchronized Patient updatePatientProfile(int patientId, String fullName, String address, String barangay, String contactNumber) {
        Patient patient = getPatient(patientId);
        if (fullName == null || fullName.isBlank()) throw new IllegalArgumentException("Full name is required.");
        if (address == null || address.isBlank()) throw new IllegalArgumentException("Address is required.");
        if (barangay == null || barangay.isBlank()) throw new IllegalArgumentException("Barangay is required.");
        validateBarangayEligibility(barangay);
        if (contactNumber == null || !contactNumber.matches("[0-9]{11}")) throw new IllegalArgumentException("Contact number must contain exactly 11 digits.");
        Patient duplicate = findMatchingPatient(fullName, address, contactNumber);
        if (duplicate != null && duplicate.getPatientID() != patientId) throw new IllegalArgumentException("These details already belong to another patient record.");
        patient.updateProfile(fullName.trim(), address.trim(), barangay.trim(), contactNumber);
        saveData();
        return patient;
    }

    public synchronized Patient verifyPatient(int patientId) {
        Patient patient = getPatient(patientId);
        patient.updateEligibility(true);
        saveData();
        return patient;
    }

    public synchronized Appointment cancelPatientAppointment(int patientId, int appointmentId) {
        Appointment appointment = appointments.get(appointmentId);
        if (appointment == null || appointment.getPatientID() != patientId) {
            throw new IllegalArgumentException("Appointment not found.");
        }
        if (List.of("Cancelled", "Done", "No-Show").contains(appointment.getStatus())) {
            throw new IllegalArgumentException("This appointment can no longer be cancelled.");
        }
        return updateAppointmentStatus(appointmentId, "Cancelled");
    }

    public synchronized Appointment updateAppointmentStatus(int id, String status) {
        Appointment appointment = appointments.get(id);
        if (appointment == null) throw new IllegalArgumentException("Appointment not found.");
        if (!List.of("Booked", "Cancelled", "Check-in", "In Consultation", "Done", "No-Show").contains(status)) {
            throw new IllegalArgumentException("Invalid appointment status.");
        }
        String previousStatus = appointment.getStatus();
        if (previousStatus.equals(status)) return appointment;
        if (List.of("Cancelled", "Done", "No-Show").contains(previousStatus)) {
            throw new IllegalArgumentException("This appointment is already closed and cannot be changed.");
        }
        boolean validTransition = switch (previousStatus) {
            case "Booked" -> List.of("Cancelled", "Check-in", "No-Show").contains(status);
            case "Check-in" -> List.of("Cancelled", "In Consultation", "No-Show").contains(status);
            case "In Consultation" -> "Done".equals(status);
            default -> false;
        };
        if (!validTransition) throw new IllegalArgumentException("Invalid appointment status transition.");
        if ("Check-in".equals(status)) {
            checkInPatient(appointment.getPatientID());
            saveData();
            return appointment;
        }
        if ("Cancelled".equals(status)) {
            AppointmentSlot slot = appointmentSlots.get(appointment.getSlotID());
            if (slot != null) slot.releaseSlot();
        }
        appointment.updateStatus(status);
        String queueStatus = switch (status) {
            case "In Consultation" -> "Serving";
            case "Done" -> "Completed";
            case "Cancelled", "No-Show" -> "Cancelled";
            default -> null;
        };
        if (queueStatus != null) {
            queueEntries.values().stream()
                    .filter(q -> q.getPatientID() == appointment.getPatientID()
                            && q.getCheckInTime().toLocalDate().equals(LocalDate.now())
                            && List.of("Waiting", "Serving").contains(q.getQueueStatus()))
                    .forEach(q -> q.updateQueueStatus(queueStatus));
        }
        saveData();
        return appointment;
    }

    public AppointmentSlot createDefaultSlot() {
        return new AppointmentSlot(1, LocalDate.now(), LocalTime.of(7, 0),
                LocalTime.of(8, 0), 1, 0);
    }
}
