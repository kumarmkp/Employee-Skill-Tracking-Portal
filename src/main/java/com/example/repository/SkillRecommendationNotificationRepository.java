
package com.example.repository;

import com.example.entity.SkillRecommendationNotification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SkillRecommendationNotificationRepository
        extends JpaRepository<SkillRecommendationNotification, Long> {

    boolean existsByEmployeeIdAndSkillId(Long employeeId, Long skillId);

    void deleteByEmployeeId(Long employeeId);
}
