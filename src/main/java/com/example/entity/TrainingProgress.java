package com.example.entity;

import jakarta.persistence.*;

@Entity
@Table(name="training_progress")
public class TrainingProgress {


    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;


    private Long employeeId;


    private String skillName;


    private int progress;


    private String status;



    public TrainingProgress(){

    }



    public Long getId() {
        return id;
    }


    public void setId(Long id) {
        this.id = id;
    }


    public Long getEmployeeId() {
        return employeeId;
    }


    public void setEmployeeId(Long employeeId) {
        this.employeeId = employeeId;
    }


    public String getSkillName() {
        return skillName;
    }


    public void setSkillName(String skillName) {
        this.skillName = skillName;
    }


    public int getProgress() {
        return progress;
    }


    public void setProgress(int progress) {
        this.progress = progress;
    }


    public String getStatus() {

        return status;

    }


    public void setStatus(String status) {

        this.status=status;

    }

}