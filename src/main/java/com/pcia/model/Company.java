
package com.pcia.model;

public class Company {

    private int companyId;
    private String companyName;
    private String companyEmail;
    private String companySize;

    public Company() {
    }

    public Company(String companyName, String companyEmail,
                   String companySize) {
        this.companyName = companyName;
        this.companyEmail = companyEmail;
        this.companySize = companySize;
    }

    public int getCompanyId() {
        return companyId;
    }

    public void setCompanyId(int companyId) {
        this.companyId = companyId;
    }

    public String getCompanyName() {
        return companyName;
    }

    public void setCompanyName(String companyName) {
        this.companyName = companyName;
    }

    public String getCompanyEmail() {
        return companyEmail;
    }

    public void setCompanyEmail(String companyEmail) {
        this.companyEmail = companyEmail;
    }

    public String getCompanySize() {
        return companySize;
    }

    public void setCompanySize(String companySize) {
        this.companySize = companySize;
    }
}

