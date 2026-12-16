package clinic;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ClinicConfiguration {
    @Bean
    public ClinicService clinicService(ClinicSettingsStore settingsStore, ClinicWeeklyScheduleStore weeklyScheduleStore) {
        ClinicService service = new ClinicService();
        service.setDesignatedBarangay(settingsStore.getSettings().designatedBarangay());
        service.setWeeklyScheduleStore(weeklyScheduleStore);
        return service;
    }
}
