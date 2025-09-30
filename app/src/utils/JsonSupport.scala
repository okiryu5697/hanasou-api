package app.utils

import upickle.default.*
import org.apache.pekko.http.scaladsl.marshalling.{Marshaller, ToEntityMarshaller}
import org.apache.pekko.http.scaladsl.model.{ContentTypes, HttpEntity}

object JsonSupport:
  export upickle.default.{read, write} // allows import JsonSupport._ in routes

  // Generic marshaller: any type with a uPickle Writer can be JSON
  given [T: Writer]: ToEntityMarshaller[T] =
    Marshaller.withFixedContentType(ContentTypes.`application/json`) { value =>
      HttpEntity(ContentTypes.`application/json`, write(value))
    }

  // Example shared type
  case class ApiResponse(message: String)
  given ReadWriter[ApiResponse] = macroRW
