package com.crimpit.api_gateway.repository;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import org.springframework.stereotype.Repository;

import com.crimpit.api_gateway.entity.User;

@Repository
public interface UserRepository extends JpaRepository<User, String>{
    List<User> findByEmail(String email);
    User findByUsername(String username);
}
