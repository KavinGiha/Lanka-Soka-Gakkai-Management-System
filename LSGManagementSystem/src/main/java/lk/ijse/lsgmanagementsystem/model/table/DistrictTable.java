package lk.ijse.lsgmanagementsystem.model.table;

import lk.ijse.lsgmanagementsystem.model.enums.Districts;


public class DistrictTable {
    private String id;
    private String leader;
    private Districts distric;
    private String dis;
    private int members;
    private String status;

    public DistrictTable() {
    }

    public DistrictTable(String id, String leader, Districts distric, String status) {
        this.id = id;
        this.leader = leader;
        this.distric = distric;
        this.status = status;
    }

    public DistrictTable(String id, Districts distric, String status) {
        this.id = id;
        this.distric = distric;
        this.status = status;
    }

    public String getDis() {
        return dis;
    }

    public void setDis(String dis) {
        this.dis = dis;
    }

    public void setId(String id) {
        this.id = id;
    }

    public void setLeader(String leader) {
        this.leader = leader;
    }

    public void setDistric(Districts distric) {
        this.distric = distric;
    }

    public void setMembers(int members) {
        this.members = members;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getId() {
        return id;
    }

    public String getLeader() {
        return leader;
    }

    public Districts getDistric() {
        return distric;
    }

    public int getMembers() {
        return members;
    }

    public String getStatus() {
        return status;
    }
    
}
