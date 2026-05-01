package dev.slashdash.lrs_client.dto.parse


data class StorylineObjectDto(
  val objectId: String?,
  val kind: String?,
  val name: String?,
  val text: String?,
  val x: Int?,
  val y: Int?,
  val width: Int?,
  val height: Int?
)

data class StorylineLayerDto(
  val layerId: String?,
  val isBaseLayer: Boolean,
  val objectCount: Int,
  val objects: List<StorylineObjectDto>
)

data class StorylineSlideDto(
  val sceneIndex: Int,
  val sceneTitle: String?,
  val slideId: String?,
  val slideTitle: String?,
  val navIndex: Int?,
  val lmsId: String?,
  val layerCount: Int,
  val layers: List<StorylineLayerDto>
)
