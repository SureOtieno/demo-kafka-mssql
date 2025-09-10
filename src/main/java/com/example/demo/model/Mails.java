package com.example.demo.model;


import com.example.demo.dto.MailRequest;
import jakarta.persistence.*;
import lombok.*;

@Data
@Entity
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class Mails extends MailRequest {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;
    private String subject;
    @Lob
    @Column(columnDefinition = "NVARCHAR(MAX)")
    private String body;

    private String sender;

    private String recipient;

}
