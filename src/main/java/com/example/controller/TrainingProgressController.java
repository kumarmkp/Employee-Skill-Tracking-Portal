
package com.example.controller;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import com.example.entity.Employee;
import com.example.entity.Skill;
import com.example.entity.TrainingProgress;

import com.example.repository.EmployeeRepository;
import com.example.repository.SkillRepository;
import com.example.repository.TrainingProgressRepository;

import com.example.service.EmailService;

@RestController
@RequestMapping("/training-progress")
@CrossOrigin(origins = "http://localhost:3000")
public class TrainingProgressController {

    @Autowired
    private TrainingProgressRepository repository;

    @Autowired
    private EmployeeRepository employeeRepository;

    @Autowired
    private SkillRepository skillRepository;

    @Autowired
    private EmailService emailService;

    @PostMapping("/start")
    public TrainingProgress startTraining(
            @RequestBody TrainingProgress progress) {

        TrainingProgress existing = repository
                .findByEmployeeIdAndSkillName(
                        progress.getEmployeeId(),
                        progress.getSkillName())
                .orElse(null);

        if (existing != null) {
            return existing;
        }

        progress.setProgress(0);
        progress.setStatus("Not Started");

        return repository.save(progress);
    }

    @PostMapping("/update")
    public TrainingProgress updateProgress(
            @RequestBody TrainingProgress progress) {

        TrainingProgress existing = repository
                .findByEmployeeIdAndSkillName(
                        progress.getEmployeeId(),
                        progress.getSkillName())
                .orElse(null);

        boolean isNew = (existing == null);

        if (isNew) {

            existing = new TrainingProgress();
            existing.setEmployeeId(progress.getEmployeeId());
            existing.setSkillName(progress.getSkillName());
        }

        Integer previousProgress = isNew
                ? null
                : existing.getProgress();

        existing.setProgress(progress.getProgress());

        if (progress.getProgress() >= 100) {

            existing.setStatus("Completed");

            System.out.println("========== TRAINING COMPLETED ==========");
            System.out.println("Employee ID : " + progress.getEmployeeId());
            System.out.println("Skill Name  : " + progress.getSkillName());

            Employee employee = employeeRepository
                    .findById(progress.getEmployeeId())
                    .orElse(null);

            if (employee == null) {

                System.out.println("Employee NOT FOUND");

            } else {

                System.out.println("Employee Found : " + employee.getName());

                if (employee.getSkills() == null) {
                    employee.setSkills(new ArrayList<>());
                }

                System.out.println("Current Skills Count : "
                        + employee.getSkills().size());

                Skill completedSkill = skillRepository.findAll()
                        .stream()
                        .filter(s -> s.getSkillName()
                                .equalsIgnoreCase(progress.getSkillName()))
                        .findFirst()
                        .orElse(null);

                if (completedSkill == null) {

                    System.out.println("Skill NOT FOUND in skill table");

                } else {

                    System.out.println("Skill Found : "
                            + completedSkill.getSkillName());

                    boolean exists = employee.getSkills()
                            .stream()
                            .anyMatch(s -> s.getId()
                                    .equals(completedSkill.getId()));

                    if (!exists) {

                        employee.getSkills().add(completedSkill);

                        employeeRepository.saveAndFlush(employee);

                        System.out.println("Skill Added Successfully");

                    } else {

                        System.out.println("Employee Already Has Skill");
                    }

                    Employee verify = employeeRepository
                            .findById(employee.getId())
                            .orElse(null);

                    if (verify != null) {
                        System.out.println("Skills After Save : "
                                + verify.getSkills().size());
                    }
                }
            }

        } else if (progress.getProgress() > 0) {

            existing.setStatus("In Progress");

        } else {

            existing.setStatus("Not Started");
        }

        // Save training progress first
        TrainingProgress savedProgress = repository.save(existing);

        // Send email only when progress actually changes
        boolean progressChanged = !Objects.equals(
                previousProgress,
                savedProgress.getProgress());

        if (progressChanged) {

            Employee employee = employeeRepository
                    .findById(savedProgress.getEmployeeId())
                    .orElse(null);

            if (employee != null
                    && employee.getEmail() != null
                    && !employee.getEmail().isBlank()) {

                String subject = savedProgress.getProgress() >= 100
                        ? "Training Completed - Employee Portal"
                        : "Training Progress Update - Employee Portal";

                String message = "Hello "
                        + employee.getName() + ",\n\n"
                        + "Your training progress has been updated successfully.\n\n"
                        + "Training Skill: "
                        + savedProgress.getSkillName() + "\n"
                        + "Progress: "
                        + savedProgress.getProgress() + "%\n"
                        + "Status: "
                        + savedProgress.getStatus() + "\n\n"
                        + (savedProgress.getProgress() >= 100
                            ? "Congratulations! You have successfully completed your training.\n\n"
                            : "Keep learning and improving your skills!\n\n")
                        + "Regards,\nAdmin Team";

                try {

                    emailService.sendEmail(
                            employee.getEmail(),
                            subject,
                            message
                    );

                    System.out.println(
                            "Training notification email sent successfully.");

                } catch (Exception e) {

                    System.err.println(
                            "Training email sending failed: "
                                    + e.getMessage());
                }
            }
        }

        return savedProgress;
    }

    @GetMapping("/{employeeId}/{skillName}")
    public TrainingProgress getProgress(
            @PathVariable Long employeeId,
            @PathVariable String skillName) {

        return repository
                .findByEmployeeIdAndSkillName(employeeId, skillName)
                .orElse(null);
    }

    @GetMapping
    public List<Map<String, Object>> getAllProgress() {

        List<TrainingProgress> list = repository.findAll();

        List<Map<String, Object>> result = new ArrayList<>();

        for (TrainingProgress tp : list) {

            Map<String, Object> row = new HashMap<>();

            row.put("id", tp.getId());
            row.put("employeeId", tp.getEmployeeId());
            row.put("skillName", tp.getSkillName());
            row.put("progress", tp.getProgress());
            row.put("status", tp.getStatus());

            Employee emp = employeeRepository
                    .findById(tp.getEmployeeId())
                    .orElse(null);

            if (emp != null) {
                row.put("employeeName", emp.getName());
            } else {
                row.put("employeeName", "Unknown");
            }

            result.add(row);
        }

        return result;
    }
}
