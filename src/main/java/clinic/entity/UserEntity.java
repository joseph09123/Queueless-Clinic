package clinic.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "users", uniqueConstraints = {
    @UniqueConstraint(name = "uk_users_username", columnNames = "username"),
    @UniqueConstraint(name = "uk_users_email", columnNames = "email")
})
@Inheritance(strategy = InheritanceType.JOINED)
@DiscriminatorColumn(name = "user_type")
public abstract class UserEntity {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @NotBlank @Size(min = 4, max = 30) @Column(nullable = false, length = 30)
    private String username;
    @NotBlank @Email @Column(nullable = false, length = 120)
    private String email;
    @NotBlank @Column(name = "password_hash", nullable = false, length = 100)
    private String passwordHash;
    @NotBlank @Column(name = "full_name", nullable = false, length = 120)
    private String fullName;
    @Column(name = "contact_number", length = 20)
    private String contactNumber;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 20)
    private AccountStatus accountStatus = AccountStatus.ACTIVE;
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    protected UserEntity() {}
    protected UserEntity(String username, String email, String passwordHash, String fullName, String contactNumber) {
        setUsername(username); setEmail(email); setPasswordHash(passwordHash); setFullName(fullName); setContactNumber(contactNumber);
    }
    public abstract String getRoleName();
    public Long getId() { return id; }
    public String getUsername() { return username; }
    public void setUsername(String v) { if(v==null || !v.matches("[A-Za-z0-9._-]{4,30}")) throw new IllegalArgumentException("Username must be 4–30 valid characters."); username=v.trim().toLowerCase(); }
    public String getEmail() { return email; }
    public void setEmail(String v) { if(v==null || !v.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) throw new IllegalArgumentException("A valid email is required."); email=v.trim().toLowerCase(); }
    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String v) { if(v==null || v.isBlank()) throw new IllegalArgumentException("Password hash is required."); passwordHash=v; }
    public String getFullName() { return fullName; }
    public void setFullName(String v) { if(v==null || v.isBlank() || v.length()>120) throw new IllegalArgumentException("A valid full name is required."); fullName=v.trim(); }
    public String getContactNumber() { return contactNumber; }
    public void setContactNumber(String v) { if(v!=null && !v.isBlank() && !v.matches("[0-9+() -]{7,20}")) throw new IllegalArgumentException("Invalid contact number."); contactNumber=v; }
    public AccountStatus getAccountStatus() { return accountStatus; }
    public void setAccountStatus(AccountStatus v) { accountStatus=java.util.Objects.requireNonNull(v); }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
