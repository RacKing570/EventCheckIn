package com.danielbake.eventcheckin.entity;

import com.danielbake.eventcheckin.enums.EmployeeAccountStatus;
import com.danielbake.eventcheckin.enums.EmployeeRole;
import com.danielbake.eventcheckin.validation.InputValidator;
import jakarta.persistence.*;

import java.time.Instant;
import java.util.Objects;

@Entity
@Table(name = "employee")
public class Employee {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "employee_id")
    private Long employeeId;

    @Column(name = "first_name", nullable = false)
    private String firstName;

    @Column(name = "last_name", nullable = false)
    private String lastName;

    @Column(name = "username", nullable = false, unique = true)
    private String username;

    @Column(name = "password_hash", nullable = false)
    private String passwordHash;

    @Column(name = "phone", length = 31)
    private String phone;

    @Column(name = "email", nullable = false)
    private String email;

    @Enumerated(EnumType.STRING)
    @Column(name = "role", nullable = false, length = 15)
    private EmployeeRole role = EmployeeRole.STAFF;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "deactivated_at")
    private Instant deactivatedAt;

    @Enumerated(EnumType.STRING)
    @Column(name = "account_status", nullable = false, length = 31)
    private EmployeeAccountStatus accountStatus = EmployeeAccountStatus.ACTIVE;

    @Column(name = "must_change_password", nullable = false)
    private boolean mustChangePassword = true;

    protected Employee() {
    }

    public Employee(
            String firstName,
            String lastName,
            String username,
            String passwordHash,
            EmployeeRole role,
            String email) {
        this(firstName, lastName, username, passwordHash, role, email, null);
    }

    public Employee(
            String firstName,
            String lastName,
            String username,
            String passwordHash,
            EmployeeRole role,
            String email,
            String phone) {
        InputValidator.validateNotBlank(firstName, "First Name");
        InputValidator.validateNotBlank(lastName, "Last Name");
        InputValidator.validateNotBlank(username, "Username");
        InputValidator.validateNotBlank(passwordHash, "Password Hash");
        InputValidator.validateEmail(email);
        InputValidator.validateNotNull(role, "Role");
        InputValidator.validateOptionalString(phone, "Phone");

        this.firstName = firstName;
        this.lastName = lastName;
        this.username = username;
        this.passwordHash = passwordHash;
        this.email = email;
        this.phone = phone;
        this.role = role;
    }

    @PrePersist
    protected void onCreate() {
        this.createdAt = Instant.now();
    }

    public Long getEmployeeId() {
        return employeeId;
    }

    public String getFirstName() {
        return firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public String getUsername() {
        return username;
    }

    public String getPhone() {
        return phone;
    }

    public String getEmail() {
        return email;
    }

    public EmployeeRole getRole() {
        return role;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getDeactivatedAt() {
        return deactivatedAt;
    }

    public EmployeeAccountStatus getAccountStatus() {
        return accountStatus;
    }

    public boolean isMustChangePassword() {
        return mustChangePassword;
    }

    public void setPhone(String phone) {
        InputValidator.validateOptionalString(phone, "Phone");
        this.phone = phone;
    }

    public boolean reactivate() {
        if (accountStatus == EmployeeAccountStatus.DEACTIVATED) {
            accountStatus = EmployeeAccountStatus.ACTIVE;
            deactivatedAt = null;
            return true;
        }
        return false;
    }

    public boolean deactivate() {
        if (accountStatus == EmployeeAccountStatus.ACTIVE) {
            accountStatus = EmployeeAccountStatus.DEACTIVATED;
            deactivatedAt = Instant.now();
            return true;
        }
        return false;
    }

    public boolean changePassword(String passwordHash) {
        InputValidator.validateNotBlank(passwordHash, "Password Hash");

        if (Objects.equals(this.passwordHash, passwordHash)) {
            return false;
        }

        this.passwordHash = passwordHash;
        mustChangePassword = false;
        return true;
    }

    public boolean resetPassword(String passwordHash) {
        InputValidator.validateNotBlank(passwordHash, "Password Hash");

        if (Objects.equals(this.passwordHash, passwordHash)) {
            return false;
        }

        this.passwordHash = passwordHash;
        mustChangePassword = true;
        return true;
    }

    public boolean changeRole(EmployeeRole role) {
        InputValidator.validateNotNull(role, "Role");

        if (this.role == role) {
            return false;
        }

        this.role = role;
        return true;
    }

    public boolean updateEmail(String email) {
        InputValidator.validateEmail(email);

        if (Objects.equals(this.email, email)) {
            return false;
        }

        this.email = email;
        return true;
    }
}
