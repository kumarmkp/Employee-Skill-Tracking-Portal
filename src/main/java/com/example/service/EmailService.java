
package com.example.service;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;

@Service
public class EmailService {

    @Autowired
    private JavaMailSender mailSender;

    @Value("${spring.mail.username}")
    private String mailUsername;

    // Main method - keeps compatibility with existing services
    public void sendEmail(String to, String subject, String message) {

        try {
            MimeMessage email = mailSender.createMimeMessage();

            MimeMessageHelper helper = new MimeMessageHelper(
                    email,
                    true,
                    StandardCharsets.UTF_8.name()
            );

            helper.setFrom(mailUsername);
            helper.setTo(to);
            helper.setSubject(subject);

            String html = selectEmailDesign(subject, message);

            helper.setText(html, true);

            mailSender.send(email);

            System.out.println(
                    "HTML email sent successfully to: " + to
            );

        } catch (MessagingException e) {
            throw new RuntimeException(
                    "Failed to send HTML email", e
            );
        }
    }

    // Select a different design based on the email subject
    private String selectEmailDesign(
            String subject, String message) {

        String value = subject == null
                ? ""
                : subject.toLowerCase();

        if (value.contains("welcome")
                || value.contains("account created")
                || value.contains("credentials")) {

            return welcomeTemplate(subject, message);
        }

        if (value.contains("skill recommendation")
                || value.contains("recommended skill")) {

            return skillRecommendationTemplate(subject, message);
        }

        if (value.contains("pending")
                || value.contains("reminder")) {

            return pendingActivityTemplate(subject, message);
        }

        if (value.contains("monthly")
                || value.contains("progress report")) {

            return monthlyProgressTemplate(subject, message);
        }

        if (value.contains("training")) {

            return trainingNotificationTemplate(subject, message);
        }

        return generalNotificationTemplate(subject, message);
    }

    // 1. Welcome Email Design
    private String welcomeTemplate(
            String subject, String message) {

        return """
                <!DOCTYPE html>
                <html>
                <body style="margin:0;padding:25px 10px;
                    background:#f0f4ff;font-family:Arial,sans-serif;">

                <table width="100%%" cellpadding="0" cellspacing="0">
                <tr><td align="center">

                <table width="600" cellpadding="0" cellspacing="0"
                    style="max-width:600px;background:#ffffff;
                    border-radius:14px;overflow:hidden;">

                <tr>
                <td align="center"
                    style="background:#123c69;padding:40px 25px;">
                    <div style="font-size:42px;">🎉</div>
                    <h1 style="color:#ffffff;margin:12px 0;">
                        Welcome Aboard!
                    </h1>
                    <p style="color:#dbeafe;margin:0;">
                        Your learning journey starts here
                    </p>
                </td>
                </tr>

                <tr>
                <td style="padding:35px 30px;">
                    <h2 style="color:#123c69;">%s</h2>

                    <p style="font-size:15px;color:#334155;
                        line-height:1.8;">
                        %s
                    </p>

                    <p style="background:#eff6ff;padding:18px;
                        border-radius:8px;color:#1e40af;
                        font-size:14px;line-height:1.8;">
                        Your Employee Portal account is ready.
                        You can now begin tracking your skills
                        and exploring learning opportunities.
                    </p>
                </td>
                </tr>

                <tr>
                <td align="center"
                    style="background:#123c69;padding:22px;">
                    <p style="color:#ffffff;margin:0;font-size:13px;">
                        Employee Skill Tracking &amp; Upskilling Portal
                    </p>
                </td>
                </tr>

                </table>
                </td></tr>
                </table>

                </body>
                </html>
                """.formatted(
                    escapeHtml(subject),
                    formatMessage(message)
                );
    }

    // 2. Skill Recommendation Email Design
    private String skillRecommendationTemplate(
            String subject, String message) {

        return """
                <!DOCTYPE html>
                <html>
                <body style="margin:0;padding:25px 10px;
                    background:#f1f5f9;font-family:Arial,sans-serif;">

                <table width="100%%" cellpadding="0" cellspacing="0">
                <tr><td align="center">

                <table width="600" cellpadding="0" cellspacing="0"
                    style="max-width:600px;background:#ffffff;
                    border-radius:12px;overflow:hidden;">

                <tr>
                <td style="background:#075985;padding:30px;">
                    <p style="color:#bae6fd;margin:0;
                        font-size:13px;letter-spacing:2px;">
                        YOUR CAREER DEVELOPMENT
                    </p>
                    <h1 style="color:#ffffff;margin:12px 0 0;">
                        🚀 New Skills for You
                    </h1>
                </td>
                </tr>

                <tr>
                <td style="padding:30px;">
                    <h2 style="color:#0c4a6e;font-size:21px;">
                        %s
                    </h2>

                    <p style="color:#475569;line-height:1.8;
                        font-size:15px;">
                        We have identified learning opportunities
                        that can help you grow in your role.
                    </p>

                    <div style="background:#ecfeff;
                        border:1px solid #a5f3fc;
                        border-radius:10px;padding:22px;
                        color:#164e63;line-height:1.9;
                        font-size:15px;">
                        %s
                    </div>

                    <p style="color:#475569;font-size:14px;
                        line-height:1.7;margin-top:24px;">
                        Keep learning, keep improving, and take
                        the next step in your career.
                    </p>
                </td>
                </tr>

                <tr>
                <td style="background:#f0fdfa;padding:20px;
                    text-align:center;">
                    <p style="color:#0f766e;font-size:13px;margin:0;">
                        Your growth matters to us.
                    </p>
                </td>
                </tr>

                </table>
                </td></tr>
                </table>

                </body>
                </html>
                """.formatted(
                    escapeHtml(subject),
                    formatMessage(message)
                );
    }

    // 3. Training Notification Email Design
    private String trainingNotificationTemplate(
            String subject, String message) {

        return """
                <!DOCTYPE html>
                <html>
                <body style="margin:0;padding:25px 10px;
                    background:#f5f3ff;font-family:Arial,sans-serif;">

                <table width="100%%" cellpadding="0" cellspacing="0">
                <tr><td align="center">

                <table width="600" cellpadding="0" cellspacing="0"
                    style="max-width:600px;background:#ffffff;
                    border-radius:14px;overflow:hidden;">

                <tr>
                <td align="center"
                    style="background:#5b21b6;padding:35px 25px;">
                    <div style="font-size:40px;">📚</div>
                    <h1 style="color:#ffffff;margin:10px 0;">
                        Training Update
                    </h1>
                    <p style="color:#ede9fe;margin:0;">
                        Learn something new today
                    </p>
                </td>
                </tr>

                <tr>
                <td style="padding:35px;">
                    <h2 style="color:#5b21b6;">%s</h2>

                    <div style="border:1px solid #ddd6fe;
                        border-radius:10px;padding:22px;
                        background:#f5f3ff;color:#3730a3;
                        font-size:15px;line-height:1.9;">
                        %s
                    </div>

                    <p style="color:#64748b;font-size:14px;
                        line-height:1.7;margin-top:25px;">
                        Make time for learning and continue
                        building your professional skills.
                    </p>
                </td>
                </tr>

                <tr>
                <td align="center"
                    style="background:#ede9fe;padding:20px;">
                    <p style="color:#5b21b6;font-size:13px;margin:0;">
                        Employee Training &amp; Development
                    </p>
                </td>
                </tr>

                </table>
                </td></tr>
                </table>

                </body>
                </html>
                """.formatted(
                    escapeHtml(subject),
                    formatMessage(message)
                );
    }

    // 4. Pending Activity Email Design
    private String pendingActivityTemplate(
            String subject, String message) {

        return """
                <!DOCTYPE html>
                <html>
                <body style="margin:0;padding:25px 10px;
                    background:#fff7ed;font-family:Arial,sans-serif;">

                <table width="100%%" cellpadding="0" cellspacing="0">
                <tr><td align="center">

                <table width="600" cellpadding="0" cellspacing="0"
                    style="max-width:600px;background:#ffffff;
                    border-radius:12px;overflow:hidden;">

                <tr>
                <td style="background:#c2410c;padding:30px;">
                    <h1 style="color:#ffffff;margin:0;">
                        ⏰ Training Reminder
                    </h1>
                    <p style="color:#ffedd5;margin:10px 0 0;">
                        You have activities waiting for you
                    </p>
                </td>
                </tr>

                <tr>
                <td style="padding:30px;">
                    <h2 style="color:#9a3412;">%s</h2>

                    <div style="background:#fff7ed;
                        border-left:5px solid #f97316;
                        padding:20px;border-radius:6px;
                        color:#7c2d12;font-size:15px;
                        line-height:1.9;">
                        %s
                    </div>

                    <p style="color:#475569;font-size:14px;
                        line-height:1.7;margin-top:25px;">
                        Please review your pending activities
                        and continue your training.
                    </p>
                </td>
                </tr>

                <tr>
                <td align="center"
                    style="background:#ffedd5;padding:20px;">
                    <p style="color:#9a3412;font-size:13px;margin:0;">
                        Small steps lead to great progress.
                    </p>
                </td>
                </tr>

                </table>
                </td></tr>
                </table>

                </body>
                </html>
                """.formatted(
                    escapeHtml(subject),
                    formatMessage(message)
                );
    }

    // 5. Monthly Progress Report Email Design
    private String monthlyProgressTemplate(
            String subject, String message) {

        return """
                <!DOCTYPE html>
                <html>
                <body style="margin:0;padding:25px 10px;
                    background:#ecfdf5;font-family:Arial,sans-serif;">

                <table width="100%%" cellpadding="0" cellspacing="0">
                <tr><td align="center">

                <table width="600" cellpadding="0" cellspacing="0"
                    style="max-width:600px;background:#ffffff;
                    border-radius:14px;overflow:hidden;">

                <tr>
                <td align="center"
                    style="background:#065f46;padding:35px 25px;">
                    <div style="font-size:40px;">📊</div>
                    <h1 style="color:#ffffff;margin:10px 0;">
                        Monthly Progress Report
                    </h1>
                    <p style="color:#a7f3d0;margin:0;">
                        Your learning journey at a glance
                    </p>
                </td>
                </tr>

                <tr>
                <td style="padding:30px;">
                    <h2 style="color:#065f46;">%s</h2>

                    <div style="background:#ecfdf5;
                        border:1px solid #a7f3d0;
                        border-radius:10px;padding:22px;
                        color:#064e3b;font-size:15px;
                        line-height:1.9;">
                        %s
                    </div>

                    <p style="color:#475569;font-size:14px;
                        line-height:1.7;margin-top:25px;">
                        Review your progress, celebrate your
                        achievements, and set new learning goals
                        for the coming month.
                    </p>
                </td>
                </tr>

                <tr>
                <td align="center"
                    style="background:#d1fae5;padding:20px;">
                    <p style="color:#065f46;font-size:13px;margin:0;">
                        Keep moving forward!
                    </p>
                </td>
                </tr>

                </table>
                </td></tr>
                </table>

                </body>
                </html>
                """.formatted(
                    escapeHtml(subject),
                    formatMessage(message)
                );
    }

    // 6. General Notification Email Design
    private String generalNotificationTemplate(
            String subject, String message) {

        return """
                <!DOCTYPE html>
                <html>
                <body style="margin:0;padding:25px 10px;
                    background:#f1f5f9;font-family:Arial,sans-serif;">

                <table width="100%%" cellpadding="0" cellspacing="0">
                <tr><td align="center">

                <table width="600" cellpadding="0" cellspacing="0"
                    style="max-width:600px;background:#ffffff;
                    border-radius:12px;overflow:hidden;">

                <tr>
                <td style="background:#172554;padding:30px;">
                    <h1 style="color:#ffffff;margin:0;">
                        Employee Portal
                    </h1>
                    <p style="color:#bfdbfe;margin:8px 0 0;">
                        Official Notification
                    </p>
                </td>
                </tr>

                <tr>
                <td style="padding:35px 30px;">
                    <div style="font-size:32px;">📩</div>

                    <h2 style="color:#1e40af;">%s</h2>

                    <div style="background:#eff6ff;
                        border-left:4px solid #2563eb;
                        padding:20px;border-radius:6px;
                        color:#334155;font-size:15px;
                        line-height:1.9;">
                        %s
                    </div>
                </td>
                </tr>

                <tr>
                <td align="center"
                    style="background:#f8fafc;padding:20px;">
                    <p style="color:#475569;font-size:13px;margin:0;">
                        Employee Skill Tracking &amp; Upskilling Portal
                    </p>
                    <p style="color:#94a3b8;font-size:12px;margin:8px 0 0;">
                        Automated notification. Please do not reply.
                    </p>
                </td>
                </tr>

                </table>
                </td></tr>
                </table>

                </body>
                </html>
                """.formatted(
                    escapeHtml(subject),
                    formatMessage(message)
                );
    }

    // Escape dynamic text before inserting it into HTML
    private String escapeHtml(String value) {

        if (value == null) {
            return "";
        }

        return value
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#39;");
    }

    // Convert plain text lines into email-safe HTML
    private String formatMessage(String message) {

        String safeMessage = escapeHtml(message);

        return safeMessage
                .replace("\r\n", "\n")
                .replace("\r", "\n")
                .replace("\n", "<br>");
    }
}
