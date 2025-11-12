package org.iot.coursework.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;

/**
 * Enable asynchronous method execution for observers
 * proxyTargetClass=true forces CGLib proxies instead of JDK dynamic proxies
 * This allows injecting concrete classes instead of just interfaces
 */
@Configuration
@EnableAsync(proxyTargetClass = true)
public class AsyncConfig {
}

