package com.example.sample.controller;

import com.example.sample.dto.CreatePersonRequest;
import com.example.sample.dto.PersonResponse;
import com.example.sample.dto.UpdatePersonRequest;
import com.example.sample.repository.PersonRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.resttestclient.TestRestTemplate;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureTestRestTemplate;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.ActiveProfiles;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.time.LocalDate;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureTestRestTemplate
@Testcontainers
@ActiveProfiles("test")
class PersonControllerIntegrationTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:17-alpine");

    @Autowired
    private TestRestTemplate restTemplate;

    @Autowired
    private PersonRepository personRepository;

    @BeforeEach
    void setUp() {
        personRepository.deleteAll();
    }

    @Test
    void shouldCreatePerson() {
        CreatePersonRequest request = new CreatePersonRequest(
                "John", "Doe", "john.doe@example.com",
                LocalDate.of(1990, 5, 15), "+1-555-123-4567", "123 Main St");

        ResponseEntity<PersonResponse> response = restTemplate.postForEntity(
                "/api/persons", request, PersonResponse.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().id()).isNotNull();
        assertThat(response.getBody().firstName()).isEqualTo("John");
        assertThat(response.getBody().lastName()).isEqualTo("Doe");
        assertThat(response.getBody().email()).isEqualTo("john.doe@example.com");
        assertThat(response.getBody().dateOfBirth()).isEqualTo(LocalDate.of(1990, 5, 15));
        assertThat(response.getBody().phoneNumber()).isEqualTo("+1-555-123-4567");
        assertThat(response.getBody().address()).isEqualTo("123 Main St");
        assertThat(response.getBody().createdAt()).isNotNull();
        assertThat(response.getBody().updatedAt()).isNotNull();
    }

    @Test
    void shouldGetAllPersons() {
        createTestPerson("Alice", "Smith", "alice@example.com");
        createTestPerson("Bob", "Jones", "bob@example.com");

        ResponseEntity<PersonResponse[]> response = restTemplate.getForEntity(
                "/api/persons", PersonResponse[].class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).hasSize(2);
    }

    @Test
    void shouldGetPersonById() {
        PersonResponse created = createTestPerson("Charlie", "Brown", "charlie@example.com");

        ResponseEntity<PersonResponse> response = restTemplate.getForEntity(
                "/api/persons/" + created.id(), PersonResponse.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().firstName()).isEqualTo("Charlie");
        assertThat(response.getBody().lastName()).isEqualTo("Brown");
    }

    @Test
    void shouldReturn404WhenPersonNotFound() {
        ResponseEntity<Map> response = restTemplate.getForEntity(
                "/api/persons/999", Map.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }

    @Test
    void shouldUpdatePerson() {
        PersonResponse created = createTestPerson("Dave", "Wilson", "dave@example.com");

        UpdatePersonRequest updateRequest = new UpdatePersonRequest(
                "David", null, null, null, "+1-555-999-0000", null);

        ResponseEntity<PersonResponse> response = restTemplate.exchange(
                "/api/persons/" + created.id(),
                HttpMethod.PUT,
                new HttpEntity<>(updateRequest),
                PersonResponse.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().firstName()).isEqualTo("David");
        assertThat(response.getBody().lastName()).isEqualTo("Wilson");
        assertThat(response.getBody().phoneNumber()).isEqualTo("+1-555-999-0000");
    }

    @Test
    void shouldDeletePerson() {
        PersonResponse created = createTestPerson("Eve", "Taylor", "eve@example.com");

        ResponseEntity<Void> deleteResponse = restTemplate.exchange(
                "/api/persons/" + created.id(),
                HttpMethod.DELETE,
                null,
                Void.class);

        assertThat(deleteResponse.getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);

        ResponseEntity<Map> getResponse = restTemplate.getForEntity(
                "/api/persons/" + created.id(), Map.class);
        assertThat(getResponse.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }

    @Test
    void shouldReturn409WhenDuplicateEmail() {
        createTestPerson("Frank", "Garcia", "frank@example.com");

        CreatePersonRequest duplicate = new CreatePersonRequest(
                "Frances", "Garcia", "frank@example.com",
                null, null, null);

        ResponseEntity<Map> response = restTemplate.postForEntity(
                "/api/persons", duplicate, Map.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
    }

    @Test
    void shouldReturn400WhenInvalidInput() {
        CreatePersonRequest invalid = new CreatePersonRequest(
                "", "", "not-an-email", null, null, null);

        ResponseEntity<Map> response = restTemplate.postForEntity(
                "/api/persons", invalid, Map.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
    }

    private PersonResponse createTestPerson(String firstName, String lastName, String email) {
        CreatePersonRequest request = new CreatePersonRequest(
                firstName, lastName, email, LocalDate.of(1990, 1, 1), null, null);

        ResponseEntity<PersonResponse> response = restTemplate.postForEntity(
                "/api/persons", request, PersonResponse.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        return response.getBody();
    }
}
