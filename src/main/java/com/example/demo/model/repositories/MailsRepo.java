package com.example.demo.model.repositories;

import com.example.demo.model.EntityUser;
import com.example.demo.model.Mails;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface MailsRepo extends JpaRepository<Mails, Integer> {
    Mails findBySenderAndRecipient(String sender, String recipient);
    Mails findMailsById(int id);
}
