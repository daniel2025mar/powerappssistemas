package com.example.powerappssistemas

import kotlinx.serialization.encodeToString
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.json.Json
import java.io.File

object LicenseRepository {
    private val file = File("licenses.json")
    private val licenses = mutableListOf<License>()

    init {
        if (file.exists()) {
            try {
                val text = file.readText()
                if (text.isNotBlank()) {
                    val loaded = Json.decodeFromString<List<License>>(text)
                    licenses.addAll(loaded)
                    println("✅ ${licenses.size} licenças carregadas do arquivo.")
                }
            } catch (e: Exception) {
                println("⚠️ Erro ao carregar licenças: ${e.message}")
            }
        } else {
            println("📦 Nenhum arquivo encontrado, gerando novas licenças...")
            generateInitialLicenses()
        }
    }

    private fun generateKey(): String {
        val num6 = (100000..999999).random()
        val num2 = (10..99).random()
        return "PA${num6}A.${num2}X"
    }

    private fun generateInitialLicenses() {
        // Gera 20 licenças FREE
        repeat(20) { i ->
            licenses.add(
                License(
                    email = "user${i + 1}@free.com",
                    key = generateKey(),
                    type = LicenseType.FREE
                )
            )
        }

        // Gera 100 licenças PRO
        repeat(100) { i ->
            licenses.add(
                License(
                    email = "user${i + 1}@pro.com",
                    key = generateKey(),
                    type = LicenseType.PRO
                )
            )
        }

        saveToFile()
        println("✅ Licenças iniciais criadas e salvas em ${file.absolutePath}")
    }

    fun addLicense(license: License) {
        licenses.add(license)
        saveToFile()
    }

    fun getLicenseByKey(key: String): License? =
        licenses.find { it.key.equals(key, ignoreCase = true) }

    fun getAll(): List<License> = licenses.toList()

    private fun saveToFile() {
        try {
            val json = Json.encodeToString(licenses)
            file.writeText(json)
            println("💾 Licenças salvas no arquivo ${file.absolutePath}")
        } catch (e: Exception) {
            println("⚠️ Erro ao salvar licenças: ${e.message}")
        }
    }
}
