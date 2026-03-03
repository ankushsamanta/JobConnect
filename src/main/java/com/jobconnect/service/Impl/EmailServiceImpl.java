package com.jobconnect.service.Impl;


import com.jobconnect.service.EmailService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class EmailServiceImpl implements EmailService {

    @Autowired
    private JavaMailSender javaMailSender;


    @Override
    public void sendWelcomeMail(String to, String subject, String body) {
        try{
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(to);
            message.setSubject(subject);

            message.setText(body);

            javaMailSender.send(message);
            log.info("Welcome email sent successfully to {}", to);

        } catch (Exception ex) {

            log.error("Failed to send welcome email to {}. Reason: {}", to, ex.getMessage());
        }

    }
}
