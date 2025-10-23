package com.example.CampusClinicApplication.controller;

import com.example.CampusClinicApplication.model.Appointment;
import com.example.CampusClinicApplication.model.Doctor;
import com.example.CampusClinicApplication.model.User;
import com.example.CampusClinicApplication.repository.AppointmentRepository;
import com.example.CampusClinicApplication.repository.DoctorRepository;
import com.example.CampusClinicApplication.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Optional;

@Controller
@RequestMapping("/appointments")
public class AppointmentController {

    @Autowired private AppointmentRepository appointmentRepository;
    @Autowired private DoctorRepository doctorRepository;
    @Autowired private UserRepository userRepository;

    @GetMapping
    public String viewAppointments(Model model) {
        model.addAttribute("appointments", appointmentRepository.findAll());
        return "user_appointments";
    }

    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable Long id, Model model) {
        Optional<Appointment> appointment = appointmentRepository.findById(id);
        if (appointment.isPresent()) {
            model.addAttribute("appointment", appointment.get());
            model.addAttribute("doctors", doctorRepository.findAll());
            model.addAttribute("users", userRepository.findAll());
            return "update_appointment";
        }
        return "redirect:/appointments";
    }

    @PostMapping("/update/{id}")
    public String updateAppointment(
            @PathVariable Long id,
            @RequestParam Long doctorId,
            @RequestParam Long userId,
            @RequestParam LocalDate appointmentDate,
            @RequestParam LocalTime appointmentTime,
            @RequestParam(required = false) String reason) {

        Appointment appt = appointmentRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Appointment not found"));
        Doctor doctor = doctorRepository.findById(doctorId)
                .orElseThrow(() -> new IllegalArgumentException("Doctor not found"));
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        appt.setDoctor(doctor);
        appt.setUser(user);
        appt.setAppointmentDate(appointmentDate);
        appt.setAppointmentTime(appointmentTime);
        appt.setReason(reason);
        appointmentRepository.save(appt);
        return "redirect:/appointments";
    }

    @PostMapping("/delete/{id}")
    public String deleteAppointment(@PathVariable Long id) {
        appointmentRepository.deleteById(id);
        return "redirect:/appointments";
    }

    @PostMapping("/delete")
    public String deleteByParam(@RequestParam Long id) {
        appointmentRepository.deleteById(id);
        return "redirect:/appointments";
    }

    @PostMapping("/cancel/{id}")
    public String cancelAppointment(@PathVariable Long id) {
        Optional<Appointment> appointment = appointmentRepository.findById(id);
        if (appointment.isPresent()) {
            Appointment appt = appointment.get();
            appt.setStatus("Cancelled");
            appointmentRepository.save(appt);
        }
        return "redirect:/appointments";
    }

    @PostMapping("/updateStatus")
    public String updateStatus(@RequestParam Long id, @RequestParam String status) {
        Appointment appt = appointmentRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Appointment not found"));
        appt.setStatus(status);
        appointmentRepository.save(appt);
        return "redirect:/appointments";
    }
}