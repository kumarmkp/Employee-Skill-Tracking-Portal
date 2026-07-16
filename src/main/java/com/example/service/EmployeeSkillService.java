package com.example.service;

import org.springframework.stereotype.Service;

import com.example.entity.Employee;
import com.example.entity.Skill;

import java.util.ArrayList;
import java.util.List;

@Service
public class EmployeeSkillService {


    public List<String> recommendSkills(Employee employee) {

        List<String> recommendations = new ArrayList<>();

        String department = employee.getDepartment();

        if (department == null) {
            return recommendations;
        }


        // IT Department recommendation
        if (department.equalsIgnoreCase("IT")) {

            recommendations.add("Java");
            recommendations.add("Spring Boot");
            recommendations.add("React");
            recommendations.add("REST API");
        }


        // Testing Department recommendation
        else if (department.equalsIgnoreCase("Testing")) {

            recommendations.add("Selenium");
            recommendations.add("TestNG");
            recommendations.add("Automation Testing");
        }


        // Default recommendation
        else {

            recommendations.add("Communication");
            recommendations.add("Git");
        }


        return recommendations;
    }
}