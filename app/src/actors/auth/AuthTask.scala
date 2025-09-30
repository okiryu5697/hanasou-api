package app.actors.auth

import org.apache.pekko.actor.typed.{ActorRef, Behavior}
import org.apache.pekko.actor.typed.scaladsl.Behaviors

object AuthTask:

  // Short-lived task to handle login
  def LoginTask(email: String, replyTo: ActorRef[AuthManager.AuthResponse]): Behavior[Nothing] =
    Behaviors.setup[Nothing] { context =>
      // Fake logic: just generate a token
      val token = s"token-for-$email"
      replyTo ! AuthManager.AuthSuccess(token)

      // Immediately stop after responding
      Behaviors.stopped
    }

  // Short-lived task to handle verification
  def VerifyTask(token: String, replyTo: ActorRef[AuthManager.AuthResponse]): Behavior[Nothing] =
    Behaviors.setup[Nothing] { context =>
      if token.startsWith("token-for-") then
        replyTo ! AuthManager.AuthSuccess("valid")
      else
        replyTo ! AuthManager.AuthFailure("invalid token")

      Behaviors.stopped
    }
