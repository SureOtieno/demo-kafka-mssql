package com.example.demo.services;

import com.example.demo.dto.GenericResponse;
import com.example.demo.dto.MailRequest;
import com.example.demo.dto.MessageRequest;
import com.example.demo.model.Mails;
import org.springframework.http.ResponseEntity;

import java.util.Map;

public interface MailService {
    ResponseEntity<Object> getMails(Map<String, String> getParams);
    ResponseEntity<GenericResponse<Mails>> sendMessage(MailRequest mailRequest);
    ResponseEntity<GenericResponse<Mails>> sendTextMessage(MessageRequest message);
    ResponseEntity<GenericResponse<Mails>> deleteMail(int id);
    ResponseEntity<GenericResponse<Mails>> findMail(int id);
}
