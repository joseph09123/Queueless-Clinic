package clinic.repository;

import clinic.entity.QueueEntryEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
import java.time.*;
import clinic.entity.QueueStatus;

public interface QueueEntryRepository extends JpaRepository<QueueEntryEntity, Long> {
    List<QueueEntryEntity> findByQueueDateAndStatusOrderByCategoryAscQueueNumberAsc(LocalDate date, QueueStatus status);
}
