package lk.ijse.lsgmanagementsystem.model;

import lk.ijse.lsgmanagementsystem.model.enums.Roles;

public class Staff {
    private int user_id;
    private int role_id;
    private Roles role_name;
    private String full_name;
    private String user_name;
    private String password;
    private String email;
    private boolean status ;

    public Staff(int user_id, int role_id, Roles role_name, String full_name, String user_name, String password, String email) {
        this.user_id = user_id;
        this.role_id = role_id;
        this.role_name = role_name;
        this.full_name = full_name;
        this.user_name = user_name;
        this.password = password;
        this.email = email;
        this.status = true;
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

    public boolean isStatus() {
        return status;
    }
    
    public void deactiavte(){
        this.status=false;
    }
}
