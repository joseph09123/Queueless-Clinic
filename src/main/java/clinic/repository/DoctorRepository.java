package clinic.repository;

import clinic.entity.DoctorEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;

public interface DoctorRepository extends JpaRepository<DoctorEntity, Long> {
}
