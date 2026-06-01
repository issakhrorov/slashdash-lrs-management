package dev.slashdash.lrs_client.infrastructure.config.lrs

import org.springframework.boot.context.properties.ConfigurationProperties

@ConfigurationProperties(prefix = "lrs.jwt")
class LrsJwtProperties {
  var secret: String = "change-me-in-production"
  var issuer: String = "lrs-service"
}

