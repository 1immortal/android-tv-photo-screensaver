package com.zeldin.tvscreensaver.domain

/**
 * Pure playlist logic — unit-testable without Android framework.
 */
class SlideshowPlaylist(
    private var items: List<PhotoRef>,
    private val shuffle: Boolean,
    private val random: (Int) -> Int = { max -> (Math.random() * max).toInt() },
) {
    private var order: MutableList<Int> = mutableListOf()
    private var index: Int = -1

    init {
        rebuild()
    }

    fun size(): Int = items.size

    fun isEmpty(): Boolean = items.isEmpty()

    fun updateItems(newItems: List<PhotoRef>) {
        items = newItems
        rebuild()
    }

    fun next(): PhotoRef? {
        if (items.isEmpty()) return null
        index = (index + 1) % order.size
        if (index == 0 && shuffle && order.size > 1) {
            // reshuffle at wrap, keep current first to avoid immediate repeat if possible
            rebuild(preserveFirst = order[0])
            index = 0
        }
        return items[order[index]]
    }

    fun current(): PhotoRef? {
        if (items.isEmpty() || index < 0 || index >= order.size) return null
        return items[order[index]]
    }

    private fun rebuild(preserveFirst: Int? = null) {
        order = items.indices.toMutableList()
        if (shuffle && order.size > 1) {
            // Fisher–Yates
            for (i in order.lastIndex downTo 1) {
                val j = random(i + 1)
                val tmp = order[i]
                order[i] = order[j]
                order[j] = tmp
            }
            if (preserveFirst != null) {
                val pos = order.indexOf(preserveFirst)
                if (pos > 0) {
                    val tmp = order[0]
                    order[0] = order[pos]
                    order[pos] = tmp
                }
            }
        }
        index = -1
    }
}

object ManifestParser {
    private val IMAGE_EXT = setOf("jpg", "jpeg", "png", "webp", "gif", "bmp", "heic")

    fun isLikelyImageName(name: String): Boolean {
        val ext = name.substringAfterLast('.', "").lowercase()
        return ext in IMAGE_EXT
    }

    /**
     * Accepts newline-separated URLs, or a JSON array of strings.
     * Ignores blank lines and # comments. Rejects non-http(s) schemes.
     */
    fun parseHttpManifest(body: String): List<String> {
        val trimmed = body.trim()
        if (trimmed.isEmpty()) return emptyList()
        val candidates = if (trimmed.startsWith("[")) {
            parseJsonStringArray(trimmed)
        } else {
            trimmed.lineSequence()
                .map { it.trim() }
                .filter { it.isNotEmpty() && !it.startsWith("#") }
                .toList()
        }
        return candidates.filter { url ->
            val lower = url.lowercase()
            (lower.startsWith("https://") || lower.startsWith("http://")) &&
                !lower.startsWith("javascript:")
        }.distinct()
    }

    private fun parseJsonStringArray(raw: String): List<String> {
        // Minimal parser to avoid bringing a JSON dependency into unit tests' critical path.
        val inner = raw.removePrefix("[").removeSuffix("]").trim()
        if (inner.isEmpty()) return emptyList()
        val out = mutableListOf<String>()
        var i = 0
        while (i < inner.length) {
            while (i < inner.length && (inner[i].isWhitespace() || inner[i] == ',')) i++
            if (i >= inner.length) break
            if (inner[i] != '"') {
                // skip unexpected token
                while (i < inner.length && inner[i] != ',') i++
                continue
            }
            i++
            val sb = StringBuilder()
            while (i < inner.length && inner[i] != '"') {
                if (inner[i] == '\\' && i + 1 < inner.length) {
                    sb.append(inner[i + 1])
                    i += 2
                } else {
                    sb.append(inner[i])
                    i++
                }
            }
            if (i < inner.length && inner[i] == '"') i++
            out.add(sb.toString())
        }
        return out
    }
}
