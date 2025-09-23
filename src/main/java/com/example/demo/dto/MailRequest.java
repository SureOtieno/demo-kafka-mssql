package com.example.demo.dto;

import lombok.*;

import java.sql.Timestamp;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class MailRequest {

    private String recipient;
    private String sender;
    private String subject;
    private String body;


}
