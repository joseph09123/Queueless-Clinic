
package clinic;

public abstract class Person {

    private int personID;
    private String fullName;

    // Default constructor
    protected Person() {
    }

    // Set and validate common person details
    protected boolean setPersonDetails(int personID, String fullName) {

        if (personID <= 0 || fullName == null || fullName.length() == 0) {
            System.out.println("Invalid person information.");
            return false;
        }

        this.personID = personID;
        this.fullName = fullName;

        return true;
    }

    // Getters
    public int getPersonID() {
        return personID;
    }

    public String getFullName() {
        return fullName;
    }

    // Update full name
    protected void updateFullName(String fullName) {

        if (fullName == null || fullName.length() == 0) {
            System.out.println("Person name cannot be empty.");
            return;
        }

        this.fullName = fullName;
    }

    // Abstract method for child classes
    public abstract String getPersonType();

    public abstract String getPortalName();

    // Display common person details
    public void displayDetails() {
        System.out.println("Person Type: " + getPersonType());
        System.out.println("Person ID: " + personID);
        System.out.println("Full Name: " + fullName);
    }
}
