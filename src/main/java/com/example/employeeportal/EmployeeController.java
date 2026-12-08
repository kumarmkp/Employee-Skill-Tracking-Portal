
package com.example.employeeportal;

import com.example.entity.Employee;
import com.example.entity.User;
import com.example.repository.EmployeeRepository;
import com.example.repository.UserRepository;
import com.example.service.EmployeeSkillService;
import com.example.service.EmailService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/employees")
@CrossOrigin(origins = "http://localhost:3000")
public class EmployeeController {

    @Autowired
    private EmployeeRepository employeeRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private EmployeeSkillService employeeSkillService;

    @Autowired
    private EmailService emailService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @GetMapping
    public List<Employee> getAllEmployees() {
        return employeeRepository.findAll();
    }

    @GetMapping("/{id}")
    public Employee getEmployeeById(@PathVariable Long id) {
        return employeeRepository.findById(id)
                .orElseThrow(() ->
                    new RuntimeException("Employee not found"));
    }

    @PostMapping
    public Employee addEmployee(@RequestBody Employee employee) {

        // 1. Save employee details
        Employee savedEmployee = employeeRepository.save(employee);

        String email = savedEmployee.getEmail();

        if (email != null && !email.isBlank()) {

            // 2. Check whether login account already exists
            User existingUser = userRepository.findByEmail(email);

            if (existingUser == null) {

                // 3. Generate initial password
                String initialPassword =
                        generateInitialPassword(savedEmployee.getName());

                // 4. Encrypt password using BCrypt
                String encryptedPassword =
                        passwordEncoder.encode(initialPassword);

                // 5. Create employee login account
                User newUser = new User(
                        savedEmployee.getName(),
                        email,
                        encryptedPassword,
                        "EMPLOYEE"
                );

                // Link login account with employee ID
                newUser.setEmployeeId(savedEmployee.getId());

                userRepository.save(newUser);

                // 6. Send login credentials through email
                String subject =
                        "Welcome - Employee Portal Login Details";

                String message =
                        "Hello " + savedEmployee.getName() + ",\n\n"
                        + "Welcome to Employee Skill Tracking & "
                        + "Upskilling Portal!\n\n"
                        + "Your employee account has been created "
                        + "successfully.\n\n"
                        + "Your login details:\n\n"
                        + "Email: " + email + "\n"
                        + "Initial Password: " + initialPassword + "\n\n"
                        + "Please log in and change your initial "
                        + "password as soon as possible.\n\n"
                        + "Regards,\n"
                        + "Admin Team";

                emailService.sendEmail(email, subject, message);

            } else {

                // Existing login account: do not overwrite its password
                existingUser.setEmployeeId(savedEmployee.getId());
                userRepository.save(existingUser);

                String subject =
                        "Welcome to Employee Skill Tracking & Upskilling Portal";

                String message =
                        "Hello " + savedEmployee.getName() + ",\n\n"
                        + "Your employee details have been registered "
                        + "successfully.\n\n"
                        + "Your existing portal login account "
                        + "has been retained.\n\n"
                        + "Regards,\nAdmin Team";

                emailService.sendEmail(email, subject, message);
            }
        }

        return savedEmployee;
    }

    // Generate initial password using employee's first name
    private String generateInitialPassword(String name) {

        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException(
                    "Employee name is required to generate password");
        }

        String firstName = name.trim().split("\\s+")[0];

        firstName = firstName.substring(0, 1).toUpperCase()
                + firstName.substring(1).toLowerCase();

        return firstName + "@2026";
    }

    @PutMapping("/{id}")
    public Employee updateEmployee(
            @PathVariable Long id,
            @RequestBody Employee employee) {

        Employee existing = employeeRepository.findById(id)
                .orElseThrow(() ->
                    new RuntimeException("Employee not found"));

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

    @DeleteMapping("/{id}")
    public String deleteEmployee(@PathVariable Long id) {

        employeeRepository.deleteById(id);

        return "Employee deleted successfully";
    }

    @GetMapping("/{id}/recommend-skills")
    public Map<String, Object> recommendSkills(@PathVariable Long id) {

        return employeeSkillService.recommendSkills(id);
    }
}
