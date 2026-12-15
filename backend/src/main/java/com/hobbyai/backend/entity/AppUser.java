
package com.hobbyai.backend.entity;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "app_users")
public class AppUser {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private String name;

    @ElementCollection
    @CollectionTable(
        name = "user_hobbies",
        joinColumns = @JoinColumn(name = "user_id")
    )
    @Column(name = "hobby", nullable = false)
    @OrderColumn(name = "priority_order")
    private List<String> hobbies = new ArrayList<>();

    protected AppUser() {
    }

    public AppUser(String name, List<String> hobbies) {
        this.name = name;
        this.hobbies = new ArrayList<>(hobbies);
    }

    public UUID getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public List<String> getHobbies() {
        return hobbies;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setHobbies(List<String> hobbies) {
        this.hobbies = new ArrayList<>(hobbies);
    }
}
