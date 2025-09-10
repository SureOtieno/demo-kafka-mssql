package com.example.demo.dto;

import com.example.demo.model.EntityUser;
import jakarta.persistence.Entity;
import lombok.*;

@Data
@RequiredArgsConstructor
public class MailRequest {
    private String recipient;
    private String sender;
    private String subject;
    private String body;

}
