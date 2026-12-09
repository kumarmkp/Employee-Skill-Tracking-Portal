
package com.example.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.entity.TrainingProgress;

public interface TrainingProgressRepository
        extends JpaRepository<TrainingProgress, Long> {

    List<TrainingProgress> findByEmployeeId(Long employeeId);

    Optional<TrainingProgress> findByEmployeeIdAndSkillName(
            Long employeeId,
            String skillName
    );

    List<TrainingProgress> findByStatusIn(List<String> statuses);

    void deleteByEmployeeId(Long employeeId);
}
