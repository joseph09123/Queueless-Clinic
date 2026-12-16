package clinic;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/** Stores the single-clinic configuration in the local CSV data folder. */
@Component
public class ClinicSettingsStore {
    private final Properties properties = new Properties();

    public ClinicSettingsStore(@Value("${clinic.barangay.name:}") String configuredBarangay) {
        properties.setProperty("clinicName", "Barangay Health Center");
        properties.setProperty("designatedBarangay", configuredBarangay == null ? "" : configuredBarangay.trim());
        load();
    }

    private synchronized void load() {
        java.util.List<java.util.List<String>> rows = ClinicCsvStore.read("clinic_settings.csv");
        if (!rows.isEmpty() && rows.get(0).size() >= 2) {
            properties.setProperty("clinicName", rows.get(0).get(0));
            properties.setProperty("designatedBarangay", rows.get(0).get(1));
            return;
        }
        Path legacyFile = Path.of("clinicq-settings.properties").toAbsolutePath();
        if (Files.exists(legacyFile)) {
            try (InputStream input = Files.newInputStream(legacyFile)) {
                Properties legacy = new Properties();
                legacy.load(input);
                String clinicName = legacy.getProperty("clinicName", properties.getProperty("clinicName"));
                String barangay = legacy.getProperty("designatedBarangay", properties.getProperty("designatedBarangay"));
                properties.setProperty("clinicName", clinicName);
                properties.setProperty("designatedBarangay", barangay);
                if (clinicName != null && barangay != null && !barangay.isBlank()) {
                    ClinicCsvStore.write("clinic_settings.csv", "clinic_name,designated_barangay", java.util.List.of(java.util.List.of(clinicName, barangay)));
                }
            } catch (IOException ex) {
                throw new IllegalStateException("Unable to migrate the previous clinic settings file.", ex);
            }
        }
    }

    public synchronized ClinicSettings getSettings() {
        return new ClinicSettings(properties.getProperty("clinicName", "Barangay Health Center"),
                properties.getProperty("designatedBarangay", ""));
    }

    public synchronized ClinicSettings updateSettings(String clinicName, String barangay) {
        if (clinicName == null || clinicName.isBlank()) throw new IllegalArgumentException("Clinic name is required.");
        if (barangay == null || barangay.isBlank()) throw new IllegalArgumentException("Designated barangay is required.");
        properties.setProperty("clinicName", clinicName.trim());
        properties.setProperty("designatedBarangay", barangay.trim());
        ClinicCsvStore.write("clinic_settings.csv", "clinic_name,designated_barangay",
                java.util.List.of(java.util.List.of(clinicName.trim(), barangay.trim())));
        return getSettings();
    }

    public record ClinicSettings(String clinicName, String designatedBarangay) {}
}
