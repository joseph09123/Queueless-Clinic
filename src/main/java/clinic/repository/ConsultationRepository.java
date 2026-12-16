package clinic.repository;
import clinic.entity.ConsultationEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
public interface ConsultationRepository extends JpaRepository<ConsultationEntity,Long> {
    Optional<ConsultationEntity> findByAppointmentId(Long appointmentId);
}
