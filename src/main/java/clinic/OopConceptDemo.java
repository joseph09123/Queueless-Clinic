package clinic;

public final class OopConceptDemo {
    private OopConceptDemo() {}

    public static String describePortal(Person person) {
        if (person == null) throw new IllegalArgumentException("A person is required.");
        return person.getPersonType() + " uses the " + person.getPortalName();
    }

    public static String safelyDescribeSpecificUser(Person person) {
        if (person instanceof Patient patient) {
            return "Patient " + patient.getFullName() + " is verified: " + patient.isEligibilityVerified();
        }
        if (person instanceof ClinicStaff staff) {
            return "Staff " + staff.getFullName() + " position: " + staff.getPosition();
        }
        if (person instanceof Doctor doctor) {
            return "Doctor " + doctor.getFullName() + " specialty: " + doctor.getSpecialty();
        }
        return "Unsupported person type.";
    }

    public static String demonstrateSafeDowncast(Person person) {
        if (person instanceof ClinicStaff) {
            ClinicStaff staff = (ClinicStaff) person;
            return staff.getPosition();
        }
        return "Downcast not performed: object is not ClinicStaff.";
    }

    public static String explainClassCastException(Person person) {
        try {
            ClinicStaff staff = (ClinicStaff) person;
            return "Staff-specific access: " + staff.getPosition();
        } catch (ClassCastException exception) {
            return "ClassCastException safely handled: the runtime object is not ClinicStaff.";
        }
    }
}
