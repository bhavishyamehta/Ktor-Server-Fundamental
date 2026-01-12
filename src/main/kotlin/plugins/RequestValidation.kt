package com.example.plugins

import io.ktor.server.application.*
import io.ktor.server.plugins.requestvalidation.*

fun Application.configureRequestValidation() {

    install(RequestValidation) {
        validate<String> { bodyText ->
            if (!bodyText.startsWith("Hello"))
                ValidationResult.Invalid("Body text should start with 'Hello'")
            else ValidationResult.Valid
        }

        validate<Product> { body ->
            if (body.name.isNullOrBlank()) ValidationResult.Invalid("Invalid product name")
            else if (body.price == null || body.price <= 0) ValidationResult.Invalid("Invalid price")
            else if (body.category.isNullOrBlank()) ValidationResult.Invalid("Invalid category name")
            else ValidationResult.Valid
        }
    }
}