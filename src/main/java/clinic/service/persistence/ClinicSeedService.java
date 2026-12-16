package clinic.service.persistence;

import clinic.entity.*;
import clinic.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import java.time.*;
import java.util.List;

@Component
@Profile("mysql")
public class ClinicSeedService implements CommandLineRunner {
    private final ConsultationServiceRepository services;
    private final ClinicScheduleRepository schedules;
    public ClinicSeedService(ConsultationServiceRepository services, ClinicScheduleRepository schedules) {
        this.services = services; this.schedules = schedules;
    }
    @Override public void run(String... args) {
        List<String> names = List.of("General Checkup", "Dental Consultation", "Maternal/Prenatal Consultation", "Pediatric Consultation", "Immunization");
        for (String name : names) if (services.findAll().stream().noneMatch(s -> s.getName().equals(name))) services.save(new ConsultationServiceEntity(name, "Clinic consultation service."));
        for (DayOfWeek day : DayOfWeek.values()) if (schedules.findByDay(day).isEmpty()) {
            boolean open = day != DayOfWeek.SUNDAY;
            schedules.save(new ClinicScheduleEntity(day, open, open ? LocalTime.of(7,0) : null,
                    open ? LocalTime.of(17,0) : null, open ? LocalTime.NOON : null,
                    open ? LocalTime.of(13,0) : null, 60, 1));
        }
    }
}
