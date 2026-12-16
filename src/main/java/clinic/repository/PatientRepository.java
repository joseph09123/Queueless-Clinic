package clinic.repository;

import clinic.entity.PatientEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;

public interface PatientRepository extends JpaRepository<PatientEntity, Long> {
    Optional<PatientEntity> findByUsername(String username);
    List<PatientEntity> findByBarangayContainingIgnoreCaseOrFullNameContainingIgnoreCase(String barangay, String fullName);
}
