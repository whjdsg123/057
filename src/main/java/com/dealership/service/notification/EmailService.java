package com.dealership.service.notification;

import javax.mail.MessagingException;
import java.io.File;
import java.util.List;
import java.util.Map;

public interface EmailService {

    boolean sendSimpleEmail(String to, String subject, String content);

    boolean sendHtmlEmail(String to, String subject, String htmlContent) throws MessagingException;

    boolean sendHtmlEmailWithTemplate(String to, String subject, String templateName, Map<String, Object> variables) throws MessagingException;

    boolean sendEmailWithAttachment(String to, String subject, String content, List<File> attachments) throws MessagingException;

    boolean sendBatchEmail(String[] tos, String subject, String content);

    boolean isEnabled();
}
