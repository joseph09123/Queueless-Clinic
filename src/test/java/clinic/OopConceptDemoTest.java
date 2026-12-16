package clinic;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class OopConceptDemoTest {
    @Test
    void polymorphismAndSafeTypeChecksUseActualRuntimeType() {
        Person patient = new Patient(1, "Sample Patient", "12 Main Road", "Designated Barangay",
                "09123456789", "Regular", true);
        assertEquals("Patient uses the Patient Portal", OopConceptDemo.describePortal(patient));
        assertTrue(OopConceptDemo.safelyDescribeSpecificUser(patient).contains("verified: true"));
        assertEquals("Downcast not performed: object is not ClinicStaff.", OopConceptDemo.demonstrateSafeDowncast(patient));
        assertTrue(OopConceptDemo.explainClassCastException(patient).contains("ClassCastException safely handled"));
    }

    @Test
    void staffDowncastSucceedsOnlyAfterInstanceofCheck() {
        Person staff = new ClinicStaff(2, "Sample Staff", "Nurse");
        assertEquals("Nurse", OopConceptDemo.demonstrateSafeDowncast(staff));
        assertEquals("Staff uses the Staff Portal", OopConceptDemo.describePortal(staff));
    }

    @Test
    void doctorIsPartOfThePersonHierarchy() {
        Person doctor = new Doctor(3, "Sample Doctor", "General Practice", "DEMO-LICENSE");
        assertEquals("Doctor uses the Doctor Portal", OopConceptDemo.describePortal(doctor));
        assertTrue(OopConceptDemo.safelyDescribeSpecificUser(doctor).contains("General Practice"));
    }
}
