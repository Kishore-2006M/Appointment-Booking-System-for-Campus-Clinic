package com.example.CampusClinicApplication.repository;

import com.example.CampusClinicApplication.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    // Example custom query method (optional)
    User findByEmail(String email);
}
