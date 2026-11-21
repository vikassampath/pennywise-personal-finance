package com.fintrack.category.domain;

import com.fintrack.user.domain.AppUser;
import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "categories")
public class Category {
    public enum Type { INCOME, EXPENSE }
    @Id private UUID id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "user_id", nullable = false)
    private AppUser user;
    @Column(nullable=false,length=100) private String name;
    @Enumerated(EnumType.STRING) @Column(nullable=false,length=20) private Type type;
    @Column(nullable=false) private boolean active = true;
    @Column(nullable=false,length=7) private String color = "#64748B";
    @Column(nullable=false,length=50) private String icon = "circle";
    @Column(name="created_at",nullable=false,updatable=false) private Instant createdAt;
    @Column(name="updated_at",nullable=false) private Instant updatedAt;
    protected Category() {}
    public Category(AppUser user, String name, Type type, String color, String icon) {
        id=UUID.randomUUID(); this.user=user; this.name=name; this.type=type;
        this.color=color == null || color.isBlank() ? "#64748B" : color;
        this.icon=icon == null || icon.isBlank() ? "circle" : icon;
    }
    @PrePersist void timestamps(){createdAt=Instant.now();updatedAt=createdAt;}
    @PreUpdate void updateTimestamp(){updatedAt=Instant.now();}
    public UUID getId(){return id;} public AppUser getUser(){return user;} public String getName(){return name;}
    public Type getType(){return type;} public boolean isActive(){return active;} public String getColor(){return color;}
    public String getIcon(){return icon;} public Instant getCreatedAt(){return createdAt;} public Instant getUpdatedAt(){return updatedAt;}
    public void update(String name, String color, String icon){this.name=name;this.color=color;this.icon=icon;}
    public void deactivate(){active=false;}
}
