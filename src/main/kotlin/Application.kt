package com.example.powerappssistemas

import io.ktor.server.application.*
import io.ktor.server.engine.*
import io.ktor.server.netty.*
import io.ktor.server.routing.*
import io.ktor.server.response.*
import io.ktor.server.request.*
import io.ktor.server.plugins.contentnegotiation.*
import io.ktor.serialization.kotlinx.json.*
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.Json
import io.ktor.http.ContentType

// 🔹 Requests
@kotlinx.serialization.Serializable
data class LicenseRequest(
    val email: String,
    val key: String,
    val type: String // "FREE" ou "PRO"
)

@kotlinx.serialization.Serializable
data class LicencaRequest(val email: String)

// 🔹 Função para gerar licenças PRO
fun generateProLicenses(count: Int = 100): List<License> {
    val licenses = mutableListOf<License>()
    for (i in 1..count) {
        val num6 = (100000..999999).random()
        val num2 = (10..99).random()
        val key = "PA${num6}A.${num2}X"
        val email = "user$i@pro.com"
        licenses.add(License(email, key, LicenseType.PRO))
    }
    return licenses
}

// 🔹 Main
fun main() {
    // Porta dinâmica do Render
    val port = System.getenv("PORT")?.toInt() ?: 9090

    // Adiciona licença FREE inicial se não existir
    if (LicenseRepository.getAll().isEmpty()) {
        LicenseRepository.addLicense(License("user1@test.com", "FREE123", LicenseType.FREE))
    }

    // Gera automaticamente 100 licenças PRO
    val proLicenses = generateProLicenses(100)
    proLicenses.forEach { LicenseRepository.addLicense(it) }

    // Inicializa servidor Ktor
    embeddedServer(Netty, port = port, host = "0.0.0.0") {
        module()
    }.start(wait = true)
}

// 🔹 Module Ktor
fun Application.module() {
    install(ContentNegotiation) {
        json()
    }

    routing {
        get("/") {
            call.respondText("""
                <!DOCTYPE html>
                <html lang="pt-br">
                <head>
                    <meta charset="UTF-8">
                    <title>Servidor de Licenças</title>
                    <style>
                        body {
                            display: flex;
                            justify-content: center;
                            align-items: center;
                            height: 100vh;
                            margin: 0;
                            font-family: Arial, sans-serif;
                            background-color: black;
                            color: white;
                        }
                        h1 { font-size: 2em; }
                    </style>
                </head>
                <body>
                    <h1>Servidor em teste ✅</h1>
                </body>
                </html>
            """.trimIndent(), ContentType.Text.Html)
        }

        get("/free") {
            val key = call.request.queryParameters["key"] ?: ""
            val license = LicenseRepository.getLicenseByKey(key)
            if (license == null || license.type != LicenseType.FREE) {
                call.respondText("Função disponível somente para licença FREE ❌")
            } else {
                call.respondText("Acesso à função FREE concedido ✅")
            }
        }

        get("/pro") {
            val key = call.request.queryParameters["key"] ?: ""
            val license = LicenseRepository.getLicenseByKey(key)
            if (license == null || license.type != LicenseType.PRO) {
                call.respondText("Função disponível somente para licença PRO ❌")
            } else {
                call.respondText("Acesso à função PRO concedido ✅")
            }
        }

        post("/license") {
            try {
                val licenseRequest = call.receive<LicenseRequest>()
                val type = LicenseType.valueOf(licenseRequest.type.uppercase())

                val newLicense = License(
                    email = licenseRequest.email,
                    key = licenseRequest.key,
                    type = type
                )

                LicenseRepository.addLicense(newLicense)
                call.respondText("Licença criada com sucesso ✅")
            } catch (e: Exception) {
                call.respondText("Erro ao criar licença: ${e.message}")
            }
        }

        get("/licenses") {
            val list = LicenseRepository.getAll()
            val json = Json.encodeToString(ListSerializer(License.serializer()), list)
            call.respondText(json, ContentType.Application.Json)
        }

        post("/obterLicenca") {
            val request = call.receive<LicencaRequest>()
            val license = LicenseRepository.getAll().find { it.email == request.email }

            if (license != null) {
                call.respond(license)
            } else {
                val freeLicense = License(request.email, "FREE-${(100000..999999).random()}", LicenseType.FREE)
                LicenseRepository.addLicense(freeLicense)
                call.respond(freeLicense)
            }
        }
    }
}
