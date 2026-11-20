package lk.ijse.lsgmanagementsystem.model.table;

import java.util.Date;
import lk.ijse.lsgmanagementsystem.model.enums.Districts;
import lk.ijse.lsgmanagementsystem.model.enums.MemberCategory;
import lk.ijse.lsgmanagementsystem.model.enums.Status;

public class MemberTable {
    private int member_id;
    private MemberCategory category;
    private Districts district;
    private String full_name;
    private String phone;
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
    
}
