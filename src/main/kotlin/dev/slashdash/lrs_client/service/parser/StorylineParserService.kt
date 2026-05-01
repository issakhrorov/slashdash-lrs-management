package dev.slashdash.lrs_client.service.parser

import com.fasterxml.jackson.databind.JsonNode
import com.fasterxml.jackson.databind.ObjectMapper
import com.fasterxml.jackson.module.kotlin.jacksonObjectMapper
import dev.slashdash.lrs_client.dto.parse.StorylineLayerDto
import dev.slashdash.lrs_client.dto.parse.StorylineObjectDto
import dev.slashdash.lrs_client.dto.parse.StorylineSlideDto
import org.springframework.stereotype.Service
import org.springframework.web.multipart.MultipartFile
import java.nio.charset.StandardCharsets

@Service
class StorylineParserService {
  private val objectMapper: ObjectMapper = jacksonObjectMapper()

  fun parseStoryline(
    dataJs: MultipartFile,
  ): List<StorylineSlideDto> {
    val js = dataJs.bytes.toString(StandardCharsets.UTF_8)
    val storylineJson = extractStorylineJson(js)
    val root = objectMapper.readTree(storylineJson)

    val slides = mutableListOf<StorylineSlideDto>()
    val scenes = root.path("scenes")

    scenes.forEachIndexed { sceneIndex, scene ->
      val sceneTitle = scene.path("title").asText(null)
      val lmsId = scene.path("lmsId").asText(null)

      if(lmsId.isNullOrBlank()) return@forEachIndexed

      scene.path("slides").forEach { slide ->
        val layers = slide.path("slideLayers").map { layer ->
          val objects = extractObjects(layer.path("objects"))
          StorylineLayerDto(
            layerId = layer.path("id").asText(null),
            isBaseLayer = layer.path("isBaseLayer").asBoolean(false),
            objectCount = objects.size,
            objects = objects
          )
        }

        slides += StorylineSlideDto(
          sceneIndex = sceneIndex,
          sceneTitle = sceneTitle,
          slideId = slide.path("id").asText(null),
          slideTitle = htmlToText(slide.path("title").asText(null)),
          navIndex = slide.path("navIndex").takeIf { !it.isMissingNode }?.asInt(),
          lmsId = slide.path("lmsId").asText(null),
          layerCount = layers.size,
          layers = layers
        )
      }
    }


    return slides
  }

  private fun extractObjects(objectsNode: JsonNode): List<StorylineObjectDto> {
    val result = mutableListOf<StorylineObjectDto>()

    objectsNode.forEach { obj ->
      result += StorylineObjectDto(
        objectId = obj.path("id").asText(null),
        kind = obj.path("kind").asText(null),
        name = obj.path("name").asText(null),
        text = extractObjectText(obj),
        x = obj.path("xPos").takeIf { !it.isMissingNode }?.asInt(),
        y = obj.path("yPos").takeIf { !it.isMissingNode }?.asInt(),
        width = obj.path("width").takeIf { !it.isMissingNode }?.asInt(),
        height = obj.path("height").takeIf { !it.isMissingNode }?.asInt()
      )

      // scrollarea contains nested objects; parse them too
      if (obj.path("kind").asText() == "scrollarea" && obj.path("objects").isArray) {
        result += extractObjects(obj.path("objects"))
      }
    }

    return result
  }

  private fun extractObjectText(obj: JsonNode): String? {
    val candidates = mutableListOf<String>()

    val vectorAlt = obj.path("data").path("vectorData").path("altText").asText("")
    if (vectorAlt.isNotBlank()) candidates += vectorAlt

    val textDataAlt = obj.path("data").path("textdata").path("altText").asText("")
    if (textDataAlt.isNotBlank()) candidates += textDataAlt

    obj.path("textLib").forEach { textNode ->
      val vectorText = textNode.path("vectortext")
      if (!vectorText.isMissingNode && !vectorText.isNull) {
        candidates += vectorText.toString()
      }
    }

    return candidates
      .map { it.trim() }
      .filter { it.isNotBlank() }
      .distinct()
      .joinToString(" | ")
      .ifBlank { null }
  }

  private fun extractStorylineJson(js: String): String {
    val startMarker = "window.globalProvideData('data', '"
    val start = js.indexOf(startMarker)
    require(start >= 0) { "Storyline data wrapper not found in data.js" }

    val from = start + startMarker.length
    var i = from
    val out = StringBuilder()

    while (i < js.length) {
      val ch = js[i]
      if (ch == '\'' && js.getOrNull(i - 1) != '\\') {
        break
      }
      out.append(ch)
      i++
    }

    require(i < js.length) { "Could not find end of Storyline data string" }
    return unescapeJsSingleQuotedString(out.toString())
  }

  private fun unescapeJsSingleQuotedString(value: String): String {
    val out = StringBuilder()
    var i = 0
    while (i < value.length) {
      val ch = value[i]
      if (ch != '\\') {
        out.append(ch)
        i++
        continue
      }

      require(i + 1 < value.length) { "Invalid escape at end of JS string" }
      when (val next = value[i + 1]) {
        '\\' -> {
          out.append('\\')
          i += 2
        }

        '\'' -> {
          out.append('\'')
          i += 2
        }

        '"' -> {
          out.append('"')
          i += 2
        }

        'n' -> {
          out.append('\n')
          i += 2
        }

        'r' -> {
          out.append('\r')
          i += 2
        }

        't' -> {
          out.append('\t')
          i += 2
        }

        'b' -> {
          out.append('\b')
          i += 2
        }

        'f' -> {
          out.append('\u000C')
          i += 2
        }

        'u' -> {
          require(i + 5 < value.length) { "Invalid unicode escape" }
          val hex = value.substring(i + 2, i + 6)
          out.append(hex.toInt(16).toChar())
          i += 6
        }

        else -> {
          out.append(next)
          i += 2
        }
      }
    }
    return out.toString()
  }

  private fun htmlToText(html: String?): String? {
    if (html.isNullOrBlank()) return null
    return html
      .replace(Regex("<[^>]+>"), " ")
      .replace("&nbsp;", " ")
      .replace("&#39;", "'")
      .replace("&quot;", "\"")
      .replace("&amp;", "&")
      .replace(Regex("\\s+"), " ")
      .trim()
      .ifBlank { null }
  }

}