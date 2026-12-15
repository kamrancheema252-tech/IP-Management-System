/*
 * IP Management System (IPMS)
 * Author : Kamran Ilyas
 * Project: Semester project - December 2026
 * License: MIT
 */
public class IPRecord {
    private int id;
    private String computerName;
    private String ipAddress;
    private String status;

    public IPRecord(int id, String computerName, String ipAddress, String status) {
        this.id = id;
        this.computerName = computerName;
        this.ipAddress = ipAddress;
        this.status = status;
    }

    public int getId() { return id; }
    public String getComputerName() { return computerName; }
    public String getIpAddress() { return ipAddress; }
    public String getStatus() { return status; }
}