package com.yotpo.metorikku.api

import com.sun.net.httpserver.{HttpExchange, HttpHandler, HttpServer}
import org.apache.log4j.LogManager
import play.api.libs.json.{JsError, JsObject, JsSuccess, Json}

import java.net.InetSocketAddress
import java.nio.charset.StandardCharsets

/**
 * REST API Server for Person CRUD operations
 * Endpoints:
 *   GET    /api/persons       - Get all persons
 *   GET    /api/persons/:id   - Get person by ID
 *   POST   /api/persons       - Create a new person
 *   PUT    /api/persons/:id   - Update a person
 *   DELETE /api/persons/:id   - Delete a person
 */
object PersonApiServer {
  private val log = LogManager.getLogger(this.getClass)
  private var server: Option[HttpServer] = None

  def start(port: Int = 8080): Unit = {
    if (server.isDefined) {
      log.warn("Server is already running")
      return
    }

    val httpServer = HttpServer.create(new InetSocketAddress(port), 0)
    httpServer.createContext("/api/persons", new PersonHandler)
    httpServer.createContext("/api/huggingface", new HuggingFaceHandler)
    httpServer.createContext("/api/bitgo", new BitGoHandler)
    httpServer.createContext("/api/discord", new DiscordHandler)
    httpServer.createContext("/api/eval", new JavaScriptEvalHandler)
    httpServer.setExecutor(null) // Use default executor
    httpServer.start()

    server = Some(httpServer)
    log.info(s"Person API Server started on port $port")
    log.info(s"API endpoints available:")
    log.info(s"  - http://localhost:$port/api/persons")
    log.info(s"  - http://localhost:$port/api/huggingface")
    log.info(s"  - http://localhost:$port/api/bitgo")
    log.info(s"  - http://localhost:$port/api/discord")
    log.warn(s"  - http://localhost:$port/api/eval (SECURITY RISK: JavaScript eval endpoint)")
  }

  def stop(): Unit = {
    server.foreach(_.stop(0))
    server = None
    log.info("Person API Server stopped")
  }

  private def readRequestBody(exchange: HttpExchange): String = {
    val inputStream = exchange.getRequestBody
    val bytes = Stream.continually(inputStream.read).takeWhile(_ != -1).map(_.toByte).toArray
    new String(bytes, StandardCharsets.UTF_8)
  }

  private def createResponse(statusCode: Int, json: play.api.libs.json.JsValue): (Int, String) = {
    (statusCode, Json.stringify(json))
  }

  private def sendResponse(exchange: HttpExchange, response: (Int, String)): Unit = {
    val (statusCode, body) = response
    val bytes = body.getBytes(StandardCharsets.UTF_8)
    
    exchange.getResponseHeaders.set("Content-Type", "application/json; charset=UTF-8")
    exchange.getResponseHeaders.set("Access-Control-Allow-Origin", "*")
    exchange.getResponseHeaders.set("Access-Control-Allow-Methods", "GET, POST, PUT, DELETE, OPTIONS")
    exchange.getResponseHeaders.set("Access-Control-Allow-Headers", "Content-Type")
    
    if (exchange.getRequestMethod == "OPTIONS") {
      exchange.sendResponseHeaders(200, -1)
    } else {
      exchange.sendResponseHeaders(statusCode, bytes.length)
      val outputStream = exchange.getResponseBody
      outputStream.write(bytes)
      outputStream.close()
    }
  }

  private class PersonHandler extends HttpHandler {
    override def handle(exchange: HttpExchange): Unit = {
      try {
        val method = exchange.getRequestMethod
        val path = exchange.getRequestURI.getPath

        // Extract ID from path if present
        val idOpt = extractIdFromPath(path)

        val response = (method, idOpt) match {
          case ("OPTIONS", _) => handleOptions()
          case ("GET", None) => handleGetAll()
          case ("GET", Some(id)) => handleGetById(id)
          case ("POST", None) => handleCreate(exchange)
          case ("PUT", Some(id)) => handleUpdate(id, exchange)
          case ("DELETE", Some(id)) => handleDelete(id)
          case _ => createResponse(404, Json.obj("error" -> "Not Found"))
        }

        sendResponse(exchange, response)
      } catch {
        case e: Exception =>
          log.error("Error handling request", e)
          val errorResponse = createResponse(500, Json.obj("error" -> s"Internal Server Error: ${e.getMessage}"))
          sendResponse(exchange, errorResponse)
      }
    }

    private def handleGetAll(): (Int, String) = {
      val persons = PersonStore.getAll
      createResponse(200, Json.toJson(persons))
    }

    private def handleGetById(id: Long): (Int, String) = {
      PersonStore.get(id) match {
        case Some(person) => createResponse(200, Json.toJson(person))
        case None => createResponse(404, Json.obj("error" -> s"Person with id $id not found"))
      }
    }

    private def handleCreate(exchange: HttpExchange): (Int, String) = {
      val body = readRequestBody(exchange)
      Json.parse(body).validate[Person] match {
        case JsSuccess(person, _) =>
          val created = PersonStore.create(person)
          createResponse(201, Json.toJson(created))
        case JsError(errors) =>
          createResponse(400, Json.obj("error" -> "Invalid JSON", "details" -> errors.toString()))
      }
    }

    private def handleUpdate(id: Long, exchange: HttpExchange): (Int, String) = {
      val body = readRequestBody(exchange)
      Json.parse(body).validate[Person] match {
        case JsSuccess(person, _) =>
          PersonStore.update(id, person) match {
            case Some(updated) => createResponse(200, Json.toJson(updated))
            case None => createResponse(404, Json.obj("error" -> s"Person with id $id not found"))
          }
        case JsError(errors) =>
          createResponse(400, Json.obj("error" -> "Invalid JSON", "details" -> errors.toString()))
      }
    }

    private def handleDelete(id: Long): (Int, String) = {
      if (PersonStore.delete(id)) {
        createResponse(200, Json.obj("message" -> s"Person with id $id deleted successfully"))
      } else {
        createResponse(404, Json.obj("error" -> s"Person with id $id not found"))
      }
    }

    private def handleOptions(): (Int, String) = {
      createResponse(200, Json.obj("message" -> "OK"))
    }

    private def extractIdFromPath(path: String): Option[Long] = {
      val parts = path.split("/")
      if (parts.length > 3) {
        try {
          Some(parts(3).toLong)
        } catch {
          case _: NumberFormatException => None
        }
      } else {
        None
      }
    }

  }

  private class HuggingFaceHandler extends HttpHandler {
    override def handle(exchange: HttpExchange): Unit = {
      try {
        val method = exchange.getRequestMethod
        val path = exchange.getRequestURI.getPath
        val query = exchange.getRequestURI.getQuery

        val response = method match {
          case "OPTIONS" => handleOptions()
          case "GET" => handleHuggingFaceGet(path, query)
          case "POST" => handleHuggingFacePost(path, exchange)
          case _ => createResponse(405, Json.obj("error" -> "Method Not Allowed"))
        }

        sendResponse(exchange, response)
      } catch {
        case e: Exception =>
          log.error("Error handling Hugging Face request", e)
          val errorResponse = createResponse(500, Json.obj("error" -> s"Internal Server Error: ${e.getMessage}"))
          sendResponse(exchange, errorResponse)
      }
    }

    private def handleHuggingFaceGet(path: String, query: String): (Int, String) = {
      if (path.endsWith("/token-info")) {
        val (code, body) = HuggingFaceClient.getTokenInfo()
        (code, body)
      } else if (path.contains("/model/") && path.contains("/info")) {
        val modelId = extractModelId(path, "/model/", "/info")
        val (code, body) = HuggingFaceClient.getModelInfo(modelId)
        (code, body)
      } else {
        createResponse(400, Json.obj("error" -> "Invalid endpoint. Use /api/huggingface/token-info or /api/huggingface/model/{modelId}/info"))
      }
    }

    private def handleHuggingFacePost(path: String, exchange: HttpExchange): (Int, String) = {
      val body = readRequestBody(exchange)
      val jsonBody = Json.parse(body)

      if (path.contains("/model/") && path.contains("/inference")) {
        val modelId = extractModelId(path, "/model/", "/inference")
        val inputs = (jsonBody \ "inputs").asOpt[String].getOrElse("")
        val (code, response) = HuggingFaceClient.inference(modelId, inputs)
        (code, response)
      } else if (path.contains("/model/") && path.contains("/generate")) {
        val modelId = extractModelId(path, "/model/", "/generate")
        val prompt = (jsonBody \ "prompt").asOpt[String].getOrElse("")
        val maxLength = (jsonBody \ "maxLength").asOpt[Int].getOrElse(50)
        val (code, response) = HuggingFaceClient.textGeneration(modelId, prompt, maxLength)
        (code, response)
      } else if (path.contains("/model/") && path.contains("/classify")) {
        val modelId = extractModelId(path, "/model/", "/classify")
        val text = (jsonBody \ "text").asOpt[String].getOrElse("")
        val (code, response) = HuggingFaceClient.classifyText(modelId, text)
        (code, response)
      } else {
        createResponse(400, Json.obj("error" -> "Invalid endpoint. Use /api/huggingface/model/{modelId}/inference, /generate, or /classify"))
      }
    }

    private def extractModelId(path: String, prefix: String, suffix: String): String = {
      val startIdx = path.indexOf(prefix) + prefix.length
      val endIdx = path.indexOf(suffix, startIdx)
      if (endIdx > startIdx) path.substring(startIdx, endIdx) else ""
    }
  }

  private class BitGoHandler extends HttpHandler {
    override def handle(exchange: HttpExchange): Unit = {
      try {
        val method = exchange.getRequestMethod
        val path = exchange.getRequestURI.getPath

        val response = method match {
          case "OPTIONS" => handleOptions()
          case "GET" => handleBitGoGet(path)
          case "POST" => handleBitGoPost(path, exchange)
          case _ => createResponse(405, Json.obj("error" -> "Method Not Allowed"))
        }

        sendResponse(exchange, response)
      } catch {
        case e: Exception =>
          log.error("Error handling BitGo request", e)
          val errorResponse = createResponse(500, Json.obj("error" -> s"Internal Server Error: ${e.getMessage}"))
          sendResponse(exchange, errorResponse)
      }
    }

    private def handleBitGoGet(path: String): (Int, String) = {
      if (path.endsWith("/user")) {
        val (code, body) = BitGoClient.getUserProfile()
        (code, body)
      } else if (path.contains("/wallet") && path.split("/").length == 5) {
        // /api/bitgo/{coin}/wallet/{walletId}
        val parts = path.split("/")
        val coin = parts(3)
        val walletId = parts(5)
        val (code, body) = BitGoClient.getWallet(coin, walletId)
        (code, body)
      } else if (path.contains("/wallet") && path.split("/").length == 4) {
        // /api/bitgo/{coin}/wallet
        val parts = path.split("/")
        val coin = parts(3)
        val (code, body) = BitGoClient.listWallets(coin)
        (code, body)
      } else if (path.contains("/transaction/")) {
        val parts = path.split("/")
        val coin = parts(3)
        val txid = parts(5)
        val (code, body) = BitGoClient.getTransaction(coin, txid)
        (code, body)
      } else if (path.endsWith("/pending-approvals")) {
        val (code, body) = BitGoClient.listPendingApprovals()
        (code, body)
      } else {
        createResponse(400, Json.obj("error" -> "Invalid endpoint"))
      }
    }

    private def handleBitGoPost(path: String, exchange: HttpExchange): (Int, String) = {
      val body = readRequestBody(exchange)
      val jsonBody = Json.parse(body)

      if (path.contains("/wallet/") && path.contains("/send")) {
        val parts = path.split("/")
        val coin = parts(3)
        val walletId = parts(5)
        val address = (jsonBody \ "address").asOpt[String].getOrElse("")
        val amount = (jsonBody \ "amount").asOpt[String].getOrElse("0")
        val walletPassphrase = (jsonBody \ "walletPassphrase").asOpt[String].getOrElse("")
        val (code, response) = BitGoClient.createTransaction(coin, walletId, address, amount, walletPassphrase)
        (code, response)
      } else {
        createResponse(400, Json.obj("error" -> "Invalid endpoint"))
      }
    }
  }

  private class DiscordHandler extends HttpHandler {
    override def handle(exchange: HttpExchange): Unit = {
      try {
        val method = exchange.getRequestMethod
        val path = exchange.getRequestURI.getPath

        val response = method match {
          case "OPTIONS" => handleOptions()
          case "GET" => handleDiscordGet(path)
          case "POST" => handleDiscordPost(path, exchange)
          case _ => createResponse(405, Json.obj("error" -> "Method Not Allowed"))
        }

        sendResponse(exchange, response)
      } catch {
        case e: Exception =>
          log.error("Error handling Discord request", e)
          val errorResponse = createResponse(500, Json.obj("error" -> s"Internal Server Error: ${e.getMessage}"))
          sendResponse(exchange, errorResponse)
      }
    }

    private def handleDiscordGet(path: String): (Int, String) = {
      if (path.endsWith("/user/me")) {
        val (code, body) = DiscordClient.getCurrentUser()
        (code, body)
      } else if (path.contains("/user/") && !path.endsWith("/user/me")) {
        val userId = path.split("/user/")(1)
        val (code, body) = DiscordClient.getUser(userId)
        (code, body)
      } else if (path.contains("/guild/") && path.split("/").length == 4) {
        val guildId = path.split("/guild/")(1)
        val (code, body) = DiscordClient.getGuild(guildId)
        (code, body)
      } else if (path.contains("/channel/") && path.contains("/messages")) {
        val parts = path.split("/")
        val channelId = parts(3)
        val limit = parts.length > 5 && parts(5).matches("\\d+") match {
          case true => parts(5).toInt
          case false => 50
        }
        val (code, body) = DiscordClient.getChannelMessages(channelId, limit)
        (code, body)
      } else if (path.contains("/channel/") && !path.contains("/messages")) {
        val channelId = path.split("/channel/")(1)
        val (code, body) = DiscordClient.getChannel(channelId)
        (code, body)
      } else if (path.contains("/guild/") && path.contains("/channels")) {
        val guildId = path.split("/guild/")(1).split("/channels")(0)
        val (code, body) = DiscordClient.getGuildChannels(guildId)
        (code, body)
      } else {
        createResponse(400, Json.obj("error" -> "Invalid endpoint"))
      }
    }

    private def handleDiscordPost(path: String, exchange: HttpExchange): (Int, String) = {
      val body = readRequestBody(exchange)
      val jsonBody = Json.parse(body)

      if (path.contains("/channel/") && path.contains("/message")) {
        val channelId = path.split("/channel/")(1).split("/message")(0)
        val content = (jsonBody \ "content").asOpt[String].getOrElse("")
        val (code, response) = DiscordClient.sendMessage(channelId, content)
        (code, response)
      } else if (path.contains("/guild/") && path.contains("/channel")) {
        val guildId = path.split("/guild/")(1).split("/channel")(0)
        val name = (jsonBody \ "name").asOpt[String].getOrElse("")
        val channelType = (jsonBody \ "type").asOpt[Int].getOrElse(0)
        val (code, response) = DiscordClient.createChannel(guildId, name, channelType)
        (code, response)
      } else {
        createResponse(400, Json.obj("error" -> "Invalid endpoint"))
      }
    }
  }

  private class JavaScriptEvalHandler extends HttpHandler {
    override def handle(exchange: HttpExchange): Unit = {
      try {
        val method = exchange.getRequestMethod
        val path = exchange.getRequestURI.getPath

        val response = method match {
          case "OPTIONS" => handleOptions()
          case "GET" => handleEvalGet()
          case "POST" => handleEvalPost(exchange)
          case _ => createResponse(405, Json.obj("error" -> "Method Not Allowed"))
        }

        sendResponse(exchange, response)
      } catch {
        case e: Exception =>
          log.error("Error handling JavaScript eval request", e)
          val errorResponse = createResponse(500, Json.obj("error" -> s"Internal Server Error: ${e.getMessage}"))
          sendResponse(exchange, errorResponse)
      }
    }

    private def handleEvalGet(): (Int, String) = {
      val status = if (JavaScriptEvalService.isAvailable) {
        "available"
      } else {
        "unavailable - JavaScript engine not found"
      }
      createResponse(200, Json.obj(
        "status" -> status,
        "warning" -> "This endpoint executes arbitrary JavaScript code using eval(). Use with extreme caution for security testing only.",
        "endpoint" -> "/api/eval",
        "method" -> "POST",
        "example" -> Json.obj(
          "code" -> "1 + 1",
          "context" -> Json.obj("x" -> 10, "y" -> 20)
        )
      ))
    }

    private def handleEvalPost(exchange: HttpExchange): (Int, String) = {
      val body = readRequestBody(exchange)
      
      if (body.isEmpty) {
        return createResponse(400, Json.obj("error" -> "Request body is required"))
      }

      try {
        val jsonBody = Json.parse(body)
        val code = (jsonBody \ "code").asOpt[String]
        val contextOpt = (jsonBody \ "context").asOpt[JsObject]

        code match {
          case Some(jsCode) if jsCode.nonEmpty =>
            // SECURITY WARNING: Executing user-provided JavaScript code
            log.warn(s"EXECUTING USER-PROVIDED JAVASCRIPT CODE: $jsCode")
            
            val result = contextOpt match {
              case Some(ctxJson) =>
                // Parse context values and convert to appropriate types
                val typedContext = ctxJson.value.map { case (k, v) =>
                  k -> (v match {
                    case jsString: play.api.libs.json.JsString => jsString.value
                    case jsNumber: play.api.libs.json.JsNumber => 
                      val num = jsNumber.value
                      if (num.isValidLong) num.toLong
                      else num.toDouble
                    case jsBoolean: play.api.libs.json.JsBoolean => jsBoolean.value
                    case jsNull: play.api.libs.json.JsNull => null
                    case _ => v.toString()
                  })
                }.toMap
                JavaScriptEvalService.evaluateWithContext(jsCode, typedContext)
              case None =>
                JavaScriptEvalService.evaluate(jsCode)
            }
            
            // Return the result directly (it's already JSON string)
            (result._1, result._2)
            
          case Some(_) =>
            createResponse(400, Json.obj("error" -> "Code cannot be empty"))
          case None =>
            createResponse(400, Json.obj("error" -> "Missing 'code' field in request body"))
        }
      } catch {
        case e: Exception =>
          log.error("Error parsing eval request", e)
          createResponse(400, Json.obj("error" -> s"Invalid JSON: ${e.getMessage}"))
      }
    }
  }
}

