package com.example.plugins

import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.server.application.Application
import io.ktor.server.application.install
import io.ktor.server.plugins.requestvalidation.RequestValidationException
import io.ktor.server.plugins.statuspages.StatusPages
import io.ktor.server.plugins.statuspages.exception
import io.ktor.server.plugins.statuspages.statusFile
import io.ktor.server.response.respond
import io.ktor.server.response.respondText
import kotlin.collections.mapOf
import kotlin.to

fun Application.configureStatusPages() {
    install(StatusPages) {

        status(HttpStatusCode.TooManyRequests) {call, code ->
            val retryAfter = call.response.headers["Retry-After"]
            call.respondText(text = "status code $code: Too many requests! wait for $retryAfter seconds.")

        }

        exception<RequestValidationException> { call, cause ->
            call.respond(HttpStatusCode.BadRequest, mapOf("errors" to cause.reasons))
        }

        exception<Throwable> { call, cause ->
            call.respondText("500 ${cause.message}", status = HttpStatusCode.InternalServerError)
        }

        status(HttpStatusCode.Unauthorized) { call, code ->
            call.respondText("$code: you are not authorised to access this code", status = HttpStatusCode.Unauthorized)
        }

        status(HttpStatusCode.BadRequest) { call, code ->
            call.respondText("$code: please check your request body", status = HttpStatusCode.BadRequest)
        }

        statusFile(HttpStatusCode.BadRequest, filePattern = "error.html")

    }
}