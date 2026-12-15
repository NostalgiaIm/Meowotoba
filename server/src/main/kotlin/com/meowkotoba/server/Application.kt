/**
 * 文件职责：组装 Ktor 插件、认证和 API 路由。
 *
 * 依赖：
 * - routes → 只负责 HTTP 参数和响应
 * - service → 业务流程边界
 * - repository → 数据持久化边界
 */
package com.meowkotoba.server

import com.auth0.jwt.JWT
import com.auth0.jwt.algorithms.Algorithm
import com.meowkotoba.server.config.JwtSettings
import com.meowkotoba.server.plugins.configureSerialization
import com.meowkotoba.server.routes.configureRoutes
import io.ktor.server.application.Application
import io.ktor.server.engine.embeddedServer
import io.ktor.server.application.install
import io.ktor.server.netty.Netty
import io.ktor.server.auth.Authentication
import io.ktor.server.auth.jwt.JWTCredential
import io.ktor.server.auth.jwt.jwt
import io.ktor.server.auth.jwt.JWTPrincipal
import io.ktor.server.plugins.calllogging.CallLogging
import io.ktor.server.plugins.cors.routing.CORS
import io.ktor.server.plugins.statuspages.StatusPages
import io.ktor.server.response.respond
import io.ktor.server.routing.routing
import io.ktor.http.HttpStatusCode
import java.util.Date

fun main() {
    embeddedServer(Netty, port = 8082, module = Application::module)
        .start(wait = true)
}

fun Application.module() {
    val jwtSettings = JwtSettings.from(environment.config)

    install(CallLogging)
    install(CORS) {
        anyHost()
    }
    install(StatusPages) {
        exception<Throwable> { call, cause ->
            call.respond(
                HttpStatusCode.InternalServerError,
                mapOf("error" to (cause.message ?: "internal_error")),
            )
        }
    }

    configureSerialization()

    install(Authentication) {
        jwt("jwt") {
            realm = jwtSettings.realm
            verifier(
                JWT.require(Algorithm.HMAC256(jwtSettings.secret))
                    .withIssuer(jwtSettings.issuer)
                    .withAudience(jwtSettings.audience)
                    .build(),
            )
            validate { credential: JWTCredential ->
                if (credential.payload.expiresAt?.after(Date()) == true) {
                    JWTPrincipal(credential.payload)
                } else {
                    null
                }
            }
        }
    }

    routing {
        configureRoutes()
    }
}
