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
1.	GET http://localhost:8080/student/count — вернёт общее число студентов.
2.	GET http://localhost:8080/student/average-age — вернёт средний возраст (или 0.0, если таблица пустая).
3.	GET http://localhost:8080/student/last-five — вернёт до 5 последних добавленных студентов.
4.	GET http://localhost:8080/student/avatar?page=1&size=2 — вернёт первую страницу из 2 аватарок.

Проверка Postman:
POST http://localhost:8080/student/1/avatar
GET http://localhost:8080/student/1/avatar/from-file
GET http://localhost:8080/student/1/avatar/from-db
*/