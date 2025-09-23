package com.example.demo.model.repositories;

import com.example.demo.model.EntityUser;
import com.example.demo.model.Mails;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Map;

@Repository
public interface MailsRepo extends JpaRepository<Mails, Integer>, MailsRepoCustom {
    Mails findMailsById(int id);
    Mails findMailsBySender(String sender);
    Mails findMailsByRecipient(String recipient);
}
