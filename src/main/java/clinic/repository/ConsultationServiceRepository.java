package clinic.repository;

import clinic.entity.ConsultationServiceEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;

public interface ConsultationServiceRepository extends JpaRepository<ConsultationServiceEntity, Long> {
}
