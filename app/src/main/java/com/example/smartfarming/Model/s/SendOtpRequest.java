package com.example.smartfarming.Model.s;

public class SendOtpRequest {
    private String email;

    public SendOtpRequest(){

    }
    public SendOtpRequest(String email) {
        this.email = email;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }
}