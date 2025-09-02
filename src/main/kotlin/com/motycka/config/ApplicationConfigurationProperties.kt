package com.motycka.config

import org.springframework.boot.context.properties.ConfigurationProperties

@ConfigurationProperties(prefix = "application")
data class ApplicationConfigurationProperties(
    val downloadDelayMs: Long,
)
