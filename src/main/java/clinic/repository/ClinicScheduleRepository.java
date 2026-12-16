package clinic.repository;

import clinic.entity.ClinicScheduleEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
import java.time.*;

public interface ClinicScheduleRepository extends JpaRepository<ClinicScheduleEntity, Long> {
    Optional<ClinicScheduleEntity> findByDay(DayOfWeek day);
}
