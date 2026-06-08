package com.crowdfunding.model;

/**
 * POJO-модель таблицы crowdfunding.sponsors
 */
public class Sponsor {
    private int sponsorId;
    private String name;
    private String email;
    private String phone;

    public Sponsor(String name, String email, String phone) {
        this.name = name;
        this.email = email;
        this.phone = phone;
    }

    public Sponsor(int sponsorId, String name, String email, String phone) {
        this.sponsorId = sponsorId;
        this.name = name;
        this.email = email;
        this.phone = phone;
    }

    public int getSponsorId()               { return sponsorId; }
    public void setSponsorId(int sponsorId) { this.sponsorId = sponsorId; }
    public String getName()                 { return name; }
    public void setName(String name)        { this.name = name; }
    public String getEmail()                { return email; }
    public void setEmail(String email)      { this.email = email; }
    public String getPhone()                { return phone; }
    public void setPhone(String phone)      { this.phone = phone; }

    @Override
    public String toString() {
        return String.format("Sponsor{id=%d, name='%s', email='%s', phone='%s'}",
                sponsorId, name, email, phone);
    }
}
