package com.example.massageapp.user.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import org.springframework.web.multipart.MultipartFile;

public class ClientProfileUpdateRequest {
    private MultipartFile photoFile;
    private String photoUrl;

    @NotBlank(message = "Full name is required")
    private String name;

    @NotBlank(message = "Cellphone is required")
    private String cellphone;

    @NotBlank(message = "Email is required")
    @Email(message = "Email must be valid")
    private String email;

    private String address;
    private String aptNumber;
    private String city;
    private String state;
    private String country;
    private String preferredTherapistGender;

    public MultipartFile getPhotoFile() { return photoFile; }
    public void setPhotoFile(MultipartFile photoFile) { this.photoFile = photoFile; }
    public String getPhotoUrl() { return photoUrl; }
    public void setPhotoUrl(String photoUrl) { this.photoUrl = photoUrl; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getCellphone() { return cellphone; }
    public void setCellphone(String cellphone) { this.cellphone = cellphone; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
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
    public String getPreferredTherapistGender() { return preferredTherapistGender; }
    public void setPreferredTherapistGender(String preferredTherapistGender) { this.preferredTherapistGender = preferredTherapistGender; }
}
