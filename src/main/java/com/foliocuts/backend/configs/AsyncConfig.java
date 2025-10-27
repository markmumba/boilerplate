package com.foliocuts.backend.configs;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.concurrent.Executor;
import java.util.concurrent.ThreadPoolExecutor;

@Configuration
@EnableAsync
@RequiredArgsConstructor
public class AsyncConfig {
	private final static String TASK_THREAD_NAME_PREFIX = "ASYNC-TASK-";

	private final static int EMAIL_CORE_POOL_SIZE=2;
	private final static int EMAIL_MAX_POOL_SIZE=5;
	private final static int EMAIL_QUEUE_CAPACITY=10;
	private final static String EMAIL_THREAD_NAME_PREFIX= "EMAIL-TASK-";


	@Bean(name = "emailExecutor")
	Executor emailExecutor() {
		ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
		executor.setCorePoolSize(EMAIL_CORE_POOL_SIZE);
		executor.setMaxPoolSize(EMAIL_MAX_POOL_SIZE);
		executor.setQueueCapacity(EMAIL_QUEUE_CAPACITY);
		executor.setThreadNamePrefix(EMAIL_THREAD_NAME_PREFIX);

		executor.initialize();
		return executor;
	}
}
