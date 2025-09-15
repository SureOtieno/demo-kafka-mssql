package com.example.demo.model;


import com.example.demo.dto.MailRequest;
import jakarta.persistence.*;
import lombok.*;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.UUID;

@Data
@Entity
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class Mails {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    private String subject;
    @Lob
    @Column(columnDefinition = "NVARCHAR(MAX)")
    private String body;

    @Column(nullable = false)
    private String sender;

    @Column(nullable = false)
    private String recipient;

    @Builder.Default
    private Instant sentAt = Instant.now();

}
