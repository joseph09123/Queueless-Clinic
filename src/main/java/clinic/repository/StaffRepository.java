package clinic.repository;

import clinic.entity.StaffEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;

public interface StaffRepository extends JpaRepository<StaffEntity, Long> {
}
