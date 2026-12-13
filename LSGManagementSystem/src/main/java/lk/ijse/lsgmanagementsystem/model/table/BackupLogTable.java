package lk.ijse.lsgmanagementsystem.model.table;

public class BackupLogTable {
    private String id;
    private String file;
    private String doneBy;
    private String time;
    private String status;

    public BackupLogTable() {
    }
    

    public BackupLogTable(String id, String file, String doneBy, String time, String status) {
        this.id = id;
        this.file = file;
        this.doneBy = doneBy;
        this.time = time;
        this.status = status;
    }

    public String getId() {
        return id;
    }

    public String getFile() {
        return file;
    }

    public String getDoneBy() {
        return doneBy;
    }

    public String getTime() {
        return time;
    }

    public String getStatus() {
        return status;
    }

    public void setId(String id) {
        this.id = id;
    }

    public void setFile(String file) {
        this.file = file;
    }

    public void setDoneBy(String doneBy) {
        this.doneBy = doneBy;
    }

    public void setTime(String time) {
        this.time = time;
    }

    public void setStatus(String status) {
        this.status = status;
    }
    
}
