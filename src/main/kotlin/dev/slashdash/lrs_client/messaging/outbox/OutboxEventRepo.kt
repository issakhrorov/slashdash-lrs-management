package dev.slashdash.lrs_client.messaging.outbox

import java.time.Instant
import jakarta.persistence.LockModeType
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Lock
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param

interface OutboxEventRepo : JpaRepository<OutboxEvent, Long> {
  @Lock(LockModeType.PESSIMISTIC_WRITE)
  @Query(
    "select o from OutboxEvent o " +
      "where o.status in :statuses and o.nextAttemptAt <= :now " +
      "order by o.id asc"
  )
  fun findReadyForPublish(
    @Param("statuses") statuses: List<OutboxStatus>,
    @Param("now") now: Instant,
  ): List<OutboxEvent>

  fun countByStatusIn(statuses: Collection<OutboxStatus>): Long

  fun countByStatus(status: OutboxStatus): Long

  @Query(
    "select min(o.createdAt) from OutboxEvent o " +
      "where o.status in :statuses and o.nextAttemptAt <= :now"
  )
  fun findOldestReadyCreatedAt(
    @Param("statuses") statuses: Collection<OutboxStatus>,
    @Param("now") now: Instant,
  ): Instant?
}
