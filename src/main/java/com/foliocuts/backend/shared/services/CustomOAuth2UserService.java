package com.foliocuts.backend.shared.services;

import com.foliocuts.backend.enums.EUserStatus;
import com.foliocuts.backend.modules.auth.entities.User;
import com.foliocuts.backend.modules.auth.repositories.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.RandomStringUtils;
import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
import org.springframework.security.oauth2.core.user.DefaultOAuth2User;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.util.Map;

@Service
@Slf4j
@RequiredArgsConstructor
public class CustomOAuth2UserService  extends DefaultOAuth2UserService {

	private final UserRepository userRepository;

	private static final String ATT_EMAIL="email";
	private static final String ATT_NAME="name";

	@Override
	public OAuth2User loadUser(OAuth2UserRequest userRequest) {
		log.info(" >>> [CustomOAuth2serService] loading user for provider {}");
		try {
			OAuth2User oAuth2User = super.loadUser(userRequest);
			if (oAuth2User == null) {
				throw new IllegalStateException("Failed to load OAuth2 user");
			}
			String email = oAuth2User.getAttribute(ATT_EMAIL);
			if (email == null || email.isBlank()) {
				throw new IllegalStateException("Oauth2 did not provide an email");
			}

			User user = findOrCreateUser(oAuth2User,email);
			return new DefaultOAuth2User(
					user.getAuthorities(),
					buildUserAttributes(user),
					ATT_EMAIL
			);
		}catch (Exception e) {
			throw new RuntimeException("Failed to load OAuth2 user",e);
		}
	}

	private User findOrCreateUser(OAuth2User oAuth2User,String email) {
		return userRepository.findByEmail(email).orElseGet(() -> createNewUser(oAuth2User,email));
	}

	private User createNewUser(OAuth2User oAuth2User,String email) {
		String name = oAuth2User.getAttribute(ATT_NAME);

		log.info("Creating new user: email={}, name={}, ",email,name);

		User newUser = User.builder()
				.email(email)
				.password(RandomStringUtils.random(10, 0, 0, true, true, null, new SecureRandom()))
				.status(EUserStatus.ACTIVE)
				.fullName(name)
				.build();
		return userRepository.save(newUser);
	}

	private Map<String,Object> buildUserAttributes(User user){
		return Map.of(
				"id",user.getId(),
				"name",user.getRole(),
				ATT_EMAIL,user.getEmail()
		);
	}

}
