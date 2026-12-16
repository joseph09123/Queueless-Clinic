package clinic.repository;

import clinic.entity.ContactMessageEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;

public interface ContactMessageRepository extends JpaRepository<ContactMessageEntity, Long> {
}
