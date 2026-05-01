package dev.slashdash.lrs_client.service.parser

import com.fasterxml.jackson.databind.ObjectMapper
import com.fasterxml.jackson.module.kotlin.jacksonObjectMapper
import dev.slashdash.lrs_client.dto.block.BlockDto
import dev.slashdash.lrs_client.dto.block.LessonDto
import dev.slashdash.lrs_client.dto.block.ParseResponse
import org.springframework.stereotype.Service
import org.springframework.web.multipart.MultipartFile
import java.nio.charset.StandardCharsets
import java.util.Base64

@Service
class BlockParserService {
  val objectMapper: ObjectMapper = jacksonObjectMapper()

  fun parseIndexHtmlBlocks(
    indexHtml: MultipartFile,
  ): ParseResponse {
    val indexHtmlText = indexHtml.bytes.toString(StandardCharsets.UTF_8)
    val base64 = extractDeserializeBlob(indexHtmlText)
    val courseJson = String(Base64.getDecoder().decode(base64), StandardCharsets.UTF_8)
    val root = objectMapper.readTree(courseJson)

    val lessonsNode = root.path("course").path("lessons")
    val lessons = lessonsNode.map { lesson ->
      val items = lesson.path("items")
      val blocks = items.mapIndexed { i, it ->
        BlockDto(
          index = i + 1,
          id = it.path("id").asText(null),
          family = it.path("family").asText(null),
          variant = it.path("variant").asText(null),
          type = it.path("type").asText(null)
        )
      }
      LessonDto(
        lessonId = lesson.path("id").asText(null),
        title = lesson.path("title").asText(null),
        blockCount = blocks.size,
        blocks = blocks
      )
    }


    return ParseResponse(lessons = lessons)
  }

  private fun extractDeserializeBlob(html: String): String {
    val regex = Regex("""deserialize\("([A-Za-z0-9+/=]+)"\)""")
    val match = regex.find(html) ?: error("deserialize(\"...\") blob not found")
    return match.groupValues[1]
  }


}