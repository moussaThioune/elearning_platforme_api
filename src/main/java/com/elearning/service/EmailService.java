package com.elearning.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;

@Service
@RequiredArgsConstructor
@Slf4j
public class EmailService {

    private final JavaMailSender mailSender;

    @Value("${app.frontend.url}")
    private String frontendUrl;

    @Value("${app.mail.from}")
    private String mailFrom;

    public void sendVerificationEmail(String to, String firstName, String token) {
        String verifyUrl = frontendUrl + "/auth/verify-email?token=" + token;
        String subject = "Vérification de votre compte ELearning";
        String content = buildVerificationEmailContent(firstName, verifyUrl);
        sendEmail(to, subject, content);
    }

    public void sendPasswordResetEmail(String to, String firstName, String token) {
        String resetUrl = frontendUrl + "/auth/reset-password?token=" + token;
        String subject = "Réinitialisation de votre mot de passe";
        String content = buildResetEmailContent(firstName, resetUrl);
        sendEmail(to, subject, content);
    }

    public void sendExamInvitation(String to, String studentName, String examTitle, String accessToken) {
        String examUrl = frontendUrl + "/exam/" + accessToken;
        String subject = "Invitation à l'examen : " + examTitle;
        String content = buildExamInvitationContent(studentName, examTitle, examUrl);
        sendEmail(to, subject, content);
    }

    public void sendExamResult(String to, String studentName, String examTitle,
                               double obtained, double max, double percentage,
                               String summary, String detailedReport) {
        String subject = "Résultats de l'examen : " + examTitle;
        String content = buildExamResultContent(studentName, examTitle, obtained, max, percentage, summary, detailedReport);
        sendEmail(to, subject, content);
    }

    private void sendEmail(String to, String subject, String htmlContent) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            helper.setFrom(mailFrom);
            helper.setTo(to);
            helper.setSubject(subject);
            helper.setText(htmlContent, true);
            mailSender.send(message);
        } catch (MessagingException e) {
            log.error("Failed to send email to {}: {}", to, e.getMessage());
        }
    }

    private String buildVerificationEmailContent(String firstName, String url) {
        return "<div style='font-family: Arial, sans-serif; max-width: 600px; margin: 0 auto;'>" +
            "<div style='background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); padding: 30px; text-align: center;'>" +
            "<h1 style='color: white; margin: 0;'>🎓 ELearning Platform</h1></div>" +
            "<div style='padding: 30px; background: #f9f9f9;'>" +
            "<h2>Bonjour " + firstName + " !</h2>" +
            "<p>Merci de vous être inscrit. Cliquez sur le bouton ci-dessous pour vérifier votre email :</p>" +
            "<div style='text-align: center; margin: 30px 0;'>" +
            "<a href='" + url + "' style='background: #667eea; color: white; padding: 15px 30px; " +
            "text-decoration: none; border-radius: 8px; font-size: 16px;'>Vérifier mon email</a></div>" +
            "<p style='color: #666;'>Ce lien expire dans 24 heures.</p></div></div>";
    }

    private String buildResetEmailContent(String firstName, String url) {
        return "<div style='font-family: Arial, sans-serif; max-width: 600px; margin: 0 auto;'>" +
            "<div style='background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%); padding: 30px; text-align: center;'>" +
            "<h1 style='color: white; margin: 0;'>&#128272; Réinitialisation du mot de passe</h1></div>" +
            "<div style='padding: 30px;'>" +
            "<h2>Bonjour " + firstName + " !</h2>" +
            "<p>Vous avez demandé la réinitialisation de votre mot de passe :</p>" +
            "<div style='text-align: center; margin: 30px 0;'>" +
            "<a href='" + url + "' style='background: #f5576c; color: white; padding: 15px 30px; " +
            "text-decoration: none; border-radius: 8px; font-size: 16px;'>Réinitialiser le mot de passe</a></div>" +
            "<p style='color: #666;'>Ce lien expire dans 2 heures. Si vous n'avez pas fait cette demande, ignorez cet email.</p>" +
            "</div></div>";
    }

    private String buildExamInvitationContent(String studentName, String examTitle, String examUrl) {
        return "<div style='font-family: Arial, sans-serif; max-width: 600px; margin: 0 auto;'>" +
            "<div style='background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%); padding: 30px; text-align: center;'>" +
            "<h1 style='color: white; margin: 0;'>&#128221; Examen en ligne</h1></div>" +
            "<div style='padding: 30px; background: #f9f9f9;'>" +
            "<h2>Bonjour " + studentName + " !</h2>" +
            "<p>Vous avez été invité(e) à passer l'examen :</p>" +
            "<h3 style='color: #4facfe;'>" + examTitle + "</h3>" +
            "<p>Cliquez sur le bouton ci-dessous pour accéder à votre examen :</p>" +
            "<div style='text-align: center; margin: 30px 0;'>" +
            "<a href='" + examUrl + "' style='background: #4facfe; color: white; padding: 15px 30px; " +
            "text-decoration: none; border-radius: 8px; font-size: 16px;'>Passer l'examen</a></div>" +
            "<p style='color: #666; font-size: 12px;'>Ce lien est personnel et ne doit pas être partagé.</p>" +
            "</div></div>";
    }

    private String buildExamResultContent(String studentName, String examTitle,
                                          double obtained, double max, double percentage,
                                          String summary, String detailedReport) {
        String color = percentage >= 50 ? "#27ae60" : "#e74c3c";
        String mention = percentage >= 90 ? "Excellent" : percentage >= 70 ? "Bien" :
                         percentage >= 50 ? "Passable" : "Insuffisant";

        return "<div style='font-family: Arial, sans-serif; max-width: 600px; margin: 0 auto;'>" +
            "<div style='background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); padding: 30px; text-align: center;'>" +
            "<h1 style='color: white; margin: 0;'>&#127941; Résultats de l'examen</h1></div>" +
            "<div style='padding: 30px;'>" +
            "<h2>Bonjour " + studentName + " !</h2>" +
            "<p>Voici vos résultats pour l'examen : <strong>" + examTitle + "</strong></p>" +
            "<div style='background: #f0f0f0; border-radius: 10px; padding: 20px; text-align: center; margin: 20px 0;'>" +
            "<div style='font-size: 48px; font-weight: bold; color: " + color + ";'>" +
            String.format("%.1f", obtained) + " / " + String.format("%.1f", max) + "</div>" +
            "<div style='font-size: 24px; color: " + color + ";'>" +
            String.format("%.1f%%", percentage) + " - " + mention + "</div></div>" +
            "<h3>Appréciation générale :</h3>" +
            "<p style='background: #f9f9f9; padding: 15px; border-left: 4px solid #667eea;'>" + summary + "</p>" +
            "<h3>Détail par question :</h3>" +
            "<pre style='background: #f5f5f5; padding: 15px; border-radius: 5px; white-space: pre-wrap; font-family: Arial;'>" +
            detailedReport + "</pre>" +
            "</div></div>";
    }
}
