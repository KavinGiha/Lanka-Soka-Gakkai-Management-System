package lk.ijse.lsgmanagementsystem.model;

import lk.ijse.lsgmanagementsystem.model.enums.Roles;
import lk.ijse.lsgmanagementsystem.model.enums.Status;

public class User {
    private int user_id;
    private int role_id;
    private Roles role_name;
    private String full_name;
    private String user_name;
    private String password;
    private String email;
    private Status status;

    public User() {
    }
    

    public User( int role_id, Roles role_name, String full_name, String user_name, String password, String email) {
        
        this.role_id = role_id;
        this.role_name = role_name;
        this.full_name = full_name;
        this.user_name = user_name;
        this.password = password;
        this.email = email;
        this.status = Status.ACTIVE;
    }

    public User(int user_id, Roles role_name, String full_name, String user_name, String email, Status status) {
        this.user_id = user_id;
        this.role_name = role_name;
        this.full_name = full_name;
        this.user_name = user_name;
        this.email = email;
        this.status = status;
    }

    public void setRole_id(int role_id) {
        this.role_id = role_id;
    }

    public void setRole_name(Roles role_name) {
        this.role_name = role_name;
    }

    public void setFull_name(String full_name) {
        this.full_name = full_name;
    }

    public void setUser_name(String user_name) {
        this.user_name = user_name;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public void setStatus(Status status) {
        this.status = status;
    }
    
    
    public void setUser_id(int user_id) {
        this.user_id = user_id;
    }

    public int getUser_id() {
        return user_id;
    }

    public int getRole_id() {
        return role_id;
    }

    public Roles getRole_name() {
        return role_name;
    }

    public String getFull_name() {
        return full_name;
    }

    public String getUser_name() {
        return user_name;
    }

    public String getPassword() {
        return password;
    }

    public String getEmail() {
        return email;
    }

    public Status getStatus() {
        return status;
    }

    public void deactiavte() {
        this.status = Status.DEACTIVE;
    }
}
