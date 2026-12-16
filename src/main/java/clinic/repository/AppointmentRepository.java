package clinic.repository;

import clinic.entity.AppointmentEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
import java.time.*;
import clinic.entity.AppointmentStatus;

public interface AppointmentRepository extends JpaRepository<AppointmentEntity, Long> {
    List<AppointmentEntity> findByPatientIdOrderByCreatedAtDesc(Long patientId);
    boolean existsByPatientIdAndSlotIdAndStatus(Long patientId, Long slotId, AppointmentStatus status);
}
