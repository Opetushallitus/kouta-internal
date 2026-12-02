package fi.oph.kouta.internal.integration.fixture

import fi.oph.kouta.internal.domain.oid.{HakukohdeOid, HakukohderyhmaOid}
import fi.oph.kouta.internal.MockSecurityContext
import fi.oph.kouta.internal.client.HakukohderyhmaClient
import fi.oph.kouta.internal.security._
import fi.oph.kouta.internal.servlet.AuthServlet

import scala.concurrent.Future

class HakukohderyhmaClientMock() extends HakukohderyhmaClient {
  override def getHakukohteet(oid: HakukohderyhmaOid): Future[Seq[HakukohdeOid]] = {
    oid match {
      case HakukohderyhmaOid("testOid") => Future.successful(Seq())
      case HakukohderyhmaOid("1.2.246.562.28.00000000001") =>
        Future.successful(Seq(HakukohdeOid("1.2.246.562.20.00000000000000000002")))
      case HakukohderyhmaOid("1.2.246.562.28.00000000002") =>
        Future.successful(
          Seq(HakukohdeOid("1.2.246.562.20.00000000000000000001"), HakukohdeOid("1.2.246.562.20.00000000000000000003"))
        )
      case HakukohderyhmaOid("1.2.246.562.28.00000000003") => Future.successful(Seq())
      case _                                               => Future.failed(new RuntimeException(s"Hakukohderyhmas not found for oid: $oid"))
    }
  }
}

trait AuthFixture {
  this: KoutaIntegrationSpec =>

  val authPath    = "/auth"
  val loginPath   = s"$authPath/login"
  val sessionPath = s"$authPath/session"

  val casUrl = "testCasUrl"

  val securityContext: SecurityContext           = MockSecurityContext(casUrl, serviceIdentifier, defaultAuthorities)
  val hakukohderyhmaClient: HakukohderyhmaClient = new HakukohderyhmaClientMock()
  val sessionService                             = new CasSessionService(securityContext, sessionDAO)

  addServlet(new AuthServlet(sessionService), authPath)

  def getSessionFromCookies(cookies: String) = {
    "session=[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}".r
      .findFirstIn(cookies)
      .map(s => s.replace("session=", ""))
  }
}
