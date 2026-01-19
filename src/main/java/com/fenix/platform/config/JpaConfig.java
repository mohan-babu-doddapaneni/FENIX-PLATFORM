package com.fenix.platform.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

/**
 * Configuration for JPA auditing (automatic timestamps).
 */
@Configuration
@EnableJpaAuditing
public class JpaConfig {
}
