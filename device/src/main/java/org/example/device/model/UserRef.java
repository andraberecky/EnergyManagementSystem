package org.example.device.model;

import jakarta.persistence.*;

@Entity
@Table(name = "user_ids")
public class UserRef {

    @Id
    private Long id;

    public UserRef() {}
    public UserRef(Long id) { this.id = id; }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
}