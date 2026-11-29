package clinic;

public class UserAccount {
    private int accountID;
    private String username;
    private String password;
    private String role;

    public UserAccount(int accountID, String username, String password, String role) {
        this.accountID = accountID;
        this.username = username;
        this.password = password;
        this.role = role;
    }

    public int getAccountID() {
        return accountID;
    }

    public String getUsername() {
        return username;
    }

    public String getRole() {
        return role;
    }

    public boolean login(String username, String password) {
        return this.username.equals(username)
                && this.password.equals(password);
    }

    public void updateAccount(String username, String password, String role) {
        this.username = username;
        this.password = password;
        this.role = role;
    }
}