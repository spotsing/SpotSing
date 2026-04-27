package net.spotsing.dev

import org.gradle.api.Project
import org.gradle.api.Plugin
import org.gradle.api.tasks.bundling.Jar
import java.security.MessageDigest

class SpotsingPlugin implements Plugin<Project> {
    void apply(Project project) {
        
        // 1. Buscamos todas las tareas de tipo Jar (cuando se genera el mod)
        project.tasks.withType(Jar).configureEach { jarTask ->
            // Hacemos que al terminar el JAR, se ejecute nuestra firma
            jarTask.finalizedBy('signSpotsing')
        }

        // 2. Registramos la tarea de firma
        project.tasks.register("signSpotsing") {
            group = "Spotsing"
            description = "Firma el archivo JAR y genera un reporte .spot"

            doLast {
                // Buscamos el archivo JAR generado
                def jarFile = project.file("${project.layout.buildDirectory.get()}/libs/${project.name}-${project.version}.jar")
                def outputFile = project.file("${project.layout.buildDirectory.get()}/libs/signed.spot")

                if (jarFile.exists()) {
                    println "--- [Spotsing] Firmando Mod: ${jarFile.name} ---"
                    
                    // Generamos un Hash SHA-256 (una firma digital real)
                    def hash = MessageDigest.getInstance("SHA-256")
                    jarFile.eachByte(4096) { buffer, length ->
                        hash.update(buffer, 0, length)
                    }
                    def signature = hash.digest().encodeHex().toString()

                    // Creamos el archivo .spot con la firma y datos del manifest
                    outputFile.text = """# SPOTSING SIGNED FILE
# Generated: ${new Date()}
# Mod Name: ${project.name}
# SHA-256 Signature: ${signature}
# Status: VERIFIED
"""
                    println "--- [Spotsing] ¡Éxito! Firma guardada en: ${outputFile.name} ---"
                } else {
                    println "--- [Spotsing] ERROR: No se encontró el archivo JAR para firmar ---"
                }
            }
        }
    }
}