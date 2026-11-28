package com.example.rental.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "landlords")
public class Landlord {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;
    @Column(nullable=false)
    private String businessName;
    @Column(nullable = false)
    private LocalDateTime createdAt;
    @OneToMany(mappedBy = "landlord")
    private List<Property> properties = new ArrayList<>();

    public Landlord() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
  
    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }

    public String getBusinessName(){
      return businessName;
    }
    public void setBusinessName(String businessName){
      this.businessName=businessName;
    }
    
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
  
    public List<Property> getProperties() { return properties; }
    public void setProperties(List<Property> properties) { this.properties = properties; }
}
