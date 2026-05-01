package dev.slashdash.lrs_client.dto.block

data class BlockDto(
  val index: Int,
  val id: String?,
  val family: String?,
  val variant: String?,
  val type: String?
)

data class LessonDto(
  val lessonId: String?,
  val title: String?,
  val blockCount: Int,
  val blocks: List<BlockDto>
)

data class ParseResponse(
  val lessons: List<LessonDto>,
)

