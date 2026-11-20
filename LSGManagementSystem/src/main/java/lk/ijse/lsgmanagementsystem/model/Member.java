
package lk.ijse.lsgmanagementsystem.model;

import lk.ijse.lsgmanagementsystem.model.enums.Status;
import java.util.Date;
import lk.ijse.lsgmanagementsystem.model.enums.Districts;
import lk.ijse.lsgmanagementsystem.model.enums.MemberCategory;
public class Member {
    private int member_id;
    private MemberCategory category; 
    private Districts district;
    private String full_name;
    private String phone; 
    private String email; 
    private String address; 
    private Date joined_date; 
    private Status status; 


    public Member(MemberCategory category, Districts district_id, String full_name, String phone, String email, String address, Date joined_date, Status status) {

        this.category= category;
        this.district = district_id;
        this.full_name = full_name;
        this.phone = phone;
        this.email = email;
        this.address = address;
        this.joined_date = joined_date;
        this.status = status;
    }

    public Member(MemberCategory category, Districts district, String full_name, String phone, String email, String address, Status status,int member_id) {
        this.category = category;
        this.district = district;
        this.full_name = full_name;
        this.phone = phone;
        this.email = email;
        this.address = address;
        this.status = status;
        this.member_id=member_id;
    }

    public void setMember_id(int member_id) {
        this.member_id = member_id;
    }
    
    public int getMember_id() {
        return member_id;
    }

    public MemberCategory getCategory() {
        return category;
    }

    public Districts getDistrict() {
        return district;
    }

    public String getFull_name() {
        return full_name;
    }

    public String getPhone() {
        return phone;
    }

    public String getEmail() {
        return email;
    }

    public String getAddress() {
        return address;
    }

    public Date getJoined_date() {
        return joined_date;
    }

    public Status getStatus() {
        return status;
    }
    
    
}
