package com.example.plugins

import io.ktor.server.application.Application
import io.ktor.server.application.install
import io.ktor.server.plugins.ratelimit.RateLimit
import io.ktor.server.plugins.ratelimit.RateLimitName
import io.ktor.server.plugins.ratelimit.RateLimiter
import kotlin.time.Duration.Companion.seconds

fun Application.configureRateLimit() {
    install(RateLimit) {

        // Static rate limiting globally
//        global {
//            rateLimiter(limit = 5, refillPeriod = 60.seconds)
//        }

        // Static rate limiting
        register(RateLimitName("public")) {
            rateLimiter(limit = 10, refillPeriod = 60.seconds)
        }


        // dynamic rate limiting
        register(RateLimitName("protected")) {
            rateLimiter(limit = 10, refillPeriod = 60.seconds)
            requestKey { call ->
                call.request.queryParameters["type"] ?: ""
            }
            requestWeight { call, key ->
                when (key) {
                    "admin" -> 2
                    else -> 1
                }
            }
        }

    }
}