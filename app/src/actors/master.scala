package app.actors

import org.apache.pekko.actor.typed._
import org.apache.pekko.actor.typed.scaladsl._
import app.actors.auth.AuthManager

// MasterActor.scala
object MasterActor {
  sealed trait Command
  case class GetAuthManager(replyTo: ActorRef[ActorRef[AuthManager.AuthCommand]]) extends Command

  def apply(): Behavior[Command] =
    Behaviors.setup { context =>
      val authManager = context.spawn(AuthManager(), "auth-manager")

      Behaviors.receiveMessage {
        case GetAuthManager(replyTo) =>
          replyTo ! authManager
          Behaviors.same
      }
    }
}

