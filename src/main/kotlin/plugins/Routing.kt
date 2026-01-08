package com.example.plugins

import io.ktor.http.HttpStatusCode
import io.ktor.resources.Resource
import io.ktor.server.application.*
import io.ktor.server.request.receive
import io.ktor.server.request.receiveChannel
import io.ktor.server.request.receiveNullable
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

        post("greet") {
            val text = call.receiveText()
            call.respondText("Hello $text!")
        }

        post("channel") {
            val channel = call.receiveChannel()
            val text = channel.readRemaining().readText()
            call.respondText(text)
        }

        post("upload") {
            val file = File("uploads/sample2.jpg").apply {
                parentFile?.mkdirs()
            }

            //Method 1
//            val byteArray = call.receive<ByteArray>()
//            file.writeBytes(byteArray)


            // Method 2
//            val stream = call.receiveStream()
//            FileOutputStream(file).use { outputStream ->
//                stream.copyTo(outputStream)
//            }


            //Method 3
            val channel = call.receiveChannel()
            channel.copyAndClose(file.writeChannel())


            call.respondText("Upload successful!")
        }

        post("product") {
            val product = call.receiveNullable<Product>() ?: return@post call.respond(HttpStatusCode.BadRequest)

            call.respond(product)
        }

    }
}


@Serializable
data class Product(
    val name: String,
    val category: String,
    val price: Int
)