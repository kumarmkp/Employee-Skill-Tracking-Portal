
package com.example.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.service.PendingTrainingReminderService;

@RestController
@RequestMapping("/reminders")
public class PendingTrainingReminderController {

    @Autowired
    private PendingTrainingReminderService reminderService;

    @PostMapping("/pending-training")
    public String sendPendingTrainingReminders() {

        reminderService.sendPendingTrainingReminders();

        return "Pending training reminder process completed.";
    }
}
