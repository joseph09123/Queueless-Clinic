package clinic.service.persistence;

import clinic.entity.*;
import clinic.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Service
public class PersistentBookingService {
    private final AppointmentRepository appointments;
    private final AppointmentSlotRepository slots;
    private final PatientRepository patients;
    private final ActivityLogRepository logs;
    private final AppointmentStatusHistoryRepository statusHistory;

    public PersistentBookingService(AppointmentRepository appointments, AppointmentSlotRepository slots,
                                    PatientRepository patients, ActivityLogRepository logs,
                                    AppointmentStatusHistoryRepository statusHistory) {
        this.appointments = appointments;
        this.slots = slots;
        this.patients = patients;
        this.logs = logs;
        this.statusHistory = statusHistory;
    }

    @Transactional
    public AppointmentEntity book(Long patientId, Long slotId, String source, String actor) {
        PatientEntity patient = patients.findById(patientId)
                .orElseThrow(() -> new IllegalArgumentException("Patient account was not found."));
        if (!patient.isEligibilityVerified()) throw new IllegalStateException("Your patient eligibility must be verified before booking.");
        AppointmentSlotEntity slot = slots.findByIdForUpdate(slotId)
                .orElseThrow(() -> new IllegalArgumentException("Appointment slot was not found."));
        if (slot.getDate().isBefore(LocalDate.now())) throw new IllegalArgumentException("Past appointment dates are not available.");
        if (appointments.existsByPatientIdAndSlotIdAndStatus(patientId, slotId, AppointmentStatus.BOOKED))
            throw new IllegalStateException("You already have an active booking for this slot.");
        slot.reserve();
        AppointmentEntity appointment = appointments.save(new AppointmentEntity(patient, slot, source));
        statusHistory.save(new AppointmentStatusHistoryEntity(appointment, null, AppointmentStatus.BOOKED.name(), actor));
        logs.save(new ActivityLogEntity(actor, "APPOINTMENT_BOOKED", "Appointment", null,
                "Booking source=" + (source == null ? "ONLINE" : source)));
        return appointment;
    }

    @Transactional
    public AppointmentEntity cancel(Long appointmentId, Long patientId, String reason) {
        AppointmentEntity appointment = appointments.findById(appointmentId)
                .orElseThrow(() -> new IllegalArgumentException("Appointment was not found."));
        if (!appointment.getPatient().getId().equals(patientId))
            throw new SecurityException("You may only cancel your own appointment.");
        AppointmentSlotEntity slot = slots.findByIdForUpdate(appointment.getSlot().getId())
                .orElseThrow(() -> new IllegalStateException("Appointment slot was not found."));
        AppointmentStatus previous = appointment.getStatus();
        appointment.cancel(reason);
        slot.release();
        statusHistory.save(new AppointmentStatusHistoryEntity(appointment, previous.name(), AppointmentStatus.CANCELLED.name(), appointment.getPatient().getUsername()));
        logs.save(new ActivityLogEntity(appointment.getPatient().getUsername(), "APPOINTMENT_CANCELLED",
                "Appointment", appointmentId.toString(), reason));
        return appointment;
    }

    @Transactional
    public AppointmentEntity transition(Long appointmentId, AppointmentStatus next, String actor) {
        AppointmentEntity appointment = appointments.findById(appointmentId)
                .orElseThrow(() -> new IllegalArgumentException("Appointment was not found."));
        AppointmentStatus current = appointment.getStatus();
        boolean valid = switch (current) {
            case BOOKED -> next == AppointmentStatus.CHECK_IN || next == AppointmentStatus.CANCELLED || next == AppointmentStatus.NO_SHOW;
            case CHECK_IN -> next == AppointmentStatus.IN_CONSULTATION || next == AppointmentStatus.NO_SHOW;
            case IN_CONSULTATION -> next == AppointmentStatus.DONE;
            case CANCELLED, DONE, NO_SHOW -> false;
        };
        if (!valid) throw new IllegalStateException("Invalid appointment status transition: " + current + " to " + next + ".");
        appointment.setStatus(next);
        statusHistory.save(new AppointmentStatusHistoryEntity(appointment, current.name(), next.name(), actor));
        logs.save(new ActivityLogEntity(actor, "APPOINTMENT_STATUS_CHANGED", "Appointment",
                appointmentId.toString(), current + " -> " + next));
        return appointment;
    }
}
