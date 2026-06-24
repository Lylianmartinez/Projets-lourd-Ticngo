package com.ticngo.ticngo.service;

import com.ticngo.ticngo.dto.RegisterForm;
import com.ticngo.ticngo.entity.Client;
import com.ticngo.ticngo.repository.ClientRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.NoSuchElementException;

@Service
public class ClientService {

    @Autowired
    private ClientRepository clientRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    public List<Client> findAll() {
        return clientRepository.findAll();
    }

    public Client findById(Long id) {
        return clientRepository.findById(id)
            .orElseThrow(() -> new NoSuchElementException("Client introuvable : " + id));
    }

    public Client findByEmail(String email) {
        return clientRepository.findByEmailIgnoreCase(email)
            .orElseThrow(() -> new NoSuchElementException("Client introuvable : " + email));
    }

    public Client save(Client client) {
        return clientRepository.save(client);
    }

    public void delete(Long id) {
        clientRepository.deleteById(id);
    }

    public List<Client> search(String query) {
        if (query == null || query.isBlank()) return findAll();
        return clientRepository.findByNameContainingIgnoreCaseOrEmailContainingIgnoreCase(query, query);
    }

    public Client register(RegisterForm form) {
        if (clientRepository.findByEmailIgnoreCase(form.getEmail()).isPresent()) {
            throw new IllegalArgumentException("Cet email est déjà utilisé");
        }
        Client client = new Client();
        client.setName(form.getName());
        client.setEmail(form.getEmail());
        client.setPhone(form.getPhone());
        client.setPassword(passwordEncoder.encode(form.getPassword()));
        return clientRepository.save(client);
    }
}
