package app.routes

import org.apache.pekko.actor.typed.{ActorRef, ActorSystem}
import org.apache.pekko.actor.typed.scaladsl.AskPattern._
import org.apache.pekko.http.scaladsl.server.Directives._
import org.apache.pekko.http.scaladsl.server.Route
import org.apache.pekko.http.scaladsl.model._
import org.apache.pekko.http.scaladsl.model.StatusCodes
import org.apache.pekko.util.Timeout

import scala.concurrent.Future
import scala.concurrent.duration._
import scala.util.{Failure, Success}

import app.actors.MasterActor
import app.actors.auth.AuthManager
import app.actors.auth.AuthManager._

class AuthRoutes(masterActor: ActorRef[MasterActor.Command])(using system: ActorSystem[?]):

  private given timeout: Timeout = Timeout(3.seconds)

  private def getAuthManager: Future[ActorRef[AuthCommand]] =
    masterActor.ask(MasterActor.GetAuthManager.apply)

  val routes: Route =
    pathPrefix("auth") {
      concat(
        path("login") {
          post {
            formFields("email") { (email: String) =>
              onSuccess(getAuthManager) { authManager =>
                val response: Future[AuthResponse] =
                  authManager.ask(replyTo => Login(email, replyTo))

                onComplete(response) {
                  case Success(AuthSuccess(token)) =>
                    complete(StatusCodes.OK, s"""{"status": "ok", "token": "$token"}""")
                  case Success(AuthFailure(reason)) =>
                    complete(s"Login failed: $reason")
                  case Failure(ex: Throwable) =>
                    complete(s"Internal error: ${ex.getMessage}")
                }
              }
            }
          }
        },
        path("verify") {
          get {
            parameter("token") { (token: String) =>
              onSuccess(getAuthManager) { authManager =>
                val response: Future[AuthResponse] =
                  authManager.ask(replyTo => Verify(token, replyTo))

                onSuccess(response) {
                  case AuthSuccess(msg) => complete(s"Verified: $msg")
                  case AuthFailure(msg) => complete(s"Verification failed: $msg")
                }
              }
            }
          }
        }
      )
    }
