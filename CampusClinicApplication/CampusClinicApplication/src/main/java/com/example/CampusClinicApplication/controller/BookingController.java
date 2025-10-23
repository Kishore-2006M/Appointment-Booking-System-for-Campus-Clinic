package com.example.CampusClinicApplication.controller;

import com.example.CampusClinicApplication.model.Appointment;
import com.example.CampusClinicApplication.model.Doctor;
import com.example.CampusClinicApplication.model.User;
import com.example.CampusClinicApplication.repository.DoctorRepository;
import com.example.CampusClinicApplication.repository.UserRepository;
import com.example.CampusClinicApplication.service.AppointmentService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalTime;

@Controller
public class BookingController {

    private final UserRepository userRepo;
    private final DoctorRepository doctorRepo;
    private final AppointmentService apptService;

    public BookingController(UserRepository userRepo, DoctorRepository doctorRepo, AppointmentService apptService) {
        this.userRepo = userRepo;
        this.doctorRepo = doctorRepo;
        this.apptService = apptService;
    }

    @GetMapping("/book")
    public String showBookForm(Model model) {
        model.addAttribute("appointment", new Appointment());
        model.addAttribute("users", userRepo.findAll());
        model.addAttribute("doctors", doctorRepo.findAll());
        return "book_appointments";
    }

    @PostMapping("/book")
    public String book(
            @RequestParam Long userId,
            @RequestParam Long doctorId,
            @RequestParam LocalDate appointmentDate,
            @RequestParam LocalTime appointmentTime,
            @RequestParam(required = false) String reason) {

        try {
            User u = new User();
            u.setUserId(userId);
            Doctor d = new Doctor();
            d.setDoctorId(doctorId);

            Appointment a = new Appointment();
            a.setUser(u);
            a.setDoctor(d);
            a.setAppointmentDate(appointmentDate);
            a.setAppointmentTime(appointmentTime);
            a.setReason(reason);
            apptService.bookAppointment(a);
            return "redirect:/appointments";
        } catch (Exception e) {
            return "redirect:/book?error=" + e.getMessage();
        }
    }
}