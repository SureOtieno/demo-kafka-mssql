package com.example.demo.controllers;


import com.example.demo.dto.GenericResponse;
import com.example.demo.dto.MailRequest;
import com.example.demo.dto.MessageRequest;
import com.example.demo.model.Mails;
import com.example.demo.services.MailService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("api/v1/mails")
public class MailController {

    @Qualifier("text")
    @Autowired
    private MailService  textService;

    @Qualifier("mail")
    @Autowired
    private MailService  mailService;


    @PostMapping("/send_text")
    public ResponseEntity<GenericResponse<Mails>> publishTextMessage(@RequestBody MessageRequest request) {
        return textService.sendTextMessage(request);
    }

    @PostMapping("/send_mail")
    public ResponseEntity<GenericResponse<Mails>> publishMessage(@RequestBody MailRequest request) {
        return mailService.sendMessage(request);
    }

    @GetMapping("/get_mails")
    public ResponseEntity<Object> getMessages(@RequestParam Map<String, String> getParams) {
        return mailService.getMails(getParams);
    }

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<GenericResponse<Mails>> deleteMail(@PathVariable int id) {
        return mailService.deleteMail(id);
    }

    @GetMapping("/get/{id}")
    public ResponseEntity<GenericResponse<Mails>> getMail(@PathVariable int id) {
        return mailService.findMail(id);
    }
}
