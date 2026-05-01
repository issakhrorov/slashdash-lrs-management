package dev.slashdash.lrs_client.constant

import java.time.Duration

object XapiConstants{
  val MAX_IDLE_GAP: Duration = Duration.ofMinutes(15)


  const val BLOCK_TYPE_CONTINUE = "continue"
  const val BLOCK_TYPE_STORYLINE = "storyline"
  const val BLOCK_TYPE_SLIDE = "slide"
}