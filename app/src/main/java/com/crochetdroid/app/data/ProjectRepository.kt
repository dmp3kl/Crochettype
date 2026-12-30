package com.crochetdroid.app.data

import android.content.Context
import com.crochetdroid.app.model.CrochetProject
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File
import java.util.UUID

class ProjectRepository(context: Context) {

    private val projectsDir = File(context.filesDir, "projects").apply { mkdirs() }
    private val seedMarker = File(projectsDir, ".seeded_v1")

    private val json = Json {
        prettyPrint = true
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    fun loadAll(): List<CrochetProject> {
        seedIfNeeded()
        return projectsDir
            .listFiles { f -> f.isFile && f.extension == "json" }
            ?.mapNotNull { file ->
                runCatching { json.decodeFromString<CrochetProject>(file.readText()) }.getOrNull()
            }
            ?.sortedByDescending { it.updatedAt }
            ?: emptyList()
    }

    fun loadById(id: String): CrochetProject? {
        seedIfNeeded()
        val file = fileFor(id)
        if (!file.exists()) return null
        return runCatching { json.decodeFromString<CrochetProject>(file.readText()) }.getOrNull()
    }

    fun save(project: CrochetProject): CrochetProject {
        val updated = project.copy(updatedAt = System.currentTimeMillis())
        val target = fileFor(updated.id)
        val tmp = File(projectsDir, "${updated.id}.json.tmp")
        tmp.writeText(json.encodeToString(updated))
        if (!tmp.renameTo(target)) {
            target.writeText(json.encodeToString(updated))
            tmp.delete()
        }
        return updated
    }

    fun duplicate(project: CrochetProject): CrochetProject {
        val copy = project.copy(
            id = UUID.randomUUID().toString(),
            name = "${project.name} (copia)",
            createdAt = System.currentTimeMillis(),
            updatedAt = System.currentTimeMillis()
        )
        return save(copy)
    }

    fun delete(id: String) {
        fileFor(id).delete()
    }

    fun exportProjectJson(project: CrochetProject): String = json.encodeToString(project)

    fun importProjectJson(rawJson: String): Result<CrochetProject> = runCatching {
        val parsed = json.decodeFromString<CrochetProject>(rawJson)
        save(parsed.copy(id = UUID.randomUUID().toString()))
    }

    private fun seedIfNeeded() {
        if (seedMarker.exists()) return
        val existing = projectsDir.listFiles { f -> f.isFile && f.extension == "json" }
        if (existing.isNullOrEmpty()) {
            StarterTemplates.all().forEach { save(it) }
        }
        seedMarker.writeText("ok")
    }

    private fun fileFor(id: String): File = File(projectsDir, "$id.json")
}
