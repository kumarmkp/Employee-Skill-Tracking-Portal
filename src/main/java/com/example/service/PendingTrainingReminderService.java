
package com.example.service;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import com.example.entity.Employee;
import com.example.entity.TrainingProgress;
import com.example.repository.EmployeeRepository;
import com.example.repository.TrainingProgressRepository;

@Service
public class PendingTrainingReminderService {

    @Autowired
    private TrainingProgressRepository trainingRepository;

    @Autowired
    private EmployeeRepository employeeRepository;

    @Autowired
    private EmailService emailService;

    // Runs every day at 9:00 AM Indian Standard Time
    @Scheduled(cron = "0 0 9 * * *", zone = "Asia/Kolkata")
    public void sendPendingTrainingReminders() {

        System.out.println("Checking pending training activities...");

        List<TrainingProgress> pendingTrainings =
                trainingRepository.findByStatusIn(
                        Arrays.asList("Not Started", "In Progress")
                );

        Map<Long, List<TrainingProgress>> employeeTrainings =
                pendingTrainings.stream()
                        .collect(Collectors.groupingBy(
                                TrainingProgress::getEmployeeId
                        ));

        for (Map.Entry<Long, List<TrainingProgress>> entry
                : employeeTrainings.entrySet()) {

            Employee employee = employeeRepository
                    .findById(entry.getKey())
                    .orElse(null);

            if (employee == null
                    || employee.getEmail() == null
                    || employee.getEmail().trim().isEmpty()) {
                continue;
            }

            StringBuilder message = new StringBuilder();

            message.append("Hello ")
                    .append(employee.getName())
                    .append(",\n\n");

            message.append("This is a reminder about your pending training activities.\n\n");

            for (TrainingProgress training : entry.getValue()) {

                message.append("Skill: ")
                        .append(training.getSkillName())
                        .append("\nProgress: ")
                        .append(training.getProgress())
                        .append("%\nStatus: ")
                        .append(training.getStatus())
                        .append("\n\n");
            }

            message.append("Please continue your training and complete the pending activities.\n\n");
            message.append("Regards,\nAdmin Team");

            try {

                emailService.sendEmail(
                        employee.getEmail(),
                        "Pending Training Reminder - Employee Portal",
                        message.toString()
                );

                System.out.println(
                        "Reminder email sent to: " + employee.getEmail()
                );

            } catch (Exception e) {

                System.out.println(
                        "Failed to send reminder to: " + employee.getEmail()
                );

                e.printStackTrace();
            }
        }

        System.out.println("Pending training reminder check completed.");
    }
}
