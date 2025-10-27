package com.foliocuts.backend.shared;

import jakarta.mail.MessagingException;

public interface MailServiceInterface {
	public void sendOtpEmail(String to,String otp) throws MessagingException;
}
