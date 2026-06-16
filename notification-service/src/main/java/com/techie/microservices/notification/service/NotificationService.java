package com.techie.microservices.notification.service;

import com.techie.microservices.notification.event.ProjectApplicationEvent;
import com.techie.microservices.notification.event.UserProfileEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.mail.MailException;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.mail.javamail.MimeMessagePreparator;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationService {

    private final JavaMailSender javaMailSender;

    @KafkaListener(topics = "user-profile-events", groupId = "notification-service-group")
    public void listenToUserEvents(UserProfileEvent event) {
        log.info("Received UserProfileEvent: type={}, user={}", event.getEventType(), event.getUserId());
        
        if ("USER_CREATED".equals(event.getEventType())) {
            String subject = "Welcome to DevForge!";
            String body = String.format("""
                    Hi %s,

                    Welcome to DevForge, the project-centric developer collaboration platform!
                    
                    Start by setting up your profile details, adding your skills, and searching for open projects to contribute to.

                    Best Regards,
                    DevForge Team
                    """, event.getUsername());

            sendEmail(event.getEmail(), subject, body);
        }
    }

    @KafkaListener(topics = "project-application-events", groupId = "notification-service-group")
    public void listenToApplicationEvents(ProjectApplicationEvent event) {
        log.info("Received ProjectApplicationEvent: type={}, app={}", event.getEventType(), event.getApplicationId());

        String subject;
        String body;

        switch (event.getEventType()) {
            case "APPLICATION_SUBMITTED":
                subject = "Application Submitted - " + event.getProjectTitle();
                body = String.format("""
                        Hello,

                        You have successfully submitted your application for the role of '%s' in the project '%s'.
                        
                        We will notify you once the project owner reviews your application.

                        Best Regards,
                        DevForge Team
                        """, event.getRoleTitle(), event.getProjectTitle());
                break;
            case "APPLICATION_APPROVED":
                subject = "Application APPROVED! - " + event.getProjectTitle();
                body = String.format("""
                        Congratulations!

                        Your application for the role of '%s' in the project '%s' has been APPROVED by the project owner.
                        
                        You are now part of the project team! You can head over to the Collaboration Board to view milestones and start tracking your contributions.

                        Best Regards,
                        DevForge Team
                        """, event.getRoleTitle(), event.getProjectTitle());
                break;
            case "APPLICATION_REJECTED":
                subject = "Application Update - " + event.getProjectTitle();
                body = String.format("""
                        Hello,

                        Thank you for your interest in the role of '%s' in the project '%s'.
                        
                        Unfortunately, the project owner has decided to go with another candidate for this role at this time.
                        
                        Keep applying! There are many other active projects looking for contributors with your skills.

                        Best Regards,
                        DevForge Team
                        """, event.getRoleTitle(), event.getProjectTitle());
                break;
            default:
                log.info("Unknown event type: {}", event.getEventType());
                return;
        }

        // In a real system we would fetch the applicant's email from the User Service. 
        // For demonstration, we send it to a placeholder or standard test address.
        sendEmail("applicant_" + event.getApplicantId() + "@devforge.com", subject, body);
    }

    private void sendEmail(String toEmail, String subject, String body) {
        MimeMessagePreparator messagePreparator = mimeMessage -> {
            MimeMessageHelper messageHelper = new MimeMessageHelper(mimeMessage);
            messageHelper.setFrom("notifications@devforge.com");
            messageHelper.setTo(toEmail);
            messageHelper.setSubject(subject);
            messageHelper.setText(body);
        };
        try {
            javaMailSender.send(messagePreparator);
            log.info("Notification email successfully sent to: {}", toEmail);
        } catch (MailException e) {
            log.error("Failed to send email to {}: {}", toEmail, e.getMessage());
            // We do not throw exception to prevent Kafka message processing retry loops
        }
    }
}
