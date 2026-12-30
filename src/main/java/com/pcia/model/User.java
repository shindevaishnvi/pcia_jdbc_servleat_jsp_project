
package com.pcia.model;

public class User {

    private int userId;
    private int companyId;
    private String fullName;
    private String email;
    private String password;
    private String role;
    private String status;

    public User() {
    }

    public User(int companyId, String fullName, String email,
                String password, String role) {
        this.companyId = companyId;
        this.fullName = fullName;
        this.email = email;
        this.password = password;
        this.role = role;
        this.status = "ACTIVE";
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public int getCompanyId() {
        return companyId;
    }

    public void setCompanyId(int companyId) {
        this.companyId = companyId;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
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

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
