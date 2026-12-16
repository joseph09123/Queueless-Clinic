package clinic.repository;

import clinic.entity.AppointmentSlotEntity;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import java.time.LocalDate;
import java.util.*;

public interface AppointmentSlotRepository extends JpaRepository<AppointmentSlotEntity, Long> {
    List<AppointmentSlotEntity> findByDateAndServiceIdAndAvailableTrueOrderByStartTime(LocalDate date, Long serviceId);
    boolean existsByDateAndServiceId(LocalDate date, Long serviceId);
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select s from AppointmentSlotEntity s where s.id = :id")
    Optional<AppointmentSlotEntity> findByIdForUpdate(@Param("id") Long id);
}
