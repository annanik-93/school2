package ru.hogwarts.school2.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import ru.hogwarts.school2.model.Student;

import java.util.Collection;
import java.util.List;

public interface StudentRepository extends JpaRepository<Student, Long> {

    Collection<Student> findByAge(int age);

    Collection<Student> findByNameIgnoreCase(String name);

    Collection<Student> findByAgeAndNameIgnoreCase(int age, String name);

    Collection<Student> findByAgeBetween(int min, int max);

    /// !критерий
    @Query(value = "SELECT COUNT(*) FROM student", nativeQuery = true)
    long getTotalStudentsCount();

    @Query(value = "SELECT AVG(age) FROM student", nativeQuery = true)
    Double getAverageStudentsAge();

    @Query(value = "SELECT * FROM student ORDER BY id DESC LIMIT 5", nativeQuery = true)
    List<Student> getLastFiveStudents();
}