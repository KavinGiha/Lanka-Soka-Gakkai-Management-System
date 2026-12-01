package lk.ijse.lsgmanagementsystem.model.table;

import java.util.Date;
import lk.ijse.lsgmanagementsystem.model.enums.Districts;
import lk.ijse.lsgmanagementsystem.model.enums.MemberCategory;
import lk.ijse.lsgmanagementsystem.model.enums.Status;

public class MemberTable {
    private int member_id;
    private String memberId;
    private MemberCategory category;
    private Districts district;
    private String full_name;
    private String phone;
    private String email;
    private String address;
    private Date joined_date;
    private Status status;

    public MemberTable( int member_id,MemberCategory category, Districts district, String full_name, String phone, Date joined_date, Status status) {
        this.member_id=  member_id;
        this.category = category;
        this.district = district;
        this.full_name = full_name;
        this.phone = phone;
        this.joined_date = joined_date;
        this.status = status;
    }

    public String getMemberId() {
        return memberId;
    }

    public String getAddress() {
        return address;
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

    public Date getJoined_date() {
        return joined_date;
    }

    public Status getStatus() {
        return status;
    }
    
    public String getEmail() {
        return email;
    }

    public void setMember_id(int member_id) {
        this.member_id = member_id;
    }

    public void setCategory(MemberCategory category) {
        this.category = category;
    }

    public void setDistrict(Districts district) {
        this.district = district;
    }

    public void setFull_name(String full_name) {
        this.full_name = full_name;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public void setJoined_date(Date joined_date) {
        this.joined_date = joined_date;
    }

    public void setStatus(Status status) {
        this.status = status;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public void setMemberId(String memberId) {
        this.memberId = memberId;
    }

    public void setAddress(String address) {
        this.address = address;
    }
    

    
    
}
