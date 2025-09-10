package com.example.demo.controllers;


import com.example.demo.dto.MailRequest;
import com.example.demo.services.MailService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("api/v1/mails")
public class MailController {

    @Autowired
    private MailService  mailService;


    @PostMapping("/send")
    public ResponseEntity<Object> publishMessage(@RequestBody MailRequest request) {
        return mailService.sendMail(request);
    }

    @DeleteMapping("/delete")
    public ResponseEntity<Object> deleteMessage(@RequestBody MailRequest request) {
        return mailService.deleteMail(request);
    }
}
