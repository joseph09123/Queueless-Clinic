package clinic.repository;
import clinic.entity.AppointmentStatusHistoryEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface AppointmentStatusHistoryRepository extends JpaRepository<AppointmentStatusHistoryEntity,Long> {
    List<AppointmentStatusHistoryEntity> findByAppointmentIdOrderByChangedAtAsc(Long appointmentId);
}
