package com.scoolfy.api.registry.persistence.repository;

import com.scoolfy.api.registry.persistence.entity.Student;
import com.scoolfy.api.registry.persistence.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface StudentRepository extends JpaRepository<Student, Integer> {
    Optional<Student> findByIdUser(User user);

    @Query("""
            SELECT s FROM Student s
            JOIN s.idUser u
            WHERE :search IS NULL
               OR LOWER(CONCAT(COALESCE(u.firstName,''), ' ',
                               COALESCE(u.secondName,''), ' ',
                               COALESCE(u.firstLastName,''), ' ',
                               COALESCE(u.secondLastName,''))) LIKE LOWER(CONCAT('%', :search, '%'))
               OR LOWER(u.identification) LIKE LOWER(CONCAT('%', :search, '%'))
               OR LOWER(u.email)          LIKE LOWER(CONCAT('%', :search, '%'))
            """)
    Page<Student> search(@Param("search") String search, Pageable pageable);
}
