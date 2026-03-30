package com.example.massageapp.user;

import jakarta.persistence.*;

import java.time.Instant;

@Entity
@Table(name = "clients")
public class ClientProfile {
    @Id
    private Long id;

    @MapsId
    @OneToOne(optional = false)
    @JoinColumn(name = "id")
    private User user;

    @Column(name = "client_uuid", nullable = false, unique = true, length = 36)
    private String clientUuid;

    @Column(length = 10)
    private String preferredTherapistGender;

    @Column(length = 30)
    private String cellphone;

    @Column(length = 160)
    private String address;

    @Column(length = 40)
    private String aptNumber;

    @Column(length = 80)
    private String city;

    @Column(length = 80)
    private String state;

    @Column(length = 80)
    private String country;

    @Column(length = 500)
    private String photoUrl;

    @Column(length = 50)
    private String photoContentType;

    @Lob
    @Basic(fetch = FetchType.LAZY)
    @Column(columnDefinition = "LONGBLOB")
    private byte[] photoData;

    private Instant photoUpdatedAt;

    public Long getId() { return id; }
    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }
    public String getClientUuid() { return clientUuid; }
    public void setClientUuid(String clientUuid) { this.clientUuid = clientUuid; }
    public String getPreferredTherapistGender() { return preferredTherapistGender; }
    public void setPreferredTherapistGender(String preferredTherapistGender) { this.preferredTherapistGender = preferredTherapistGender; }
    public String getCellphone() { return cellphone; }
    public void setCellphone(String cellphone) { this.cellphone = cellphone; }
    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }
    public String getAptNumber() { return aptNumber; }
    public void setAptNumber(String aptNumber) { this.aptNumber = aptNumber; }
    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }
    public String getState() { return state; }
    public void setState(String state) { this.state = state; }
    public String getCountry() { return country; }
    public void setCountry(String country) { this.country = country; }
    public String getPhotoUrl() { return photoUrl; }
    public void setPhotoUrl(String photoUrl) { this.photoUrl = photoUrl; }
    public String getPhotoContentType() { return photoContentType; }
    public void setPhotoContentType(String photoContentType) { this.photoContentType = photoContentType; }
    public byte[] getPhotoData() { return photoData; }
    public void setPhotoData(byte[] photoData) { this.photoData = photoData; }
    public Instant getPhotoUpdatedAt() { return photoUpdatedAt; }
    public void setPhotoUpdatedAt(Instant photoUpdatedAt) { this.photoUpdatedAt = photoUpdatedAt; }
}
