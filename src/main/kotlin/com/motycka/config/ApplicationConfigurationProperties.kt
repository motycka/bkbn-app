package com.motycka.config

import org.springframework.boot.context.properties.ConfigurationProperties

@ConfigurationProperties(prefix = "application")
data class ApplicationConfigurationProperties(
    val downloadMaxCards: Int,
    val downloadDelayMs: Long,
)
