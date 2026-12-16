package clinic.repository;

import clinic.entity.ActivityLogEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;

public interface ActivityLogRepository extends JpaRepository<ActivityLogEntity, Long> {
}
