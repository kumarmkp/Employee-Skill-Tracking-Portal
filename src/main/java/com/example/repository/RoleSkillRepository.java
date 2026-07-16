package com.example.repository;

import com.example.entity.RoleSkill;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RoleSkillRepository 
        extends JpaRepository<RoleSkill, Long> {

    List<RoleSkill> findByRole(String role);

}