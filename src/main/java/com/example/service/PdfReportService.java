
package com.example.service;

import com.example.entity.Employee;
import com.example.entity.RoleSkill;
import com.example.entity.Skill;
import com.example.entity.TrainingProgress;

import com.example.repository.EmployeeRepository;
import com.example.repository.RoleSkillRepository;
import com.example.repository.TrainingProgressRepository;

import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class PdfReportService {

    @Autowired
    private EmployeeRepository employeeRepository;

    @Autowired
    private RoleSkillRepository roleSkillRepository;

    @Autowired
    private TrainingProgressRepository trainingProgressRepository;


    // Common PDF title
    private void addTitle(Document document, String title)
            throws DocumentException {

        Font titleFont = FontFactory.getFont(
                FontFactory.HELVETICA_BOLD, 18
        );

        Paragraph heading = new Paragraph(title, titleFont);

        heading.setAlignment(Element.ALIGN_CENTER);
        heading.setSpacingAfter(10);

        document.add(heading);

        Paragraph date = new Paragraph(
                "Generated Date: " + LocalDate.now()
        );

        date.setAlignment(Element.ALIGN_RIGHT);
        date.setSpacingAfter(15);

        document.add(date);
    }


    // Common table header
    private void addHeader(PdfPTable table, String... headers) {

        Font headerFont = FontFactory.getFont(
                FontFactory.HELVETICA_BOLD, 10
        );

        for (String header : headers) {

            PdfPCell cell = new PdfPCell(
                    new Phrase(header, headerFont)
            );

            cell.setHorizontalAlignment(Element.ALIGN_CENTER);
            cell.setPadding(7);

            table.addCell(cell);
        }
    }


    // Common table cell
    private void addCell(PdfPTable table, String value) {

        PdfPCell cell = new PdfPCell(
                new Phrase(value == null ? "-" : value)
        );

        cell.setPadding(6);

        table.addCell(cell);
    }


    // Apply employee filters
    private List<Employee> getFilteredEmployees(
            Long employeeId,
            String department,
            String role) {

        return employeeRepository.findAll()
                .stream()
                .filter(employee ->
                        employeeId == null ||
                        employee.getId().equals(employeeId))
                .filter(employee ->
                        department == null ||
                        department.isBlank() ||
                        department.equalsIgnoreCase(
                                employee.getDepartment()))
                .filter(employee ->
                        role == null ||
                        role.isBlank() ||
                        role.equalsIgnoreCase(
                                employee.getRole()))
                .collect(Collectors.toList());
    }


    // 1. Employee Skill Details Report
    public byte[] generateEmployeeSkillReport(
            Long employeeId,
            String department,
            String role) {

        try {

            ByteArrayOutputStream outputStream =
                    new ByteArrayOutputStream();

            Document document = new Document(PageSize.A4.rotate());

            PdfWriter.getInstance(document, outputStream);

            document.open();

            addTitle(
                    document,
                    "EMPLOYEE SKILL DETAILS REPORT"
            );

            PdfPTable table = new PdfPTable(6);

            table.setWidthPercentage(100);

            addHeader(
                    table,
                    "Employee ID",
                    "Name",
                    "Department",
                    "Role",
                    "Designation",
                    "Skills"
            );

            List<Employee> employees =
                    getFilteredEmployees(
                            employeeId, department, role);

            for (Employee employee : employees) {

                addCell(table, String.valueOf(employee.getId()));
                addCell(table, employee.getName());
                addCell(table, employee.getDepartment());
                addCell(table, employee.getRole());
                addCell(table, employee.getDesignation());

                String skills = "-";

                if (employee.getSkills() != null &&
                        !employee.getSkills().isEmpty()) {

                    skills = employee.getSkills()
                            .stream()
                            .map(Skill::getSkillName)
                            .collect(Collectors.joining(", "));
                }

                addCell(table, skills);
            }

            if (employees.isEmpty()) {
                Paragraph message = new Paragraph(
                        "No employee records found."
                );
                document.add(message);
            } else {
                document.add(table);
            }

            document.close();

            return outputStream.toByteArray();

        } catch (Exception e) {

            throw new RuntimeException(
                    "Error generating employee skill PDF", e
            );
        }
    }


    // 2. Employee Skill Gap Report
    public byte[] generateSkillGapReport(
            Long employeeId,
            String department,
            String role) {

        try {

            ByteArrayOutputStream outputStream =
                    new ByteArrayOutputStream();

            Document document = new Document(PageSize.A4);

            PdfWriter.getInstance(document, outputStream);

            document.open();

            addTitle(
                    document,
                    "EMPLOYEE SKILL GAP REPORT"
            );

            PdfPTable table = new PdfPTable(5);

            table.setWidthPercentage(100);

            addHeader(
                    table,
                    "Employee ID",
                    "Employee Name",
                    "Role",
                    "Existing Skills",
                    "Missing Skills"
            );

            List<Employee> employees =
                    getFilteredEmployees(
                            employeeId, department, role);

            for (Employee employee : employees) {

                List<Skill> employeeSkills =
                        employee.getSkills() == null
                                ? Collections.emptyList()
                                : employee.getSkills();

                Set<Long> employeeSkillIds =
                        employeeSkills.stream()
                                .map(Skill::getId)
                                .collect(Collectors.toSet());

                List<RoleSkill> requiredRoleSkills =
                        roleSkillRepository.findByRole(
                                employee.getRole()
                        );

                List<String> missingSkills =
                        requiredRoleSkills.stream()
                                .map(RoleSkill::getSkill)
                                .filter(Objects::nonNull)
                                .filter(skill ->
                                        !employeeSkillIds.contains(
                                                skill.getId()))
                                .map(Skill::getSkillName)
                                .collect(Collectors.toList());

                String existing = employeeSkills.stream()
                        .map(Skill::getSkillName)
                        .collect(Collectors.joining(", "));

                String missing = String.join(", ", missingSkills);

                addCell(table, String.valueOf(employee.getId()));
                addCell(table, employee.getName());
                addCell(table, employee.getRole());
                addCell(table, existing.isBlank() ? "-" : existing);
                addCell(table, missing.isBlank() ? "No Skill Gaps" : missing);
            }

            if (employees.isEmpty()) {

                document.add(new Paragraph(
                        "No employee records found."
                ));

            } else {

                document.add(table);
            }

            document.close();

            return outputStream.toByteArray();

        } catch (Exception e) {

            throw new RuntimeException(
                    "Error generating skill gap PDF", e
            );
        }
    }


    // 3. Training Progress Report
    public byte[] generateTrainingProgressReport(
            Long employeeId,
            String department,
            String role) {

        try {

            ByteArrayOutputStream outputStream =
                    new ByteArrayOutputStream();

            Document document = new Document(PageSize.A4);

            PdfWriter.getInstance(document, outputStream);

            document.open();

            addTitle(
                    document,
                    "TRAINING PROGRESS REPORT"
            );

            PdfPTable table = new PdfPTable(6);

            table.setWidthPercentage(100);

            addHeader(
                    table,
                    "Employee ID",
                    "Employee Name",
                    "Department",
                    "Skill Name",
                    "Progress",
                    "Status"
            );

            List<Employee> employees =
                    getFilteredEmployees(
                            employeeId, department, role);

            Map<Long, Employee> employeeMap =
                    new HashMap<>();

            for (Employee employee : employees) {
                employeeMap.put(employee.getId(), employee);
            }

            List<TrainingProgress> progressList =
                    trainingProgressRepository.findAll();

            int count = 0;

            for (TrainingProgress progress : progressList) {

                Employee employee =
                        employeeMap.get(progress.getEmployeeId());

                if (employee == null) {
                    continue;
                }

                addCell(table, String.valueOf(employee.getId()));
                addCell(table, employee.getName());
                addCell(table, employee.getDepartment());
                addCell(table, progress.getSkillName());
                addCell(table, progress.getProgress() + "%");
                addCell(table, progress.getStatus());

                count++;
            }

            if (count == 0) {

                document.add(new Paragraph(
                        "No training progress records found."
                ));

            } else {

                document.add(table);
            }

            document.close();

            return outputStream.toByteArray();

        } catch (Exception e) {

            throw new RuntimeException(
                    "Error generating training progress PDF", e
            );
        }
    }

}
