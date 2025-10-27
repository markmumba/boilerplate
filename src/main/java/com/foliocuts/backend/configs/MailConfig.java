package com.foliocuts.backend.configs;

import com.foliocuts.backend.configs.properties.MailProperties;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.JavaMailSenderImpl;
import org.springframework.stereotype.Component;

import java.util.Properties;

@Component
@RequiredArgsConstructor
@Slf4j
public class MailConfig {

	private final MailProperties mailProperties;

	@Bean
	JavaMailSender javaMailSender() {
		JavaMailSenderImpl sender= new JavaMailSenderImpl();
		sender.setHost(mailProperties.getHost());
		sender.setPort(mailProperties.getPort());
		sender.setUsername(mailProperties.getUsername());
		sender.setPassword(mailProperties.getPassword());

		Properties props = sender.getJavaMailProperties();
		props.put("mail.smtp.auth",mailProperties.isSmtpAuth());
		props.put("mail.smtp.starttls.enable",mailProperties.isStartTls());
		return sender;
	}
}
