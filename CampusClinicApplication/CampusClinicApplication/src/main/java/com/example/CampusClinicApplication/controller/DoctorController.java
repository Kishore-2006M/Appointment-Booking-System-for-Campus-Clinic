package com.example.CampusClinicApplication.controller;

import com.example.CampusClinicApplication.model.Doctor;
import com.example.CampusClinicApplication.repository.DoctorRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import java.time.LocalTime;

@Controller
@RequestMapping("/doctors")
public class DoctorController {

    private final DoctorRepository repo;

    public DoctorController(DoctorRepository repo) { this.repo = repo; }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("doctors", repo.findAll());
        return "doctors";
    }

    @GetMapping("/edit/{id}")
    public String edit(@PathVariable Long id, Model model) {
        Doctor d = repo.findById(id).orElseThrow(() -> new IllegalArgumentException("Doctor not found"));
        model.addAttribute("doctor", d);
        return "edit_doctor";
    }

    @PostMapping("/update/{id}")
    public String update(@PathVariable Long id, @ModelAttribute Doctor updated) {
        Doctor d = repo.findById(id).orElseThrow(() -> new IllegalArgumentException("Doctor not found"));
        d.setName(updated.getName());
        d.setSpecialization(updated.getSpecialization());
        d.setContactNo(updated.getContactNo());
        d.setAvailableFrom(updated.getAvailableFrom());
        d.setAvailableTo(updated.getAvailableTo());
        repo.save(d);
        return "redirect:/doctors";
    }

    @PostMapping("/add")
    public String add(@RequestParam String name, @RequestParam String specialization, 
                     @RequestParam String contactNo, @RequestParam LocalTime availableFrom, 
                     @RequestParam LocalTime availableTo) {
        Doctor doctor = new Doctor();
        doctor.setName(name);
        doctor.setSpecialization(specialization);
        doctor.setContactNo(contactNo);
        doctor.setAvailableFrom(availableFrom);
        doctor.setAvailableTo(availableTo);
        repo.save(doctor);
        return "redirect:/doctors";
    }

    @PostMapping("/delete/{id}")
    public String delete(@PathVariable Long id) {
        try {
            repo.deleteById(id);
        } catch (Exception e) {
            return "redirect:/doctors?error=Cannot delete doctor - doctor has existing appointments";
        }
        return "redirect:/doctors";
    }
}
