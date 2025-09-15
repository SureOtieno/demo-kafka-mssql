package com.example.demo.services.impl;

import com.example.demo.dto.GenericResponse;
import com.example.demo.dto.MailRequest;
import com.example.demo.dto.MessageRequest;
import com.example.demo.model.EntityUser;
import com.example.demo.model.Mails;
import com.example.demo.model.repositories.EntityUserRepository;
import com.example.demo.model.repositories.MailsRepo;
import com.example.demo.services.MailService;
import com.example.demo.utils.ResponseUtil;
import com.example.demo.utils.constants.Constants;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.logging.Level;
import java.util.logging.Logger;


@Service
@Qualifier("mail")
public class MailServiceImpl implements MailService {

    @Autowired
    private MailsRepo mailsRepo;

    @Autowired
    private JavaMailSender mailSender;

    @Autowired
    private EntityUserRepository userRepo;


    private final Logger LOGGER = Logger.getLogger(String.valueOf(this.getClass()));

    private final KafkaTemplate<String, MailRequest> kafkaTemplate;

    public MailServiceImpl( KafkaTemplate<String, MailRequest> kafkaTemplate) {
//        this.streamBridge = streamBridge;
        this.kafkaTemplate = kafkaTemplate;
    }

    @Override
    public ResponseEntity<GenericResponse<Mails>> sendMessage(MailRequest mailRequest) {

        String mailId = UUID.randomUUID().toString();

        String subject = mailRequest.getSubject();
        String body = mailRequest.getBody();
        String senderEmail = mailRequest.getSender();
        String recipientEmail = mailRequest.getRecipient();


        Mails mail = Mails.builder()
                .sender(mailRequest.getSender())
                .recipient(mailRequest.getRecipient())
                .subject(mailRequest.getSubject())
                .body(mailRequest.getBody())
                        .build();

        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(senderEmail);
        message.setTo(recipientEmail);
        message.setSubject(subject);
        message.setText(body);

        mailSender.send(message);

        Mails createdMail = mailsRepo.save(mail);

        MailRequest newSavedMail = new MailRequest(
                createdMail.getSender(),
                createdMail.getRecipient(),
                createdMail.getSubject(),
                createdMail.getBody()
                );

        CompletableFuture<SendResult<String, MailRequest>> future = kafkaTemplate.send("send_mail", mailId, newSavedMail);

        future.whenComplete((result, e) -> {
            if (e != null) {
                LOGGER.log(Level.WARNING, "Failed to send mail to topic", e);
            } else {
                LOGGER.info("Successfully sent mail to topic with offset: " + result.getRecordMetadata().offset());
            }
        });

        return ResponseUtil.buildResponse(
                HttpStatus.OK,
                Constants.SUCCESS,
                Constants.SUCCESS,
                mail
        );
    }

    @Override
    public ResponseEntity<GenericResponse<Mails>> sendTextMessage(MessageRequest message) {
        return null;
    }

    /**
     * This method acts as the consumer. It listens for messages on the "send_mail"
     * topic and handles the logic for persisting the email.
     *
     * @param mail the Mails object received from the Kafka topic
     */
    @KafkaListener(topics = "send_mail", groupId = "demo-streams-app")
    @Transactional
    public void listenForMail(MailRequest mail) {
        try {
            LOGGER.info("Consumed mail and saved to database: " + mail.toString());
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Failed to save mail to database", e);
        }
    }


    @Override
    public ResponseEntity<GenericResponse<Mails>> deleteMail(int id) {
        Mails existingEmail = mailsRepo.findMailsById(id);
        if (existingEmail == null) {
            return ResponseUtil.buildMailResponse(
                    HttpStatus.NOT_FOUND,
                    Constants.RECORD_NOT_FOUND + ". No mail exists by that id",
                    Constants.RECORD_NOT_FOUND,
                    null
            );
        }

        String mailId = UUID.randomUUID().toString();

        MailRequest deletedMail = new MailRequest();
        deletedMail.setSender(existingEmail.getSender());
        deletedMail.setRecipient(existingEmail.getRecipient());
        deletedMail.setSubject(existingEmail.getSubject());
        deletedMail.setBody(existingEmail.getBody());

        kafkaTemplate.send("delete_mail", mailId, deletedMail);

        mailsRepo.delete(existingEmail);


        return ResponseUtil.buildResponse(
                HttpStatus.OK,
                Constants.DELETED,
                Constants.DELETED,
                existingEmail
        );
    }

//    @KafkaListener(topics = "delete_mail", groupId = "demo-streams-app")
//    @Transactional
//    public void listenForDeletedMail(MailRequest mail) {
//        try {
//            LOGGER.info("Consumed mail deletion event. Mail record deleted from database: " + mail.toString());
//        } catch (Exception e) {
//            LOGGER.log(Level.SEVERE, "Failed to delete mail from database", e);
//        }
//    }
}
