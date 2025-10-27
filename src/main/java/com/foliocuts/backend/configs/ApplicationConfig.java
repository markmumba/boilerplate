package com.foliocuts.backend.configs;

import com.foliocuts.backend.enums.EUserStatus;
import com.foliocuts.backend.exceptions.UserNotActiveException;
import com.foliocuts.backend.modules.auth.entities.User;
import com.foliocuts.backend.modules.auth.repositories.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.domain.AuditorAware;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.util.AntPathMatcher;

@Configuration
@RequiredArgsConstructor
@EnableJpaAuditing(auditorAwareRef = "applicationAuditAware")
public class ApplicationConfig {
	private final UserRepository userRepository;
	private final ApplicationAuditAware applicationAuditAware;

	@Bean
	UserDetailsService userDetailsService(){
		return email -> {
			var user = userRepository.findByEmail(email)
					.orElseThrow(() -> new UsernameNotFoundException("User not found with email: " + email));
			if (user.getStatus() != EUserStatus.ACTIVE) {
				throw new UserNotActiveException("User is not active");
			}
			return  user;
		};
	}

	@Bean
	AntPathMatcher antPathMatcher() {return new AntPathMatcher();}

	@Bean
	PasswordEncoder passwordEncoder() {return new BCryptPasswordEncoder();}

	@Bean
	AuthenticationProvider authenticationProvider(){
		UserDetailsService userDetailsService = userDetailsService();
		DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider(userDetailsService);
		authProvider.setPasswordEncoder(passwordEncoder());
		authProvider.setHideUserNotFoundExceptions(false);
		authProvider.setPostAuthenticationChecks(user -> {
			if(user instanceof User) {
				User appUser = (User) user;
				if (appUser.getStatus() != EUserStatus.ACTIVE) {
					throw new UserNotActiveException("User with email: " + appUser.getEmail() + "Is not active");
				}
			}
		});
		return authProvider;
	}
	@Bean
	AuditorAware<String> auditorAware() {return applicationAuditAware;}

	@Bean
	AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception{
		return  config.getAuthenticationManager();
	}
}
