package com.jobconnect.service;

public interface EmailService {

    void sendWelcomeMail(String to , String subject, String body);
}
