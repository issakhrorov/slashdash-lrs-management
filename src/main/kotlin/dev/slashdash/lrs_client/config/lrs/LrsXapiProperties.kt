package dev.slashdash.lrs_client.config.lrs

import org.springframework.boot.context.properties.ConfigurationProperties

@ConfigurationProperties(prefix = "lrs.xapi")
class LrsXapiProperties {
  var enrollmentTokenSeconds: Long = 157680000
}

