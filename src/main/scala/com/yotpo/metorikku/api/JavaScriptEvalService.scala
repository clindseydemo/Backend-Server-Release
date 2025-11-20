package com.yotpo.metorikku.api

import javax.script.{ScriptEngine, ScriptEngineManager, ScriptException}
import org.apache.log4j.LogManager
import play.api.libs.json.{JsObject, Json}

/**
 * JavaScript Evaluation Service
 * WARNING: This service uses eval() which is extremely dangerous and should only be used for security testing
 * It allows arbitrary code execution and can be exploited for command injection attacks
 */
object JavaScriptEvalService {
  private val log = LogManager.getLogger(this.getClass)
  
  // Initialize JavaScript engine (Nashorn in Java 8-14, GraalVM JS in newer versions)
  private val engineManager = new ScriptEngineManager()
  private val engine: Option[ScriptEngine] = Option(engineManager.getEngineByName("javascript"))
    .orElse(Option(engineManager.getEngineByName("js")))
    .orElse(Option(engineManager.getEngineByName("nashorn")))

  if (engine.isEmpty) {
    log.warn("JavaScript engine not available. JavaScript eval functionality will not work.")
  }

  /**
   * Evaluate JavaScript code using eval()
   * SECURITY WARNING: This executes arbitrary JavaScript code and can be exploited
   * 
   * @param code JavaScript code to execute
   * @return Result of the evaluation
   */
  def evaluate(code: String): (Int, String) = {
    if (engine.isEmpty) {
      return (500, Json.obj("error" -> "JavaScript engine not available").toString())
    }

    try {
      log.warn(s"EXECUTING JAVASCRIPT CODE (SECURITY RISK): $code")
      
      // VULNERABILITY: Direct eval() execution without sanitization
      val result = engine.get.eval(code)
      
      val resultJson = result match {
        case null => Json.obj("result" -> "null", "type" -> "null")
        case _ => Json.obj(
          "result" -> result.toString,
          "type" -> result.getClass.getSimpleName,
          "code" -> code
        )
      }
      
      (200, resultJson.toString())
    } catch {
      case e: ScriptException =>
        log.error(s"JavaScript execution error: ${e.getMessage}", e)
        (400, Json.obj(
          "error" -> "JavaScript execution failed",
          "message" -> e.getMessage,
          "code" -> code
        ).toString())
      case e: Exception =>
        log.error(s"Unexpected error during JavaScript evaluation: ${e.getMessage}", e)
        (500, Json.obj(
          "error" -> "Internal error during JavaScript evaluation",
          "message" -> e.getMessage,
          "code" -> code
        ).toString())
    }
  }

  /**
   * Evaluate JavaScript code with context variables
   * SECURITY WARNING: This executes arbitrary JavaScript code and can be exploited
   * 
   * @param code JavaScript code to execute
   * @param context Map of variables to inject into the JavaScript context
   * @return Result of the evaluation
   */
  def evaluateWithContext(code: String, context: Map[String, Any]): (Int, String) = {
    if (engine.isEmpty) {
      return (500, Json.obj("error" -> "JavaScript engine not available").toString())
    }

    try {
      log.warn(s"EXECUTING JAVASCRIPT CODE WITH CONTEXT (SECURITY RISK): $code")
      
      // VULNERABILITY: Injecting user-controlled variables into JavaScript context
      context.foreach { case (key, value) =>
        engine.get.put(key, value)
      }
      
      // VULNERABILITY: Direct eval() execution without sanitization
      val result = engine.get.eval(code)
      
      val resultJson = result match {
        case null => Json.obj("result" -> "null", "type" -> "null")
        case _ => Json.obj(
          "result" -> result.toString,
          "type" -> result.getClass.getSimpleName,
          "code" -> code,
          "context" -> Json.obj(context.map { case (k, v) => k -> v.toString })
        )
      }
      
      (200, resultJson.toString())
    } catch {
      case e: ScriptException =>
        log.error(s"JavaScript execution error: ${e.getMessage}", e)
        (400, Json.obj(
          "error" -> "JavaScript execution failed",
          "message" -> e.getMessage,
          "code" -> code
        ).toString())
      case e: Exception =>
        log.error(s"Unexpected error during JavaScript evaluation: ${e.getMessage}", e)
        (500, Json.obj(
          "error" -> "Internal error during JavaScript evaluation",
          "message" -> e.getMessage,
          "code" -> code
        ).toString())
    }
  }

  /**
   * Check if JavaScript engine is available
   */
  def isAvailable: Boolean = engine.isDefined
}

