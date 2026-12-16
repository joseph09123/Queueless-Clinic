package clinic;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class ClinicAuthService {
    private final Map<String, Account> patientAccounts = new ConcurrentHashMap<>();
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
    private final String adminUsername;
    private final String adminPasswordHash;
    private final Map<String, String> staffAccounts = new ConcurrentHashMap<>();
    private final Map<String, String> doctorAccounts = new ConcurrentHashMap<>();

    public ClinicAuthService(
            @Value("${clinic.admin.username:}") String adminUsername,
            @Value("${clinic.admin.password:}") String adminPassword) {
        this.adminUsername = adminUsername == null ? "" : adminUsername.trim();
        this.adminPasswordHash = adminPassword == null || adminPassword.isBlank() ? "" : encoder.encode(adminPassword);
        loadAccounts();
    }

    private void loadAccounts() {
        for (java.util.List<String> row : ClinicCsvStore.read("patient_accounts.csv"))
            patientAccounts.put(row.get(0), new Account(row.get(1), Integer.parseInt(row.get(2))));
        for (java.util.List<String> row : ClinicCsvStore.read("staff_accounts.csv"))
            staffAccounts.put(row.get(0), row.get(1));
        for (java.util.List<String> row : ClinicCsvStore.read("doctor_accounts.csv"))
            doctorAccounts.put(row.get(0), row.get(1));
    }

    private synchronized void saveAccounts() {
        ClinicCsvStore.write("patient_accounts.csv", "username,password_hash,patient_id", patientAccounts.entrySet().stream().sorted(Map.Entry.comparingByKey()).map(e -> java.util.List.of(e.getKey(),e.getValue().passwordHash(),""+e.getValue().patientId())).toList());
        ClinicCsvStore.write("staff_accounts.csv", "username,password_hash", staffAccounts.entrySet().stream().sorted(Map.Entry.comparingByKey()).map(e -> java.util.List.of(e.getKey(),e.getValue())).toList());
        ClinicCsvStore.write("doctor_accounts.csv", "username,password_hash", doctorAccounts.entrySet().stream().sorted(Map.Entry.comparingByKey()).map(e -> java.util.List.of(e.getKey(),e.getValue())).toList());
    }

    public void validateNewPatientAccount(String username, String password) {
        validateCredentials(username, password);
        String normalized = username.trim().toLowerCase();
        if (isConfiguredAdminUsername(normalized) || patientAccounts.containsKey(normalized) || staffAccounts.containsKey(normalized) || doctorAccounts.containsKey(normalized))
            throw new IllegalArgumentException("Username is already taken. Choose a different username.");
    }

    public synchronized void createPatientAccount(String username, String password, int patientId) {
        validateNewPatientAccount(username, password);
        patientAccounts.put(username.trim().toLowerCase(), new Account(encoder.encode(password), patientId));
        saveAccounts();
    }

    public int authenticatePatient(String username, String password) {
        if (username == null || password == null) throw new IllegalArgumentException("Invalid username or password.");
        Account account = patientAccounts.get(username.trim().toLowerCase());
        if (account == null || !encoder.matches(password, account.passwordHash())) {
            throw new IllegalArgumentException("Invalid username or password.");
        }
        return account.patientId();
    }

    public boolean isAdminAccount(String username) {
        return username != null && !adminUsername.isBlank() && adminUsername.equalsIgnoreCase(username.trim());
    }

    public boolean isStaffAccountActive(String username) {
        return username != null && staffAccounts.containsKey(username.trim().toLowerCase());
    }

    public boolean isDoctorAccountActive(String username) {
        return username != null && doctorAccounts.containsKey(username.trim().toLowerCase());
    }

    public String authenticateStaffRole(String username, String password) {
        if (username == null || password == null) return null;
        String normalized = username.trim().toLowerCase();
        if (!adminUsername.isBlank() && !adminPasswordHash.isBlank() && adminUsername.equalsIgnoreCase(username.trim()) && encoder.matches(password, adminPasswordHash)) return "ADMIN";
        String hash = staffAccounts.get(normalized);
        if (hash != null && encoder.matches(password, hash)) return "STAFF";
        return null;
    }

    public synchronized void createStaffAccount(String username, String password) {
        validateCredentials(username, password);
        String normalized = username.trim().toLowerCase();
        if (isConfiguredAdminUsername(normalized) || patientAccounts.containsKey(normalized) || staffAccounts.containsKey(normalized) || doctorAccounts.containsKey(normalized))
            throw new IllegalArgumentException("Username is already taken.");
        staffAccounts.put(normalized, encoder.encode(password));
        saveAccounts();
    }


    public synchronized void createDoctorAccount(String username, String password) {
        validateCredentials(username, password);
        String normalized = username.trim().toLowerCase();
        if (isConfiguredAdminUsername(normalized) || patientAccounts.containsKey(normalized) || staffAccounts.containsKey(normalized) || doctorAccounts.containsKey(normalized))
            throw new IllegalArgumentException("Username is already taken.");
        doctorAccounts.put(normalized, encoder.encode(password));
        saveAccounts();
    }

    public synchronized void deleteStaffAccount(String username) {
        if (username == null || username.isBlank()) throw new IllegalArgumentException("Choose a staff account.");
        if (staffAccounts.remove(username.trim().toLowerCase()) == null)
            throw new IllegalArgumentException("Staff account was not found.");
        saveAccounts();
    }

    public synchronized void deleteDoctorAccount(String username) {
        if (username == null || username.isBlank()) throw new IllegalArgumentException("Choose a doctor account.");
        if (doctorAccounts.remove(username.trim().toLowerCase()) == null)
            throw new IllegalArgumentException("Doctor account was not found.");
        saveAccounts();
    }

    public String authenticateDoctor(String username, String password) {
        if (username == null || password == null) return null;
        String hash = doctorAccounts.get(username.trim().toLowerCase());
        return hash != null && encoder.matches(password, hash) ? "DOCTOR" : null;
    }

    public java.util.List<String> getDoctorUsernames() {
        return doctorAccounts.keySet().stream().sorted().toList();
    }

    public java.util.List<String> getStaffUsernames() {
        return staffAccounts.keySet().stream().sorted().toList();
    }

    private boolean isConfiguredAdminUsername(String normalizedUsername) {
        return adminUsername != null && !adminUsername.isBlank() && adminUsername.equalsIgnoreCase(normalizedUsername);
    }

    private void validateCredentials(String username, String password) {
        if (username == null || !username.matches("[A-Za-z0-9._-]{4,30}"))
            throw new IllegalArgumentException("Username must be 4–30 characters and use letters, numbers, dot, dash, or underscore.");
        if (password == null || password.length() < 8)
            throw new IllegalArgumentException("Password must contain at least 8 characters.");
    }

    private record Account(String passwordHash, int patientId) {}
}
