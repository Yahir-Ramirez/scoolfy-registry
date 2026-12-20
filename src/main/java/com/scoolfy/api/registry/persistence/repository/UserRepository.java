package com.scoolfy.api.registry.persistence.repository;

import com.scoolfy.api.registry.persistence.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.lang.NonNull;
import org.springframework.transaction.annotation.Transactional;

public interface UserRepository extends JpaRepository<User, Integer> {
    User findByIdentification(String identification);

    Optional<User> findByUsername(String username);

    @Transactional
    @Modifying
    @Query("update User u set u.username = ?1 where u.id = ?2")
    int updateUserName(String username, @NonNull Integer id);
}