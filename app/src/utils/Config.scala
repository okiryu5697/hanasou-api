package app.utils

import scala.util.Properties

object Config:
  val port: Int = Properties.envOrElse("APP_PORT", "8080").toInt
  val env: String = Properties.envOrElse("APP_ENV", "dev")
