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
//покрывает все 7 эндпоинтов StudentController (создание, получение по ID, негативный кейс 404, обновление,
//удаление, фильтрация по возрасту/имени, поиск between и получение факультета студента).
class StudentControllerTest {

    @LocalServerPort
    private int port;

    @Autowired
    private TestRestTemplate restTemplate;

    @Autowired
    private StudentRepository studentRepository;

    @Autowired
    private FacultyRepository facultyRepository;

    private String getBaseUrl() {
        return "http://localhost:" + port + "/student";
    }

    @Test
    void shouldCreateStudent() {
        Student student = new Student(0, "Harry Potter", 11);

        ResponseEntity<Long> response = restTemplate.postForEntity(getBaseUrl(), student, Long.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody()).isPositive();
    }

    @Test
    void shouldGetStudentById() {
        Student saved = studentRepository.save(new Student(0, "Hermione Granger", 12));

        ResponseEntity<Student> response = restTemplate.getForEntity(
                getBaseUrl() + "/" + saved.getId(),
                Student.class
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getName()).isEqualTo("Hermione Granger");
        assertThat(response.getBody().getAge()).isEqualTo(12);
    }

    @Test
    void shouldReturnNotFoundWhenStudentDoesNotExist() {
        ResponseEntity<String> response = restTemplate.getForEntity(
                getBaseUrl() + "/999999",
                String.class
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }

    @Test
    void shouldEditStudent() {
        Student saved = studentRepository.save(new Student(0, "Ron Weasley", 11));
        Student updated = new Student(saved.getId(), "Ronald Weasley", 14);

        ResponseEntity<Student> response = restTemplate.exchange(
                getBaseUrl(),
                HttpMethod.PUT,
                new HttpEntity<>(updated),
                Student.class
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getName()).isEqualTo("Ronald Weasley");
        assertThat(response.getBody().getAge()).isEqualTo(14);
    }

    @Test
    void shouldDeleteStudent() {
        Student saved = studentRepository.save(new Student(0, "Draco Malfoy", 12));

        ResponseEntity<Void> response = restTemplate.exchange(
                getBaseUrl() + "/" + saved.getId(),
                HttpMethod.DELETE,
                null,
                Void.class
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);
        assertThat(studentRepository.existsById(saved.getId())).isFalse();
    }

    @Test
    void shouldFindStudentsByAge() {
        studentRepository.save(new Student(0, "Neville Longbottom", 15));

        ResponseEntity<Collection> response = restTemplate.getForEntity(
                getBaseUrl() + "?age=15",
                Collection.class
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody()).isNotEmpty();
    }

    @Test
    void shouldFindStudentsByAgeBetween() {
        studentRepository.save(new Student(0, "Luna Lovegood", 16));

        ResponseEntity<Collection> response = restTemplate.getForEntity(
                getBaseUrl() + "/between?min=15&max=17",
                Collection.class
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody()).isNotEmpty();
    }

    @Test
    void shouldGetStudentFaculty() {
        Faculty faculty = facultyRepository.save(new Faculty(0, "Ravenclaw", "blue"));
        Student student = new Student(0, "Cho Chang", 15);
        student.setFaculty(faculty);
        Student savedStudent = studentRepository.save(student);

        ResponseEntity<Faculty> response = restTemplate.getForEntity(
                getBaseUrl() + "/" + savedStudent.getId() + "/faculty",
                Faculty.class
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getName()).isEqualTo("Ravenclaw");
    }
}