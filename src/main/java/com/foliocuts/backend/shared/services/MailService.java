package com.foliocuts.backend.shared.services;

import com.foliocuts.backend.configs.properties.MailProperties;
import com.foliocuts.backend.shared.MailServiceInterface;
import com.foliocuts.backend.templates.HtmlTemplateOTPBuilder;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class MailService implements MailServiceInterface {

	private  final JavaMailSender mailSender;
	private final MailProperties mailProperties;

	@Override
	public void sendOtpEmail(String to, String otp) throws MessagingException {
		String htmlContent = HtmlTemplateOTPBuilder.buildOtpHtml(otp);
		MimeMessage message = mailSender.createMimeMessage();
		MimeMessageHelper helper = new MimeMessageHelper(message,true,"UTF-8");
		helper.setTo(to);
		helper.setSubject(String.format("your otp code  from %s", mailProperties.getApp()));
		helper.setText(htmlContent,true);
		helper.setFrom(mailProperties.getFrom());
		mailSender.send(message);

	}
}
