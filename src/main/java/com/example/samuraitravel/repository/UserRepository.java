package com.example.samuraitravel.repository;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.example.samuraitravel.entity.User;

public interface UserRepository extends JpaRepository<User, Integer> {	
    public User findByEmail(String email);
    Page<User> findByEmailLike(String emailKeyword, Pageable pageable);

    public User findByName(String name);
    
    Optional<User> findByResetToken(String resetToken);
    
    
}



