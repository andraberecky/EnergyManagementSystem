package org.example.authservice.dto;

public class CreateProfileRequest {

    private String username;
    private String name;
    private String email;
    private String city;
    private String role;

    public CreateProfileRequest() {
    }

    public CreateProfileRequest(String username, String name,
                                String email, String city, String role) {
        this.username = username;
        this.name = name;
        this.email = email;
        this.city = city;
        this.role = role;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }
}
