package clinic;

public class UserAccount {

    private int accountID;
    private String username;
    private String password;
    private String role;

    // Constructor
    public UserAccount(int accountID, String username,
                       String password, String role) {

        // Validate account ID
        if (accountID <= 0) {
            System.out.println("Invalid account ID.");
            return;
        }

        // Validate username
        if (username == null || username.length() == 0) {
            System.out.println("Username cannot be empty.");
            return;
        }

        // Validate password
        if (password == null || password.length() == 0) {
            System.out.println("Password cannot be empty.");
            return;
        }

        // Validate account role
        if (role == null || role.length() == 0) {
            System.out.println("Account role cannot be empty.");
            return;
        }

        // Assign values if all information is valid
        this.accountID = accountID;
        this.username = username;
        this.password = password;
        this.role = role;
    }

    // Getters
    public int getAccountID() {
        return accountID;
    }

    public String getUsername() {
        return username;
    }

    public String getPassword() {
        return password;
    }

    public String getRole() {
        return role;
    }

    // Update username
    public void updateUsername(String username) {

        // Validate new username
        if (username == null || username.length() == 0) {
            System.out.println("Username cannot be empty.");
            return;
        }

        this.username = username;
    }

    // Update password
    public void updatePassword(String password) {

        // Validate new password
        if (password == null || password.length() == 0) {
            System.out.println("Password cannot be empty.");
            return;
        }

        this.password = password;
    }
}
