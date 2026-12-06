package ru.hogwarts.school2.controller;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Collection;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import ru.hogwarts.school2.model.Faculty;
import ru.hogwarts.school2.model.Student;
import ru.hogwarts.school2.repository.FacultyRepository;
import ru.hogwarts.school2.repository.StudentRepository;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class FacultyControllerTest {
//покрывает все 7 эндпоинтов FacultyController + негативный кейс 404
    @LocalServerPort
    private int port;

    @Autowired
    private TestRestTemplate restTemplate;

    @Autowired
    private FacultyRepository facultyRepository;

    @Autowired
    private StudentRepository studentRepository;

    private String getBaseUrl() {
        return "http://localhost:" + port + "/faculty";
    }

    @Test
    void shouldCreateFaculty() {
        Faculty faculty = new Faculty(0, "Gryffindor", "red");

        ResponseEntity<Long> response = restTemplate.postForEntity(getBaseUrl(), faculty, Long.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody()).isPositive();
    }

    @Test
    void shouldGetFacultyById() {
        Faculty saved = facultyRepository.save(new Faculty(0, "Slytherin", "green"));

        ResponseEntity<Faculty> response = restTemplate.getForEntity(
                getBaseUrl() + "/" + saved.getId(),
                Faculty.class
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getName()).isEqualTo("Slytherin");
        assertThat(response.getBody().getColor()).isEqualTo("green");
    }

    @Test
    void shouldReturnNotFoundWhenFacultyDoesNotExist() {
        ResponseEntity<String> response = restTemplate.getForEntity(
                getBaseUrl() + "/999999",
                String.class
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }

    @Test
    void shouldEditFaculty() {
        Faculty saved = facultyRepository.save(new Faculty(0, "Hufflepuff", "yellow"));
        Faculty updated = new Faculty(saved.getId(), "Hufflepuff House", "gold");

        ResponseEntity<Faculty> response = restTemplate.exchange(
                getBaseUrl(),
                HttpMethod.PUT,
                new HttpEntity<>(updated),
                Faculty.class
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getName()).isEqualTo("Hufflepuff House");
        assertThat(response.getBody().getColor()).isEqualTo("gold");
    }

    @Test
    void shouldDeleteFaculty() {
        Faculty saved = facultyRepository.save(new Faculty(0, "TempFaculty", "gray"));

        ResponseEntity<Void> response = restTemplate.exchange(
                getBaseUrl() + "/" + saved.getId(),
                HttpMethod.DELETE,
                null,
                Void.class
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);
        assertThat(facultyRepository.existsById(saved.getId())).isFalse();
    }

    @Test
    void shouldFindFacultiesByColor() {
        facultyRepository.save(new Faculty(0, "Durmstrang", "crimson"));

        ResponseEntity<Collection> response = restTemplate.getForEntity(
                getBaseUrl() + "?color=crimson",
                Collection.class
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody()).isNotEmpty();
    }

    @Test
    void shouldSearchFacultiesByNameOrColor() {
        facultyRepository.save(new Faculty(0, "Beauxbatons", "silver"));

        ResponseEntity<Collection> response = restTemplate.getForEntity(
                getBaseUrl() + "/search?query=beaux",
                Collection.class
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody()).isNotEmpty();
    }

    @Test
    void shouldGetFacultyStudents() {
        Faculty faculty = facultyRepository.save(new Faculty(0, "Order", "white"));
        Student student = new Student(0, "Sirius Black", 35);
        student.setFaculty(faculty);
        studentRepository.save(student);

        ResponseEntity<Collection> response = restTemplate.getForEntity(
                getBaseUrl() + "/" + faculty.getId() + "/students",
                Collection.class
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody()).isNotEmpty();
    }
}