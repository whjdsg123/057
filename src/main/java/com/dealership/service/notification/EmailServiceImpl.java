package com.dealership.service.notification;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

import javax.mail.MessagingException;
import javax.mail.internet.MimeMessage;
import java.io.File;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
public class EmailServiceImpl implements EmailService {

    private final JavaMailSender javaMailSender;
    private final TemplateEngine templateEngine;

    @Value("${spring.mail.username:}")
    private String from;

    @Value("${mail.enabled:false}")
    private Boolean enabled;

    public EmailServiceImpl(JavaMailSender javaMailSender, TemplateEngine templateEngine) {
        this.javaMailSender = javaMailSender;
        this.templateEngine = templateEngine;
    }

    @Override
    public boolean sendSimpleEmail(String to, String subject, String content) {
        if (!enabled) {
            log.warn("邮件服务未启用，模拟发送: to={}, subject={}", to, subject);
            log.info("  邮件内容: {}", content);
            return true;
        }

        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(from);
            message.setTo(to);
            message.setSubject(subject);
            message.setText(content);
            javaMailSender.send(message);
            log.info("发送简单邮件成功: to={}, subject={}", to, subject);
            return true;
        } catch (Exception e) {
            log.error("发送简单邮件失败: to={}, subject={}, error={}", to, subject, e.getMessage(), e);
            return false;
        }
    }

    @Override
    public boolean sendHtmlEmail(String to, String subject, String htmlContent) throws MessagingException {
        if (!enabled) {
            log.warn("邮件服务未启用，模拟发送HTML邮件: to={}, subject={}", to, subject);
            log.info("  HTML内容长度: {}", htmlContent.length());
            return true;
        }

        MimeMessage message = javaMailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
        helper.setFrom(from);
        helper.setTo(to);
        helper.setSubject(subject);
        helper.setText(htmlContent, true);
        javaMailSender.send(message);
        log.info("发送HTML邮件成功: to={}, subject={}", to, subject);
        return true;
    }

    @Override
    public boolean sendHtmlEmailWithTemplate(String to, String subject, String templateName, Map<String, Object> variables) throws MessagingException {
        Context context = new Context();
        if (variables != null) {
            variables.forEach(context::setVariable);
        }
        String htmlContent = templateEngine.process(templateName, context);
        return sendHtmlEmail(to, subject, htmlContent);
    }

    @Override
    public boolean sendEmailWithAttachment(String to, String subject, String content, List<File> attachments) throws MessagingException {
        if (!enabled) {
            log.warn("邮件服务未启用，模拟发送带附件邮件: to={}, subject={}, attachments={}", to, subject, attachments);
            return true;
        }

        MimeMessage message = javaMailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
        helper.setFrom(from);
        helper.setTo(to);
        helper.setSubject(subject);
        helper.setText(content, true);

        if (attachments != null) {
            for (File attachment : attachments) {
                FileSystemResource file = new FileSystemResource(attachment);
                helper.addAttachment(file.getFilename(), file);
            }
        }

        javaMailSender.send(message);
        log.info("发送带附件邮件成功: to={}, subject={}", to, subject);
        return true;
    }

    @Override
    public boolean sendBatchEmail(String[] tos, String subject, String content) {
        if (!enabled) {
            log.warn("邮件服务未启用，模拟批量发送: tos={}, subject={}", tos, subject);
            return true;
        }

        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(from);
        message.setTo(tos);
        message.setSubject(subject);
        message.setText(content);
        javaMailSender.send(message);
        log.info("发送批量邮件成功: count={}, subject={}", tos.length, subject);
        return true;
    }

    @Override
    public boolean isEnabled() {
        return enabled;
    }
}
