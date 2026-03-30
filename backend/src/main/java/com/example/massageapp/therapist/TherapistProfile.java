package com.example.massageapp.therapist;

import com.example.massageapp.user.User;
import jakarta.persistence.*;

@Entity
@Table(name = "therapists")
public class TherapistProfile {
    @Id
    private Long id;

    @MapsId
    @OneToOne(optional = false)
    @JoinColumn(name = "id")
    private User user;

    @Column(nullable = false)
    private Integer priorityWeight;

    @Column(nullable = false, length = 10)
    private String gender;

    @Column(nullable = false)
    private boolean active = true;

    public Long getId() { return id; }
    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }
    public Integer getPriorityWeight() { return priorityWeight; }
    public void setPriorityWeight(Integer priorityWeight) { this.priorityWeight = priorityWeight; }
    public String getGender() { return gender; }
    public void setGender(String gender) { this.gender = gender; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
}
