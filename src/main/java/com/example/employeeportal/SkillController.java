package com.example.employeeportal;

import com.example.entity.Skill;
import com.example.repository.SkillRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@CrossOrigin(origins = "http://localhost:3000")
@RestController
@RequestMapping("/skills")
public class SkillController {

    @Autowired
    private SkillRepository skillRepository;

    @GetMapping
    public List<Skill> getAllSkills() {
        return skillRepository.findAll();
    }

    @PostMapping
    public Skill addSkill(@RequestBody Skill skill) {
        return skillRepository.save(skill);
    }

    @GetMapping("/{id}")
    public Skill getSkillById(@PathVariable Long id) {
        return skillRepository.findById(id).orElse(null);
    }

    @PutMapping("/{id}")
    public Skill updateSkill(@PathVariable Long id, @RequestBody Skill skill) {

        Skill existing = skillRepository.findById(id).orElse(null);

        if (existing != null) {
            existing.setSkillName(skill.getSkillName());
            existing.setCategory(skill.getCategory());
            existing.setDescription(skill.getDescription());
            return skillRepository.save(existing);
        }

        return null;
    }

    @DeleteMapping("/{id}")
    public String deleteSkill(@PathVariable Long id) {
        skillRepository.deleteById(id);
        return "Skill deleted successfully";
    }
}