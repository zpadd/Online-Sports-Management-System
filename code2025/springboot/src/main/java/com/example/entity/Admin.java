package com.example.entity;

public class Admin {
    private String adminId;
    private String adminName;
    private String adminPassword;
    private String adminTel;
    private String adminEmail;
    private String adminProfile;
    //非数据库字段
    private String ids;
    private String[] idsArr;
    private  String token;
    private  String role;
    public String[] getIdsArr() {
        return idsArr;
    }

    public void setIdsArr(String[] idsArr) {
        this.idsArr = idsArr;
    }


    public  String getIds(){
        return  ids;
    }
    public void setIds(String ids){
        this.ids=ids;
    }
    // Getter 方法
    public String getAdminId() {
        return adminId;
    }

    public String getAdminName() {
        return adminName;
    }

    public String getAdminPassword() {
        return adminPassword;
    }

    public String getAdminTel() {
        return adminTel;
    }

    public String getAdminEmail() {
        return adminEmail;
    }

    // Setter 方法
    public void setAdminId(String adminId) {
        this.adminId = adminId;
    }

    public void setAdminName(String adminName) {
        this.adminName = adminName;
    }

    public void setAdminPassword(String adminPassword) {
        this.adminPassword = adminPassword;
    }

    public void setAdminTel(String adminTel) {
        this.adminTel = adminTel;
    }

    // 修正方法名
    public void setAdminEmail(String adminEmail) {
        this.adminEmail = adminEmail;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public String getAdminProfile() {
        return adminProfile;
    }

    public void setAdminProfile(String adminProfile) {
        this.adminProfile = adminProfile;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }
}