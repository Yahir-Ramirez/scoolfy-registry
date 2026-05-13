package com.scoolfy.api.registry.persistence.repository;

import com.scoolfy.api.registry.persistence.entity.Student;
import com.scoolfy.api.registry.persistence.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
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

    @Query("""
            SELECT s FROM Student s
            JOIN s.idUser u
            JOIN s.gradeGroup g
            WHERE (:search IS NULL
                   OR LOWER(CONCAT(COALESCE(u.firstName,''), ' ',
                                   COALESCE(u.secondName,''), ' ',
                                   COALESCE(u.firstLastName,''), ' ',
                                   COALESCE(u.secondLastName,''))) LIKE LOWER(CONCAT('%', :search, '%'))
                   OR LOWER(u.identification) LIKE LOWER(CONCAT('%', :search, '%'))
                   OR LOWER(u.email)          LIKE LOWER(CONCAT('%', :search, '%')))
              AND (:grades IS NULL OR g.gradeUnit IN :grades)
              AND (:groups IS NULL OR g.groupUnit IN :groups)
              AND (:active IS NULL OR u.active = :active)
            """)
    Page<Student> searchAdvanced(
            @Param("search") String search,
            @Param("grades") List<String> grades,
            @Param("groups") List<String> groups,
            @Param("active") Boolean active,
            Pageable pageable
    );
}
