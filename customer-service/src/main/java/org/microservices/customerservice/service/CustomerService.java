package org.microservices.customerservice.service;

import lombok.RequiredArgsConstructor;
import org.microservices.customerservice.entity.Customer;
import org.microservices.customerservice.exception.CustomerNotFoundException;
import org.microservices.customerservice.repository.CustomerRepository;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CustomerService {

    private final CustomerRepository repository;

    public List<Customer> findAll() {
        return repository.findAll();
    }

    public Customer findById(Long id) {
        return repository.findById(id).orElseThrow(() -> new CustomerNotFoundException(id));
    }

    public Customer create(Customer c) {
        if (repository.existsByEmail(c.getEmail()))
            throw new IllegalArgumentException("Cet email existe déjà");
        c.setId(null);
        return repository.save(c);
    }

    public Customer update(Long id, Customer data) {
        Customer c = findById(id);
        c.setNom(data.getNom());
        c.setPrenom(data.getPrenom());
        c.setEmail(data.getEmail());
        c.setTelephone(data.getTelephone());
        c.setAdresse(data.getAdresse());
        c.setVille(data.getVille());
        return repository.save(c);
    }

    public void delete(Long id) {
        findById(id);
        repository.deleteById(id);
    }
}