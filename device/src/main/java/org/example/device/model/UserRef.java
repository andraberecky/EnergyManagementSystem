package org.example.device.model;

import jakarta.persistence.*;

@Entity
@Table(name = "user_ids")
public class UserRef {

    @Id
    @Column(name = "username")
    private String username;

    public UserRef() {
    }

    public UserRef(String username) {
        this.username = username;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }
}
