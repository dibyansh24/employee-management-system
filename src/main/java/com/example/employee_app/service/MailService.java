package com.example.employee_app.service;

import com.example.employee_app.entity.Employee;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class MailService {

    private final JavaMailSender mailSender;

    @Value("${spring.mail.username}")
    private String fromAddress;

    public MailService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    public void sendOnboardingMail(Employee employee) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(fromAddress);
        message.setTo(employee.getEmail());
        message.setSubject("Account activation");

        String activationLink = "http://localhost:8080/employees/activate?empId=" + employee.getEmpId();

        String text = "Hi " + employee.getName() + ",\n\n"
                + "Please click the link below to activate your account :\n"
                + activationLink + "\n\n"
                + "Thank you.";

        message.setText(text);
        mailSender.send(message);
    }
}
