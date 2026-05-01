package dev.slashdash.lrs_client.service.courseStructure

import dev.slashdash.lrs_client.exception.CustomBadRequestException
import dev.slashdash.lrs_client.exception.LoggedError
import dev.slashdash.lrs_client.model.courseStructure.CourseModule
import org.springframework.stereotype.Service
import org.w3c.dom.Element
import org.w3c.dom.NodeList
import java.io.File
import javax.xml.parsers.DocumentBuilderFactory

@Service
class TincanParserService {
  private val docBuilder = DocumentBuilderFactory.newInstance().newDocumentBuilder()

  fun extractModuleInfo(destDir: File, courseId: Long): XapiParsedInfo {
    val activities = mutableListOf<CourseModule>()

    val activityNodes = getActivityNodes(destDir)
    var xapiCourseId = ""

    for (i in 0 until activityNodes.length) {
      val node = activityNodes.item(i)
      if (node is Element) {
        val type = node.getAttribute(TincanFormatConstants.ACTIVITY_TYPE)
        val id = node.getAttribute(TincanFormatConstants.ACTIVITY_URL_AS_ID)

        // Modules are activities with type ending in "/module"
        if (type != TincanFormatConstants.TINCAN_MODULE_TYPE) {
          if (type == TincanFormatConstants.TINCAN_COURSE_TYPE) {
            xapiCourseId = id
          }
          continue
        }

        val name = extractModuleName(node)
        // Sections are not considered modules
        if (TincanFormatConstants.TINCAN_SECTION_PREFIX in name) continue

        val descriptionElements = node.getElementsByTagName(TincanFormatConstants.DESCRIPTION_TAG)
        val descriptionNode = descriptionElements.item(0)?.textContent?.trim()

        activities += CourseModule().apply {
          xapiId = id
          title = name
          description = descriptionNode
        }
      }
    }

    return XapiParsedInfo(activities, xapiCourseId)
  }

  fun extractCourseStructure(destDir: File, courseId: Long): List<XapiModuleDTO> {
    val activities = mutableListOf<XapiModuleDTO>()

    val activityNodes = getActivityNodes(destDir)

    var curSection: XapiModuleDTO? = null

    for (i in 0 until activityNodes.length) {
      val node = activityNodes.item(i)
      if (node is Element) {
        val type = node.getAttribute(TincanFormatConstants.ACTIVITY_TYPE)
        if (type != TincanFormatConstants.TINCAN_MODULE_TYPE) {
          continue
        }

        val name = extractModuleName(node)
        val descriptionElements = node.getElementsByTagName(TincanFormatConstants.DESCRIPTION_TAG)
        val descriptionNode = descriptionElements.item(0)?.textContent?.trim()

        var children: List<XapiModuleDTO>? = null
        val activityType = if (TincanFormatConstants.TINCAN_SECTION_PREFIX in name) {
          children = mutableListOf()
          ActivityType.SECTION
        } else {
          ActivityType.MODULE
        }

        val activity = XapiModuleDTO(
          title = name,
          description = descriptionNode,
          activityType = activityType,
          children = children
        )

        if (activityType == ActivityType.SECTION) {
          curSection = activity
          activities.add(curSection)
        } else {
          if (curSection != null) {
            (curSection.children as MutableList).add(activity)
          } else {
            activities.add(activity)
          }
        }
      }
    }

    return activities
  }

  private fun getActivityNodes(destDir: File): NodeList {
    val file = destDir.listFiles()?.firstOrNull { it.name == "tincan.xml" }
      ?: throw LoggedError(CustomBadRequestException("tincan.xml not found in ${destDir.path}"))
    val doc = docBuilder.parse(file)
    doc.documentElement.normalize()

    return doc.getElementsByTagName(TincanFormatConstants.ACTIVITY)
  }

  private fun extractModuleName(node: Element): String {
    val nameElements = node.getElementsByTagName(TincanFormatConstants.NAME_TAG)
    if (nameElements.length == 0) {
      throw LoggedError(CustomBadRequestException("Module name is missing in the XML file."))
    }

    val nameNode = nameElements.item(0)
    return nameNode?.textContent
      ?.trim()
      ?.replace(Regex("/[^/]+$"), "")
      ?: throw LoggedError(CustomBadRequestException("Module name is missing in the XML file."))
  }

  private class TincanFormatConstants {
    companion object {
      const val TINCAN_MODULE_TYPE = "http://adlnet.gov/expapi/activities/module"
      const val TINCAN_COURSE_TYPE = "http://adlnet.gov/expapi/activities/course"
      const val TINCAN_SECTION_PREFIX = "/section"
      const val DESCRIPTION_TAG = "description"
      const val NAME_TAG = "name"
      const val ACTIVITY_URL_AS_ID = "id"
      const val ACTIVITY_TYPE = "type"
      const val ACTIVITY = "activity"
    }
  }
}

enum class ActivityType(val value: String) {
  COURSE("course"),
  MODULE("module"),
  SECTION("section")
  ;

  companion object {
    fun fromValue(value: String): ActivityType {
      return values().firstOrNull { it.value == value }
        ?: throw LoggedError(CustomBadRequestException("Unknown ActivityType value: $value"))
    }
  }
}

data class XapiParsedInfo(
  val modules: List<CourseModule>,
  val xapiCourseId: String
)

data class XapiModuleDTO(
  val title: String,
  val description: String?,
  val activityType: ActivityType,
  val children: List<XapiModuleDTO>? = null
)

