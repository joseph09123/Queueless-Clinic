package clinic;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import java.nio.file.Path;

class ClinicAuthServiceTest {
    @TempDir Path temporaryDirectory;
    private String previousDataDirectory;
    private ClinicAuthService auth;

    @BeforeEach void setUp() {
        previousDataDirectory = System.getProperty("clinic.data.dir");
        System.setProperty("clinic.data.dir", temporaryDirectory.toString());
        auth = new ClinicAuthService("clinicadmin", "AdminPassword123!");
    }

    @AfterEach void tearDown() {
        if (previousDataDirectory == null) System.clearProperty("clinic.data.dir");
        else System.setProperty("clinic.data.dir", previousDataDirectory);
    }

    @Test void adminCreatedStaffAccountReceivesStaffRoleAutomatically() {
        auth.createStaffAccount("frontdesk", "StaffPassword123!");
        assertEquals("STAFF", auth.authenticateStaffRole("frontdesk", "StaffPassword123!"));
        assertNull(auth.authenticateStaffRole("frontdesk", "wrong-password"));
    }

    @Test void bootstrapAdministratorIsNotTreatedAsOrdinaryStaff() {
        assertEquals("ADMIN", auth.authenticateStaffRole("clinicadmin", "AdminPassword123!"));
    }

    @Test void doctorAccountDoesNotReceiveStaffRole() {
        auth.createDoctorAccount("clinicdoctor", "DoctorPassword123!");
        assertEquals("DOCTOR", auth.authenticateDoctor("clinicdoctor", "DoctorPassword123!"));
        assertNull(auth.authenticateStaffRole("clinicdoctor", "DoctorPassword123!"));
    }
}
