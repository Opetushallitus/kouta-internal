package fi.oph.kouta.internal.util

import fi.vm.sade.javautils.nio.cas.CasConfig

import java.util.concurrent.TimeUnit
import scala.concurrent.duration.FiniteDuration

object ScalaCasConfig {
  def apply(
      username: String,
      password: String,
      casUrl: String,
      serviceUrl: String,
      csrf: String,
      callerId: String,
      serviceUrlSuffix: String,
      jSessionName: String,
      requestTimeout: Option[FiniteDuration] = None
  ): CasConfig = {

    val builder = new CasConfig.CasConfigBuilder(
      username,
      password,
      casUrl,
      serviceUrl,
      csrf,
      callerId,
      serviceUrlSuffix
    ).setJsessionName(jSessionName)
    requestTimeout.foreach(t => builder.requestTimeout(TimeUnit.MILLISECONDS, t.toMillis))
    builder.build()
  }
}
