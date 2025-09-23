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
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.logging.Level;
import java.util.logging.Logger;


@Service
@Qualifier("text")
public class MessageServiceImpl implements MailService {
    @Autowired
    private MailsRepo mailsRepo;

//    public final StreamBridge streamBridge;

    @Autowired
    private EntityUserRepository userRepo;

    private final Logger LOGGER = Logger.getLogger(String.valueOf(this.getClass()));

    private final KafkaTemplate<String, MessageRequest> kafkaTemplate;

    public MessageServiceImpl( KafkaTemplate<String, MessageRequest> kafkaTemplate) {
//        this.streamBridge = streamBridge;
        this.kafkaTemplate = kafkaTemplate;
    }

    @Override
    public ResponseEntity<Object> getMails(Map<String, String> getParams) {
        return null;
    }

    @Override
    public ResponseEntity<GenericResponse<Mails>> sendMessage(MailRequest request) {
        return null;
    }

    /**
     * This method acts as the producer. It receives a mail request,
     * builds a Mail object, and sends it to the Kafka topic.
     * The actual mail processing is handled by the consumer.
     *
     * @param message the request to send an email
     * @return a ResponseEntity indicating the result
     */
    @Override
    public ResponseEntity<GenericResponse<Mails>> sendTextMessage(MessageRequest message) {
        EntityUser sender = userRepo.findByEmail(message.getSender());
        EntityUser recipient = userRepo.findByEmail(message.getRecipient());

        if (sender != null || recipient != null) {
            return ResponseUtil.buildResponse(
                    HttpStatus.BAD_REQUEST,
                    Constants.USER_NOT_FOUND,
                    Constants.USER_NOT_FOUND,
                    null

            );
        }

        String mailId = UUID.randomUUID().toString();

        String body = message.getMessage();
        String senderPhone = message.getSender();
        String recipientPhone = message.getRecipient();


        Mails mail = Mails.builder()
                .sender(senderPhone)
                .recipient(recipientPhone)
                .body(body)
                .build();


        Mails createdMail = mailsRepo.save(mail);

        MessageRequest newSavedMail = new MessageRequest(
                createdMail.getSender(),
                createdMail.getRecipient(),
                createdMail.getBody()
        );

        CompletableFuture<SendResult<String, MessageRequest>> future = kafkaTemplate.send("send_mail", mailId, newSavedMail);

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

//    /**
//     * This method acts as the consumer. It listens for messages on the "send_mail"
//     * topic and handles the logic for persisting the email.
//     *
//     * @param mail the Mails object received from the Kafka topic
//     */
//    @KafkaListener(topics = "send_mail", groupId = "mail-group")
//    @Transactional
//    public void listenForMail(MailRequest mail) {
//        try {
//            LOGGER.info("Consumed mail and saved to database: " + mail.toString());
//        } catch (Exception e) {
//            LOGGER.log(Level.SEVERE, "Failed to save mail to database", e);
//        }
//    }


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

        MessageRequest deletedMail = new MessageRequest();
        deletedMail.setSender(existingEmail.getSender());
        deletedMail.setRecipient(existingEmail.getRecipient());
        deletedMail.setMessage(existingEmail.getBody());

        kafkaTemplate.send("delete_mail", mailId, deletedMail);

        mailsRepo.delete(existingEmail);


        return ResponseUtil.buildResponse(
                HttpStatus.OK,
                Constants.DELETED,
                Constants.DELETED,
                existingEmail
        );
    }

    @Override
    public ResponseEntity<GenericResponse<Mails>> findMail(int id) {
        return null;
    }
//
//    @KafkaListener(topics = "delete_mail", groupId = "mail-group")
//    @Transactional
//    public void listenForDeletedMail(MailRequest mail) {
//        try {
//            LOGGER.info("Consumed mail deletion event. Mail record deleted from database: " + mail.toString());
//        } catch (Exception e) {
//            LOGGER.log(Level.SEVERE, "Failed to delete mail from database", e);
//        }
//    }
}
