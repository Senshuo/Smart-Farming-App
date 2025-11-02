package com.example.smartfarming.Model.s;

public class User {
    public String username;
    private String mail;
    public Boolean status;
    public String creationTime;
    public String lastSignInTime;
    private Boolean isAdmin;
    private String uid;
    public User(){

    }

    public User(String uid){
        this.uid = uid;
    }
    public User(Boolean isAdmin){
        this.isAdmin = isAdmin;
    }
    public User(String username, String mail, Boolean isAdmin, Boolean status, String creationTime, String lastSignInTime){
        this.username = username;
        this.mail = mail;
        this.isAdmin = isAdmin;
        this.status = status;
        this.creationTime = creationTime;
        this.lastSignInTime = lastSignInTime;
    }

    public String getUsername() { return username; }

    public void setUsername(String username) { this.username = username; }

    public Boolean getIsAdmin() {
        return isAdmin;
    }

    public void setIsAdmin(Boolean isAdmin) {
        this.isAdmin = isAdmin;
    }

    public String getUid() {
        return uid;
    }

    public void setUid(String uid) {
        this.uid = uid;
    }

    public void setMail(String mail){
        this.mail = mail;
    }

    public String getMail(){
        return mail;
    }

    public void setStatus(Boolean status){
        this.status = status;
    }

    public Boolean getStatus(){
        return status;
    }

    public void setCreationTime(String creationTime){
        this.creationTime = creationTime;
    }

    public String getCreationTime(){
        return creationTime;
    }

    public void setLastSignInTime(String lastSignInTime){
        this.lastSignInTime = lastSignInTime;
    }

    public String getLastSignInTime(){
        return lastSignInTime;
    }
}
