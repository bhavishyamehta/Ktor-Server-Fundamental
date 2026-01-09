package com.example.plugins

import io.ktor.http.HttpStatusCode
import io.ktor.http.content.PartData
import io.ktor.http.content.forEachPart
import io.ktor.http.content.streamProvider
import io.ktor.resources.Resource
import io.ktor.server.application.*
import io.ktor.server.request.receive
import io.ktor.server.request.receiveChannel
import io.ktor.server.request.receiveMultipart
import io.ktor.server.request.receiveNullable
import io.ktor.server.request.receiveParameters
import io.ktor.server.request.receiveStream
import io.ktor.server.request.receiveText
import io.ktor.server.resources.delete
import io.ktor.server.resources.get
import io.ktor.server.response.*
import io.ktor.server.routing.*
import io.ktor.util.cio.writeChannel
import io.ktor.utils.io.copyAndClose
import io.ktor.utils.io.copyTo
import io.ktor.utils.io.jvm.javaio.copyTo
import io.ktor.utils.io.readRemaining
import io.ktor.utils.io.readText
import kotlinx.serialization.Serializable
import java.io.File
import java.io.FileOutputStream

fun Application.configureRouting() {
    routing {
        get("/") {
            call.respondText("Hello World!")
        }

        post("checkout") {
            val formData = call.receiveParameters()
            val productId = formData["productId"] ?: ""
            val quantity = formData["quantity"] ?: ""
            call.respondText {
                "order placed successfully: $quantity, with product: $productId"
            }

        }

        post("multipartData"){
            val data = call.receiveMultipart(formFieldLimit = 1024*1024*100)

            val fields = mutableMapOf<String,MutableList<String>>()


            data.forEachPart {part ->

                when(part){
                    is PartData.FormItem ->{
                        val key = part.name ?: return@forEachPart
                        fields.getOrPut(key){ mutableListOf() }.add(part.value)
                        part.dispose()
                    }
                    is PartData.FileItem -> {
                        val key = part.name ?: return@forEachPart
                        val fileName = part.originalFileName ?: return@forEachPart
                        fields.getOrPut(key){ mutableListOf() }.add(fileName)

                        val file = File("uploads/$fileName").apply { parentFile?.mkdirs() }
                        part.provider().copyAndClose(file.writeChannel())
                        part.dispose()
                    }
                    else -> {}
                }

            }
            call.respond("Form fields: $fields")

        }




    }
}

