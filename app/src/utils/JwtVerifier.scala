package app.utils

import com.nimbusds.jose.jwk.source.RemoteJWKSet
import com.nimbusds.jose.proc.{JWSAlgorithmFamilyJWSKeySelector, SecurityContext}
import com.nimbusds.jwt.proc.{ConfigurableJWTProcessor, DefaultJWTProcessor}
import com.nimbusds.jwt.SignedJWT
import com.nimbusds.jose.JWSAlgorithm
import java.net.URL
import java.util.Date

object JwtVerifier:
  private val jwksURL = new URL("https://auth.magic.link/.well-known/jwks.json")

  private val jwtProcessor: ConfigurableJWTProcessor[SecurityContext] =
    val proc = new DefaultJWTProcessor[SecurityContext]()
    val keySource = new RemoteJWKSet[SecurityContext](jwksURL)
    val selector  = new JWSAlgorithmFamilyJWSKeySelector[SecurityContext](JWSAlgorithm.Family.RSA, keySource)
    proc.setJWSKeySelector(selector)
    proc


  def verify(didToken: String): Either[String, SignedJWT] =
    try
      val jwt = SignedJWT.parse(didToken)
      val claims = jwtProcessor.process(jwt, null)
      if claims.getExpirationTime.before(new Date()) then Left("Token expired")
      else if claims.getIssuer != "https://auth.magic.link/" then Left("Invalid issuer")
      else Right(jwt)
    catch
      case e: Exception => Left(s"Verification failed: ${e.getMessage}")
