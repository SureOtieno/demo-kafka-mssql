package com.example.demo.model.repositories;

import com.example.demo.model.EntityUser;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface EntityUserRepository extends JpaRepository<EntityUser, Integer> {
    EntityUser findByEmail(String email);
    EntityUser findByUsername(String username);

}
