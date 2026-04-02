package dev.slashdash.lrs_client.controller.course

import dev.slashdash.lrs_client.model.course.Course
import dev.slashdash.lrs_client.model.courseStructure.CourseModule
import dev.slashdash.lrs_client.model.stats.StudentStats
import dev.slashdash.lrs_client.model.xapi.LrsClientEntity
import dev.slashdash.lrs_client.repo.course.CourseRepo
import dev.slashdash.lrs_client.repo.courseStructure.CourseModuleRepo
import dev.slashdash.lrs_client.repo.enrollment.EnrollmentRepo
import dev.slashdash.lrs_client.repo.progress.CourseActivityProgressRepo
import dev.slashdash.lrs_client.repo.progress.CourseProgressRepo
import dev.slashdash.lrs_client.repo.stats.StudentStatsRepo
import dev.slashdash.lrs_client.repo.user.UserRepo
import dev.slashdash.lrs_client.repo.xapi.LrsClientRepository
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc
import org.springframework.http.MediaType
import org.springframework.test.context.ActiveProfiles
import org.springframework.test.context.DynamicPropertyRegistry
import org.springframework.test.context.DynamicPropertySource
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status
import org.testcontainers.containers.PostgreSQLContainer
import org.testcontainers.junit.jupiter.Container
import org.testcontainers.junit.jupiter.Testcontainers
import java.math.BigDecimal
import java.time.LocalDate
import java.time.OffsetDateTime
import java.util.UUID

@Testcontainers(disabledWithoutDocker = true)
@ActiveProfiles("test")
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.MOCK)
@AutoConfigureMockMvc
class CourseManagementControllerIntegrationTest @Autowired constructor(
  private val mockMvc: MockMvc,
  private val courseRepo: CourseRepo,
  private val courseModuleRepo: CourseModuleRepo,
  private val enrollmentRepo: EnrollmentRepo,
  private val userRepo: UserRepo,
  private val lrsClientRepository: LrsClientRepository,
  private val courseProgressRepo: CourseProgressRepo,
  private val courseActivityProgressRepo: CourseActivityProgressRepo,
  private val studentStatsRepo: StudentStatsRepo,
) {
  companion object {
    @Container
    @JvmField
    val postgres: PostgreSQLContainer<*> = PostgreSQLContainer("postgres:17").apply {
      withDatabaseName("lrs_management_test")
      withUsername("lrs_management")
      withPassword("lrs_management")
    }

    @JvmStatic
    @DynamicPropertySource
    fun registerProps(registry: DynamicPropertyRegistry) {
      registry.add("spring.datasource.url") { postgres.jdbcUrl }
      registry.add("spring.datasource.username") { postgres.username }
      registry.add("spring.datasource.password") { postgres.password }
      registry.add("lrs.url") { "veracity.example.com" }
      registry.add("uztelecom.base-url") { "http://localhost:9999" }
    }
  }

  @BeforeEach
  fun setup() {
    courseActivityProgressRepo.deleteAll()
    courseProgressRepo.deleteAll()
    enrollmentRepo.deleteAll()
    studentStatsRepo.deleteAll()
    userRepo.deleteAll()
    courseModuleRepo.deleteAll()
    courseRepo.deleteAll()
    lrsClientRepository.deleteAll()

    lrsClientRepository.save(
      LrsClientEntity().apply {
        id = UUID.randomUUID()
        name = "default"
        clientKey = "default"
        secretHash = "ignored"
        isActive = true
        createdAt = OffsetDateTime.now()
      }
    )

    courseRepo.save(
      Course().apply {
        id = 1L
        xapiId = "http://example.org/xapi/courses/course-1"
        modulesCount = 2
        progressPerModuleInPercent = BigDecimal("50.00")
      }
    )
    courseModuleRepo.saveAll(
      listOf(
        CourseModule().apply {
          xapiId = "http://example.org/xapi/courses/course-1/lessons/lesson-1"
          title = "Lesson 1"
          moduleOrder = 1
          lessonPartsCount = 2
          course = courseRepo.findById(1L).orElseThrow()
        },
        CourseModule().apply {
          xapiId = "http://example.org/xapi/courses/course-1/lessons/lesson-2"
          title = "Lesson 2"
          moduleOrder = 2
          lessonPartsCount = 1
          course = courseRepo.findById(1L).orElseThrow()
        }
      )
    )
  }

  @Test
  fun `enroll single creates student enrollment and initializes progress`() {
    mockMvc.perform(
      MockMvcRequestBuilders.post("/project/api/v1/course/enroll/single")
        .contentType(MediaType.APPLICATION_JSON)
        .content("""{"course_id":1,"user_id":100}""")
    )
      .andExpect(status().isOk)
      .andExpect(jsonPath("$.success").value(true))
      .andExpect(jsonPath("$.data.user_id").value(100))
      .andExpect(jsonPath("$.data.xapi_query.endpoint").value("https://veracity.example.com/xapi/"))

    val enrollment = enrollmentRepo.findFirstByStudentIdAndCourseId(100L, 1L)
    assert(enrollment != null)
    assert(courseProgressRepo.findByEnrollmentId(enrollment!!.id) != null)
    assert(courseActivityProgressRepo.findAllByEnrollmentId(enrollment.id).size == 2)
  }

  @Test
  fun `admin progress endpoint returns initialized progress`() {
    mockMvc.perform(
      MockMvcRequestBuilders.post("/project/api/v1/course/enroll/single")
        .contentType(MediaType.APPLICATION_JSON)
        .content("""{"course_id":1,"user_id":100}""")
    ).andExpect(status().isOk)

    mockMvc.perform(
      MockMvcRequestBuilders.post("/project/api/v1/course/admin")
        .contentType(MediaType.APPLICATION_JSON)
        .content("""{"course_id":1,"user_id":100}""")
    )
      .andExpect(status().isOk)
      .andExpect(jsonPath("$.success").value(true))
      .andExpect(jsonPath("$.data.course_id").value(1))
      .andExpect(jsonPath("$.data.user_id").value(100))
      .andExpect(jsonPath("$.data.progress.total_available_activities").value(2))
      .andExpect(jsonPath("$.data.progress.completed_activities").value(0))
  }

  @Test
  fun `student stats endpoint returns view when stats exist`() {
    mockMvc.perform(
      MockMvcRequestBuilders.post("/project/api/v1/course/enroll/single")
        .contentType(MediaType.APPLICATION_JSON)
        .content("""{"course_id":1,"user_id":100}""")
    ).andExpect(status().isOk)

    val student = userRepo.findById(100L).orElseThrow()
    studentStatsRepo.save(
      StudentStats().apply {
        this.student = student
        this.currentStreak = 1
        this.bestStreak = 1
        this.totalActiveDays = 1
        this.totalActivitiesCompleted = 0
      }
    )

    mockMvc.perform(
      MockMvcRequestBuilders.get("/project/api/v1/user-stats/100")
        .param("year", LocalDate.now().year.toString())
        .param("period", "1")
    )
      .andExpect(status().isOk)
      .andExpect(jsonPath("$.stats.current_streak").value(1))
      .andExpect(jsonPath("$.enrollments").isArray)
  }
}
