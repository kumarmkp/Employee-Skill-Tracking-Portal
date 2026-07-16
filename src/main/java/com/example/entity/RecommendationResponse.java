package com.example.entity;

import java.util.List;

public class RecommendationResponse {

    private String employee;
    private String role;
    private double skillMatch;
    private List<String> recommendedSkills;


    public RecommendationResponse(
            String employee,
            String role,
            double skillMatch,
            List<String> recommendedSkills) {

        this.employee = employee;
        this.role = role;
        this.skillMatch = skillMatch;
        this.recommendedSkills = recommendedSkills;
    }


    public String getEmployee() {
        return employee;
    }


    public String getRole() {
        return role;
    }


    public double getSkillMatch() {
        return skillMatch;
    }


    public List<String> getRecommendedSkills() {
        return recommendedSkills;
    }
}