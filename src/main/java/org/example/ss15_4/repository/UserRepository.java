package org.example.ss15_4.repository;

import org.example.ss15_4.model.LibraryUser;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<LibraryUser, String> {
    Optional<LibraryUser> findByUsername(String username);
}
