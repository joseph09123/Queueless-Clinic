package clinic.repository;

import clinic.entity.ClinicClosureEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
import java.time.*;

public interface ClinicClosureRepository extends JpaRepository<ClinicClosureEntity, Long> {
    boolean existsByDate(LocalDate date);
}
