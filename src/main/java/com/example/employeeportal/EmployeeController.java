package com.example.employeeportal;

import com.example.entity.Employee;
import com.example.repository.EmployeeRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;


@RestController
@RequestMapping("/employees")
@CrossOrigin(origins = "http://localhost:3000")
public class EmployeeController {


    @Autowired
    private EmployeeRepository employeeRepository;


    // GET ALL EMPLOYEES
    @GetMapping
    public List<Employee> getAllEmployees() {

        return employeeRepository.findAll();

    }


    // GET EMPLOYEE BY ID
    @GetMapping("/{id}")
    public Employee getEmployeeById(
            @PathVariable Long id) {

        return employeeRepository.findById(id)
                .orElse(null);

    }


    // ADD EMPLOYEE
    @PostMapping
    public Employee addEmployee(
            @RequestBody Employee employee) {

        return employeeRepository.save(employee);

    }


    // UPDATE EMPLOYEE
    @PutMapping("/{id}")
    public Employee updateEmployee(
            @PathVariable Long id,
            @RequestBody Employee employee) {


        Employee existing =
                employeeRepository.findById(id)
                .orElse(null);


        if(existing != null){

            existing.setName(employee.getName());
            existing.setEmail(employee.getEmail());
            existing.setDepartment(employee.getDepartment());
            existing.setRole(employee.getRole());
            existing.setDesignation(employee.getDesignation());
            existing.setPhone(employee.getPhone());
            existing.setLocation(employee.getLocation());
            existing.setJoiningDate(employee.getJoiningDate());
            existing.setSkills(employee.getSkills());


            return employeeRepository.save(existing);
        }


        return null;
    }



    // DELETE EMPLOYEE
    @DeleteMapping("/{id}")
    public String deleteEmployee(
            @PathVariable Long id){

        employeeRepository.deleteById(id);

        return "Deleted Successfully";
    }

}