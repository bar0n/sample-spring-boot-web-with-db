package com.example.sample.mapper;

import com.example.sample.dto.CreatePersonRequest;
import com.example.sample.dto.PersonResponse;
import com.example.sample.dto.UpdatePersonRequest;
import com.example.sample.entity.Person;
import org.springframework.stereotype.Component;

@Component
public class PersonMapper {

    public Person toEntity(CreatePersonRequest request) {
        Person person = new Person();
        person.setFirstName(request.firstName());
        person.setLastName(request.lastName());
        person.setEmail(request.email());
        person.setDateOfBirth(request.dateOfBirth());
        person.setPhoneNumber(request.phoneNumber());
        person.setAddress(request.address());
        return person;
    }

    public void updateEntity(Person person, UpdatePersonRequest request) {
        if (request.firstName() != null) {
            person.setFirstName(request.firstName());
        }
        if (request.lastName() != null) {
            person.setLastName(request.lastName());
        }
        if (request.email() != null) {
            person.setEmail(request.email());
        }
        if (request.dateOfBirth() != null) {
            person.setDateOfBirth(request.dateOfBirth());
        }
        if (request.phoneNumber() != null) {
            person.setPhoneNumber(request.phoneNumber());
        }
        if (request.address() != null) {
            person.setAddress(request.address());
        }
    }

    public PersonResponse toResponse(Person person) {
        return new PersonResponse(
                person.getId(),
                person.getFirstName(),
                person.getLastName(),
                person.getEmail(),
                person.getDateOfBirth(),
                person.getPhoneNumber(),
                person.getAddress(),
                person.getCreatedAt(),
                person.getUpdatedAt()
        );
    }
}
