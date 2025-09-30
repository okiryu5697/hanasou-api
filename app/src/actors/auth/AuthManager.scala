package app.actors.auth

import org.apache.pekko.actor.typed.{ActorRef, Behavior}
import org.apache.pekko.actor.typed.scaladsl.Behaviors

object AuthManager:

  // Protocol
  sealed trait AuthCommand
  final case class Login(email: String, replyTo: ActorRef[AuthResponse]) extends AuthCommand
  final case class Verify(token: String, replyTo: ActorRef[AuthResponse]) extends AuthCommand

  sealed trait AuthResponse
  final case class AuthFailure(reason: String) extends AuthResponse
  final case class AuthSuccess(reason: String) extends AuthResponse


  // Simple behavior for now
  def apply(): Behavior[AuthCommand] =
    Behaviors.receiveMessage {
      case Login(email, replyTo) =>
        replyTo ! AuthSuccess(s"fake-token-for-$email")
        Behaviors.same

      case Verify(token, replyTo) =>
        if token.startsWith("fake-token") then
          replyTo ! AuthSuccess("valid token")
        else
          replyTo ! AuthFailure("invalid token")
        Behaviors.same
    }
