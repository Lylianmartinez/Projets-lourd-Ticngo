package com.ticngo.ticngo.repository;

import com.ticngo.ticngo.entity.Client;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ClientRepository extends JpaRepository<Client, Long> {
    Optional<Client> findByEmailIgnoreCase(String email);
    List<Client> findByNameContainingIgnoreCaseOrEmailContainingIgnoreCase(String name, String email);
}
