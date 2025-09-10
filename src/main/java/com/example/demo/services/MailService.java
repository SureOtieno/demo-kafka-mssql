package com.example.demo.services;

import com.example.demo.dto.MailRequest;
import org.springframework.http.ResponseEntity;

public interface MailService {
    ResponseEntity<Object> sendMail(MailRequest mailRequest);
    ResponseEntity<Object> deleteMail(MailRequest mailRequest);
}
