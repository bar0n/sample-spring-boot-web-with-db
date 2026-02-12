package com.example.sample.service;

import com.example.sample.dto.CreatePersonRequest;
import com.example.sample.dto.PersonResponse;
import com.example.sample.dto.UpdatePersonRequest;
import com.example.sample.entity.Person;
import com.example.sample.exception.ResourceNotFoundException;
import com.example.sample.mapper.PersonMapper;
import com.example.sample.repository.PersonRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class PersonService {

    private final PersonRepository personRepository;
    private final PersonMapper personMapper;

    public PersonService(PersonRepository personRepository, PersonMapper personMapper) {
        this.personRepository = personRepository;
        this.personMapper = personMapper;
    }

    public List<PersonResponse> findAll() {
        return personRepository.findAll().stream()
                .map(personMapper::toResponse)
                .toList();
    }

    public PersonResponse findById(Long id) {
        Person person = personRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Person not found with id: " + id));
        return personMapper.toResponse(person);
    }

    @Transactional
    public PersonResponse create(CreatePersonRequest request) {
        if (personRepository.existsByEmail(request.email())) {
            throw new IllegalArgumentException("A person with email '" + request.email() + "' already exists");
        }
        Person person = personMapper.toEntity(request);
        Person saved = personRepository.save(person);
        return personMapper.toResponse(saved);
    }

    @Transactional
    public PersonResponse update(Long id, UpdatePersonRequest request) {
        Person person = personRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Person not found with id: " + id));

        if (request.email() != null && !request.email().equals(person.getEmail())
                && personRepository.existsByEmail(request.email())) {
            throw new IllegalArgumentException("A person with email '" + request.email() + "' already exists");
        }

        personMapper.updateEntity(person, request);
        Person saved = personRepository.save(person);
        return personMapper.toResponse(saved);
    }

    @Transactional
    public void delete(Long id) {
        if (!personRepository.existsById(id)) {
            throw new ResourceNotFoundException("Person not found with id: " + id);
        }
        personRepository.deleteById(id);
    }
}
