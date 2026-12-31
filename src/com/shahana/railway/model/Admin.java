package com.shahana.railway.model;

import com.shahana.railway.enums.UserRole;

import java.util.Objects;

public class Admin {

    private String adminId;
    private String name;
    private String email;
    private String password;
    private UserRole role;

    public Admin() {
        this.role = UserRole.ADMIN;
    }

    public Admin(String adminId, String name, String email, String password) {
        this.adminId = adminId;
        this.name = name;
        this.email = email;
        this.password = password;
        this.role = UserRole.ADMIN;
    }

    public String getAdminId() {
        return adminId;
    }

    public void setAdminId(String adminId) {
        this.adminId = adminId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public UserRole getRole() {
        return role;
    }

    public void setRole(UserRole role) {
        this.role = role != null ? role : UserRole.ADMIN;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof Admin)) {
            return false;
        }
        Admin other = (Admin) obj;
        return Objects.equals(adminId, other.adminId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(adminId);
    }

    @Override
    public String toString() {
        return "Admin{"
                + "adminId='" + adminId + '\''
                + ", name='" + name + '\''
                + ", email='" + email + '\''
                + ", role=" + role
                + '}';
    }
}
