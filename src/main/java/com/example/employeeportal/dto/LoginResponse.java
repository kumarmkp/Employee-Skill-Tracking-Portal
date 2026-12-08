package com.example.employeeportal.dto;


public class LoginResponse {


    private Long id;

    private String name;

    private String email;

    private String role;

    private Long employeeId;



    public LoginResponse(
            Long id,
            String name,
            String email,
            String role,
            Long employeeId
    ) {

        this.id = id;
        this.name = name;
        this.email = email;
        this.role = role;
        this.employeeId = employeeId;

    }



    public Long getId() {
        return id;
    }


    public String getName() {
        return name;
    }


    public String getEmail() {
        return email;
    }


    public String getRole() {
        return role;
    }


    public Long getEmployeeId() {
        return employeeId;
    }

}