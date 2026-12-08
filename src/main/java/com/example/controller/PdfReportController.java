
package com.example.employeeportal;

import com.example.service.PdfReportService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/reports")
@CrossOrigin(origins = "http://localhost:3000")
public class PdfReportController {

    @Autowired
    private PdfReportService pdfReportService;


    // 1. Employee Skill Details PDF
    @GetMapping("/employees/pdf")
    public ResponseEntity<byte[]> downloadEmployeeSkillReport(

            @RequestParam(required = false) Long employeeId,
            @RequestParam(required = false) String department,
            @RequestParam(required = false) String role) {

        byte[] pdf = pdfReportService.generateEmployeeSkillReport(
                employeeId, department, role
        );

        return createPdfResponse(
                pdf,
                "Employee_Skill_Details_Report.pdf"
        );
    }


    // 2. Skill Gap PDF
    @GetMapping("/skill-gaps/pdf")
    public ResponseEntity<byte[]> downloadSkillGapReport(

            @RequestParam(required = false) Long employeeId,
            @RequestParam(required = false) String department,
            @RequestParam(required = false) String role) {

        byte[] pdf = pdfReportService.generateSkillGapReport(
                employeeId, department, role
        );

        return createPdfResponse(
                pdf,
                "Employee_Skill_Gap_Report.pdf"
        );
    }


    // 3. Training Progress PDF
    @GetMapping("/training-progress/pdf")
    public ResponseEntity<byte[]> downloadTrainingProgressReport(

            @RequestParam(required = false) Long employeeId,
            @RequestParam(required = false) String department,
            @RequestParam(required = false) String role) {

        byte[] pdf = pdfReportService.generateTrainingProgressReport(
                employeeId, department, role
        );

        return createPdfResponse(
                pdf,
                "Training_Progress_Report.pdf"
        );
    }


    // Common PDF response
    private ResponseEntity<byte[]> createPdfResponse(
            byte[] pdf,
            String fileName) {

        HttpHeaders headers = new HttpHeaders();

        headers.setContentType(MediaType.APPLICATION_PDF);

        headers.setContentDispositionFormData(
                "attachment",
                fileName
        );

        headers.setContentLength(pdf.length);

        return ResponseEntity.ok()
                .headers(headers)
                .body(pdf);
    }

}
