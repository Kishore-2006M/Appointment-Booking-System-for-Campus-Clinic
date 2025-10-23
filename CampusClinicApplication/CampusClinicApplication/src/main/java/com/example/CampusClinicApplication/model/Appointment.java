package com.example.CampusClinicApplication.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.time.LocalDate;
import java.time.LocalTime;

@Entity
@Getter
@Setter
@Table(name = "appointments",
        uniqueConstraints = @UniqueConstraint(
                name = "uq_appt_doctor_slot",
                columnNames = {"doctor_id","appointment_date","appointment_time"}))
public class Appointment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long appointmentId;

    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne
    @JoinColumn(name = "doctor_id", nullable = false)
    private Doctor doctor;

    @Column(name = "appointment_date", nullable = false)
    private LocalDate appointmentDate;

    @Column(name = "appointment_time", nullable = false)
    private LocalTime appointmentTime;

    private String status; // Scheduled / Completed / Cancelled
    private String reason;

    @PrePersist
    public void prePersist() {
        if (this.status == null) {
            this.status = "Scheduled";
        }
    }
}
