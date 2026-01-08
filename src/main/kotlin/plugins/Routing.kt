package com.example.plugins

import io.ktor.resources.Resource
import io.ktor.server.application.*
import io.ktor.server.resources.delete
import io.ktor.server.resources.get
import io.ktor.server.response.*
import io.ktor.server.routing.*

fun Application.configureRouting() {
    routing {
        get("/") {
            call.respondText("Hello World!")
        }

        get("/blogs/{id}") {
            val id = call.parameters["id"]
            val q1 = call.queryParameters["q1"]
            val q2 = call.queryParameters["q2"]
            call.respondText("blogs created with id: $id with q1: $q1 and q2: $q2")
        }

        get(Regex(".+/test")) {
            call.respondText("this is test end point")
        }


        // api/v1/users
        // api/v2/users
        // api/v3/users

        get(Regex("/api(?<apiVersion>v[1-3])/users")) {
            val version = call.pathParameters["apiVersion"]
            call.respondText("version is $version")
        }


        get<Blogs> { blogs ->
            val sort = blogs.sort
            call.respondText { "blogs created with $sort" }
        }

        delete<Blogs.Blog> { blog ->
            val sort = blog.parent.sort
            val id = blog.id
            call.respondText { "blog deleted with id: $id and parent deleted: $sort" }
        }

    }
}


@Resource("Blogs")
class Blogs(val sort: String? = "new") {


    @Resource("/{id}")
    data class Blog(val parent: Blogs = Blogs(), val id: String)

}
