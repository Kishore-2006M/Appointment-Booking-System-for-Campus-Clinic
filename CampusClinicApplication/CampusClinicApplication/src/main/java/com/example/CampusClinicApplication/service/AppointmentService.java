package com.example.CampusClinicApplication.service;

import com.example.CampusClinicApplication.model.Appointment;
import com.example.CampusClinicApplication.model.Doctor;
import com.example.CampusClinicApplication.model.User;
import com.example.CampusClinicApplication.repository.AppointmentRepository;
import com.example.CampusClinicApplication.repository.DoctorRepository;
import com.example.CampusClinicApplication.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

@Service
public class AppointmentService {

    private final AppointmentRepository repo;
    private final DoctorRepository doctorRepo;
    private final UserRepository userRepo;

    public AppointmentService(
            AppointmentRepository repo,
            DoctorRepository doctorRepo,
            UserRepository userRepo) {
        this.repo = repo;
        this.doctorRepo = doctorRepo;
        this.userRepo = userRepo;
    }

    // ===== Validation helpers =====
    private void validateWindow(Doctor d, LocalDate date, LocalTime time) {
        if (date == null || time == null) {
            throw new IllegalArgumentException("Date/time required");
        }
        if (date.isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("Cannot book a past date");
        }
        if (d.getAvailableFrom() != null && time.isBefore(d.getAvailableFrom())) {
            throw new IllegalArgumentException("Time outside doctor availability (before start)");
        }
        if (d.getAvailableTo() != null && time.isAfter(d.getAvailableTo())) {
            throw new IllegalArgumentException("Time outside doctor availability (after end)");
        }
    }

    private void validateStatusTransition(String current, String next) {
        if (next == null) return;
        if (current == null || "Scheduled".equals(current)) {
            if (!("Scheduled".equals(next) || "Completed".equals(next) || "Cancelled".equals(next))) {
                throw new IllegalArgumentException("Invalid status");
            }
            return;
        }
        if ("Completed".equals(current) && !"Completed".equals(next)) {
            throw new IllegalStateException("Completed appointments cannot change status");
        }
        if ("Cancelled".equals(current) && !"Cancelled".equals(next)) {
            throw new IllegalStateException("Cancelled appointments cannot change status");
        }
    }

    // ===== Commands =====
    @Transactional
    public Appointment bookAppointment(Appointment appointment) {
        if (appointment.getDoctor() == null || appointment.getDoctor().getDoctorId() == null) {
            throw new IllegalArgumentException("Doctor is required");
        }
        if (appointment.getUser() == null || appointment.getUser().getUserId() == null) {
            throw new IllegalArgumentException("User is required");
        }

        Doctor doctor = doctorRepo.findById(appointment.getDoctor().getDoctorId())
                .orElseThrow(() -> new IllegalArgumentException("Doctor not found"));
        User user = userRepo.findById(appointment.getUser().getUserId())
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        validateWindow(doctor, appointment.getAppointmentDate(), appointment.getAppointmentTime());

        boolean clash = repo.existsByDoctorDoctorIdAndAppointmentDateAndAppointmentTime(
                doctor.getDoctorId(), appointment.getAppointmentDate(), appointment.getAppointmentTime());
        if (clash) {
            throw new IllegalStateException("Time slot already booked");
        }

        if (appointment.getStatus() == null || appointment.getStatus().isBlank()) {
            appointment.setStatus("Scheduled");
        } else {
            validateStatusTransition(null, appointment.getStatus());
        }

        appointment.setDoctor(doctor);
        appointment.setUser(user);
        return repo.save(appointment);
    }

    @Transactional
    public Appointment updateAppointment(Long id, Appointment updated) {
        Appointment appt = repo.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Appointment not found"));

        if (updated.getDoctor() == null || updated.getDoctor().getDoctorId() == null) {
            throw new IllegalArgumentException("Doctor is required");
        }
        if (updated.getUser() == null || updated.getUser().getUserId() == null) {
            throw new IllegalArgumentException("User is required");
        }

        Doctor doctor = doctorRepo.findById(updated.getDoctor().getDoctorId())
                .orElseThrow(() -> new IllegalArgumentException("Doctor not found"));
        User user = userRepo.findById(updated.getUser().getUserId())
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        validateWindow(doctor, updated.getAppointmentDate(), updated.getAppointmentTime());

        boolean clash = repo.existsByDoctorDoctorIdAndAppointmentDateAndAppointmentTime(
                doctor.getDoctorId(), updated.getAppointmentDate(), updated.getAppointmentTime());

        boolean sameSlot =
                doctor.getDoctorId().equals(appt.getDoctor().getDoctorId())
                        && updated.getAppointmentDate() != null
                        && updated.getAppointmentTime() != null
                        && updated.getAppointmentDate().equals(appt.getAppointmentDate())
                        && updated.getAppointmentTime().equals(appt.getAppointmentTime());

        if (clash && !sameSlot) {
            throw new IllegalStateException("Time slot already booked");
        }

        if (updated.getStatus() != null && !updated.getStatus().isBlank()) {
            validateStatusTransition(appt.getStatus(), updated.getStatus());
            appt.setStatus(updated.getStatus());
        }

        appt.setDoctor(doctor);
        appt.setUser(user);
        appt.setAppointmentDate(updated.getAppointmentDate());
        appt.setAppointmentTime(updated.getAppointmentTime());
        appt.setReason(updated.getReason());
        return repo.save(appt);
    }

    @Transactional
    public void cancelAppointment(Long id) {
        Appointment appt = repo.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Appointment not found"));
        validateStatusTransition(appt.getStatus(), "Cancelled");
        appt.setStatus("Cancelled");
        repo.save(appt);
    }

    @Transactional
    public void deleteAppointment(Long id) {
        repo.deleteById(id);
    }

    @Transactional
    public void updateStatus(Long id, String status) {
        Appointment appt = repo.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Appointment not found"));
        validateStatusTransition(appt.getStatus(), status);
        appt.setStatus(status);
        repo.save(appt);
    }

    // ===== Queries =====
    @Transactional(readOnly = true)
    public List<Appointment> getAllAppointments() {
        return repo.findAll();
    }

    @Transactional(readOnly = true)
    public List<Appointment> getAppointmentsForUser(Long userId) {
        return repo.findByUserUserId(userId);
    }

    @Transactional(readOnly = true)
    public List<Appointment> getAppointmentsForDoctor(Long doctorId) {
        return repo.findByDoctorDoctorId(doctorId);
    }

    @Transactional(readOnly = true)
    public Optional<Appointment> getAppointmentById(Long id) {
        return repo.findById(id);
    }
}
