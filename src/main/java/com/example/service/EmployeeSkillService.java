
package com.example.service;

import com.example.entity.Employee;
import com.example.entity.RoleSkill;
import com.example.entity.Skill;
import com.example.entity.SkillRecommendationNotification;

import com.example.repository.EmployeeRepository;
import com.example.repository.RoleSkillRepository;
import com.example.repository.SkillRecommendationNotificationRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class EmployeeSkillService {

    @Autowired
    private EmployeeRepository employeeRepository;

    @Autowired
    private RoleSkillRepository roleSkillRepository;

    @Autowired
    private SkillRecommendationNotificationRepository notificationRepository;

    @Autowired
    private EmailService emailService;

    public Map<String, Object> recommendSkills(Long employeeId) {

        Employee employee = employeeRepository.findById(employeeId)
                .orElseThrow(() -> new RuntimeException("Employee not found"));

        List<RoleSkill> roleSkills =
                roleSkillRepository.findByRole(employee.getRole());

        List<Skill> employeeSkills = employee.getSkills();

        Set<Long> employeeSkillIds = employeeSkills.stream()
                .map(Skill::getId)
                .collect(Collectors.toSet());

        List<Skill> missingSkillEntities = roleSkills.stream()
                .map(RoleSkill::getSkill)
                .filter(skill -> !employeeSkillIds.contains(skill.getId()))
                .collect(Collectors.toList());

        List<String> missingSkills = missingSkillEntities.stream()
                .map(Skill::getSkillName)
                .collect(Collectors.toList());

        List<String> existingSkills = employeeSkills.stream()
                .map(Skill::getSkillName)
                .collect(Collectors.toList());

        // Find recommendations that have not been emailed before
        List<Skill> newRecommendations = missingSkillEntities.stream()
                .filter(skill -> !notificationRepository
                        .existsByEmployeeIdAndSkillId(
                                employee.getId(),
                                skill.getId()))
                .collect(Collectors.toList());

        // Send one email containing all new recommendations
        if (!newRecommendations.isEmpty()
                && employee.getEmail() != null
                && !employee.getEmail().isBlank()) {

            String subject = "New Skill Recommendations - Employee Portal";

            StringBuilder message = new StringBuilder();

            message.append("Hello ")
                    .append(employee.getName())
                    .append(",\n\n");

            message.append("The following new skills are recommended ")
                    .append("for your role: ")
                    .append(employee.getRole())
                    .append(".\n\n");

            message.append("Recommended Skills:\n");

            for (Skill skill : newRecommendations) {
                message.append("- ")
                        .append(skill.getSkillName())
                        .append("\n");
            }

            message.append("\nPlease update your skills and work ")
                    .append("towards improving your knowledge.\n\n");

            message.append("Regards,\nAdmin Team");

            // Send the email
            emailService.sendEmail(
                    employee.getEmail(),
                    subject,
                    message.toString()
            );

            // Record notifications only after successful email sending
            for (Skill skill : newRecommendations) {

                SkillRecommendationNotification notification =
                        new SkillRecommendationNotification();

                notification.setEmployeeId(employee.getId());
                notification.setSkillId(skill.getId());
                notification.setNotifiedAt(LocalDateTime.now());

                notificationRepository.save(notification);
            }
        }

        Map<String, Object> response = new HashMap<>();

        response.put("employeeId", employee.getId());
        response.put("employeeName", employee.getName());
        response.put("role", employee.getRole());
        response.put("employeeSkills", existingSkills);
        response.put("missingSkills", missingSkills);

        return response;
    }
}
