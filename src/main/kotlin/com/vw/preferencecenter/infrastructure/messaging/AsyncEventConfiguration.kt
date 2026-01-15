package com.vw.preferencecenter.infrastructure.messaging

import org.springframework.context.annotation.Configuration
import org.springframework.scheduling.annotation.EnableAsync

/**
 * Configuration to enable async event publishing.
 */
@Configuration
@EnableAsync
class AsyncEventConfiguration
