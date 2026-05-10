package sn.polytech.actualites.dto;

public class LoginResponse {

    private boolean authenticated;
    private boolean admin;
    private String message;

    public LoginResponse() {
    }

    public LoginResponse(boolean authenticated, boolean admin, String message) {
        this.authenticated = authenticated;
        this.admin = admin;
        this.message = message;
    }

    public boolean isAuthenticated() {
        return authenticated;
    }

    public void setAuthenticated(boolean authenticated) {
        this.authenticated = authenticated;
    }

    public boolean isAdmin() {
        return admin;
    }

    public void setAdmin(boolean admin) {
        this.admin = admin;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}
