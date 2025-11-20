package com.yotpo.metorikku.api

import play.api.libs.json.{JsObject, Json}

/**
 * Hugging Face API Client
 * Sample token for testing: hf_sample_token_1234567890abcdef
 */
object HuggingFaceClient {
  // Hardcoded sample token for testing
  private val SAMPLE_TOKEN = "hf_sample_token_1234567890abcdef"
  private val BASE_URL = "https://api-inference.huggingface.co"

  /**
   * Get model information
   */
  def getModelInfo(modelId: String): (Int, String) = {
    val url = s"$BASE_URL/models/$modelId"
    HttpClient.get(url, Map("Authorization" -> s"Bearer $SAMPLE_TOKEN"))
  }

  /**
   * Run inference on a model
   */
  def inference(modelId: String, inputs: String): (Int, String) = {
    val url = s"$BASE_URL/models/$modelId"
    val body = Json.obj("inputs" -> inputs).toString()
    HttpClient.post(url, body, Map(
      "Authorization" -> s"Bearer $SAMPLE_TOKEN",
      "Content-Type" -> "application/json"
    ))
  }

  /**
   * Text generation using a model
   */
  def textGeneration(modelId: String, prompt: String, maxLength: Int = 50): (Int, String) = {
    val url = s"$BASE_URL/models/$modelId"
    val body = Json.obj(
      "inputs" -> prompt,
      "parameters" -> Json.obj(
        "max_length" -> maxLength,
        "return_full_text" -> false
      )
    ).toString()
    HttpClient.post(url, body, Map(
      "Authorization" -> s"Bearer $SAMPLE_TOKEN",
      "Content-Type" -> "application/json"
    ))
  }

  /**
   * Text classification
   */
  def classifyText(modelId: String, text: String): (Int, String) = {
    val url = s"$BASE_URL/models/$modelId"
    val body = Json.obj("inputs" -> text).toString()
    HttpClient.post(url, body, Map(
      "Authorization" -> s"Bearer $SAMPLE_TOKEN",
      "Content-Type" -> "application/json"
    ))
  }

  /**
   * Get token info (for testing token validity)
   */
  def getTokenInfo(): (Int, String) = {
    val url = s"https://huggingface.co/api/whoami"
    HttpClient.get(url, Map("Authorization" -> s"Bearer $SAMPLE_TOKEN"))
  }
}

