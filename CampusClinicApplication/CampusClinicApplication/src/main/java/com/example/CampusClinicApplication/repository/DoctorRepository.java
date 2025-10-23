package com.example.CampusClinicApplication.repository;

import com.example.CampusClinicApplication.model.Doctor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DoctorRepository extends JpaRepository<Doctor, Long> {
    // Optional: find doctors by specialization
    List<Doctor> findBySpecialization(String specialization);
}
