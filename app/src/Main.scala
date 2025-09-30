package app

import org.apache.pekko.actor.typed.ActorSystem
import org.apache.pekko.actor.typed.scaladsl.Behaviors
import org.apache.pekko.http.scaladsl.Http
import org.apache.pekko.http.scaladsl.server.Directives._
import scala.util.{Failure, Success}
import app.actors.MasterActor


import app.routes.{AuthRoutes}

object Main:
  def main(args: Array[String]): Unit =
    given system: ActorSystem[MasterActor.Command] = ActorSystem(MasterActor(), "hanasou-system")
    import system.executionContext
        // Spawn MasterActor once
    val masterActor = system.systemActorOf(MasterActor(), "master")


    val routes =
      pathPrefix("api") {
        concat(
          new AuthRoutes(masterActor).routes
        )
      }

    // Start server
    val bindingFuture = Http().newServerAt("0.0.0.0", 8080).bind(routes)

    bindingFuture.onComplete {
      case Success(binding) =>
        val address = binding.localAddress
        system.log.info("Server online at http://{}:{}/", address.getHostString, address.getPort)
      case Failure(ex) =>
        system.log.error("Failed to bind HTTP server: ", ex)
        system.terminate()
    }
