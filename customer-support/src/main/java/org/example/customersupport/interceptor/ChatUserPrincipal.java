package org.example.customersupport.interceptor;

import java.security.Principal;

public class ChatUserPrincipal implements Principal {

    private final String username;
    private final String role;

    public ChatUserPrincipal(String username, String role) {
        this.username = username;
        this.role = role;
    }

    @Override
    public String getName() {
        return username;
    }

    public String getRole() {
        return role;
    }
}