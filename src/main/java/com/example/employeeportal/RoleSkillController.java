package com.example.employeeportal;

import com.example.entity.RoleSkill;
import com.example.repository.RoleSkillRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@CrossOrigin(origins = "http://localhost:3000")
@RestController
@RequestMapping("/role-skills")
public class RoleSkillController {


    @Autowired
    private RoleSkillRepository roleSkillRepository;


    // Get all role skills
    @GetMapping
    public List<RoleSkill> getAllRoleSkills() {
        return roleSkillRepository.findAll();
    }


    // Add role skill
    @PostMapping
    public RoleSkill addRoleSkill(@RequestBody RoleSkill roleSkill) {
        return roleSkillRepository.save(roleSkill);
    }


    // Get skills by role
    @GetMapping("/{role}")
    public List<RoleSkill> getSkillsByRole(
            @PathVariable String role) {

        return roleSkillRepository.findByRole(role);
    }


    // Delete role skill
    @DeleteMapping("/{id}")
    public String deleteRoleSkill(
            @PathVariable Long id) {

        roleSkillRepository.deleteById(id);

        return "Role skill deleted successfully";
    }
}