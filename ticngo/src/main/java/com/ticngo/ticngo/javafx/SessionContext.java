package com.ticngo.ticngo.javafx;

import com.ticngo.ticngo.entity.Admin;
import com.ticngo.ticngo.entity.Client;
import org.springframework.stereotype.Component;

/**
 * Bean Spring singleton qui stocke l'utilisateur connecté.
 * Partagé entre LoginController, AdminController et ClientController.
 */
@Component
public class SessionContext {

    private Admin currentAdmin;
    private Client currentClient;
    private String role; // "ADMIN", "SUPER_ADMIN", ou "CLIENT"

    public void setAdmin(Admin admin) {
        this.currentAdmin = admin;
        this.currentClient = null;
        this.role = admin.getRole().name();
    }

    public void setClient(Client client) {
        this.currentClient = client;
        this.currentAdmin = null;
        this.role = "CLIENT";
    }

    public void clear() {
        currentAdmin = null;
        currentClient = null;
        role = null;
    }

    public Admin getCurrentAdmin()   { return currentAdmin; }
    public Client getCurrentClient() { return currentClient; }
    public String getRole()          { return role; }
    public boolean isAdmin()         { return "ADMIN".equals(role) || "SUPER_ADMIN".equals(role); }
    public boolean isClient()        { return "CLIENT".equals(role); }

    public String getDisplayName() {
        if (currentAdmin  != null) return currentAdmin.getEmail();
        if (currentClient != null) return currentClient.getName();
        return "";
    }
}
