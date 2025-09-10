package com.example.demo.services.impl;

import com.example.demo.dto.MailRequest;
import com.example.demo.model.EntityUser;
import com.example.demo.model.Mails;
import com.example.demo.model.repositories.EntityUserRepository;
import com.example.demo.model.repositories.MailsRepo;
import com.example.demo.services.MailService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.logging.Level;
import java.util.logging.Logger;


@Service
public class MailServiceImpl implements MailService {

    @Autowired
    private MailsRepo mailsRepo;

    @Autowired
    private EntityUserRepository userRepo;

    private final Logger LOGGER = Logger.getLogger(String.valueOf(this.getClass()));

    private final KafkaTemplate<String, MailRequest> kafkaTemplate;

    public MailServiceImpl(KafkaTemplate<String, MailRequest> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    /**
     * This method acts as the producer. It receives a mail request,
     * builds a Mail object, and sends it to the Kafka topic.
     * The actual mail processing is handled by the consumer.
     *
     * @param mailRequest the request to send an email
     * @return a ResponseEntity indicating the result
     */
    @Override
    public ResponseEntity<Object> sendMail(MailRequest mailRequest) {
        EntityUser sender = userRepo.findByEmail(mailRequest.getSender());
        EntityUser recipient = userRepo.findByEmail(mailRequest.getRecipient());

        if (sender == null || recipient == null) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }

        String mailId = UUID.randomUUID().toString();

        Mails mail = Mails.builder()
                .sender(mailRequest.getSender())
                .recipient(mailRequest.getRecipient())
                .subject(mailRequest.getSubject())
                .body(mailRequest.getBody())
                        .build();
        
        
        mailsRepo.save(mail);

        CompletableFuture<SendResult<String, MailRequest>> future = kafkaTemplate.send("send_mail", mailId, mail);

        future.whenComplete((result, e) -> {
            if (e != null) {
                LOGGER.log(Level.WARNING, "Failed to send mail to topic", e);
            } else {
                LOGGER.info("Successfully sent mail to topic with offset: " + result.getRecordMetadata().offset());
            }
        });

        return ResponseEntity.status(HttpStatus.ACCEPTED).body(mail);
    }

    /**
     * This method acts as the consumer. It listens for messages on the "send_mail"
     * topic and handles the logic for persisting the email.
     *
     * @param mail the Mails object received from the Kafka topic
     */
    @KafkaListener(topics = "send_mail", groupId = "mail-group")
    @Transactional
    public void listenForMail(MailRequest mail) {
        try {
            LOGGER.info("Consumed mail and saved to database: " + mail.toString());
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Failed to save mail to database", e);
        }
    }


    @Override
    public ResponseEntity<Object> deleteMail(MailRequest mailRequest) {
        Mails existingSenderEmail = mailsRepo.findBySenderAndRecipient(mailRequest.getSender(), mailRequest.getRecipient());
        if (existingSenderEmail == null) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
        mailsRepo.delete(existingSenderEmail);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }
}
