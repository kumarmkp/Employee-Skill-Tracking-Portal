
package com.example.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.entity.TrainingProgress;
import com.example.repository.TrainingProgressRepository;

@Service
public class TrainingProgressService {

    @Autowired
    private TrainingProgressRepository repository;

    // Save or Update Progress
    public TrainingProgress saveProgress(TrainingProgress progress) {
        return repository.save(progress);
    }

    // Get all progress
    public List<TrainingProgress> getAllProgress() {
        return repository.findAll();
    }

    // Get employee progress
    public List<TrainingProgress> getEmployeeProgress(Long employeeId) {
        return repository.findByEmployeeId(employeeId);
    }

    // Find progress by employee and skill
    public TrainingProgress getByEmployeeAndSkill(
            Long employeeId, String skillName) {

        return repository
                .findByEmployeeIdAndSkillName(employeeId, skillName)
                .orElse(null);
    }
}
