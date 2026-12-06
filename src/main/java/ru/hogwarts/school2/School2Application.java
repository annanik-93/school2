package ru.hogwarts.school2;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class School2Application {

    public static void main(String[] args) {
        SpringApplication.run(School2Application.class, args);
    }

}


/*
Swagger:
http://localhost:8080/swagger-ui/index.html#/
Postman:
http://localhost:8080/student
 */
/*
Проверка Swagger:  http://localhost:8080/swagger-ui/index.html
Проверка Postman:
POST http://localhost:8080/student/1/avatar
GET http://localhost:8080/student/1/avatar/from-file
GET http://localhost:8080/student/1/avatar/from-db


 */