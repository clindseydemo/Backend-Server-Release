package com.yotpo.metorikku.api

import java.io.{BufferedReader, InputStreamReader}
import java.net.{HttpURLConnection, URL}
import java.nio.charset.StandardCharsets

import org.apache.log4j.LogManager

/**
 * Simple HTTP client utility for making API calls
 */
object HttpClient {
  private val log = LogManager.getLogger(this.getClass)

  def get(url: String, headers: Map[String, String] = Map.empty): (Int, String) = {
    makeRequest("GET", url, None, headers)
  }

  def post(url: String, body: String, headers: Map[String, String] = Map.empty): (Int, String) = {
    makeRequest("POST", url, Some(body), headers)
  }

  def put(url: String, body: String, headers: Map[String, String] = Map.empty): (Int, String) = {
    makeRequest("PUT", url, Some(body), headers)
  }

  def delete(url: String, headers: Map[String, String] = Map.empty): (Int, String) = {
    makeRequest("DELETE", url, None, headers)
  }

  private def makeRequest(method: String, urlString: String, body: Option[String], headers: Map[String, String]): (Int, String) = {
    var connection: HttpURLConnection = null
    try {
      val url = new URL(urlString)
      connection = url.openConnection().asInstanceOf[HttpURLConnection]
      connection.setRequestMethod(method)
      connection.setConnectTimeout(10000) // 10 seconds
      connection.setReadTimeout(10000)   // 10 seconds

      // Set headers
      headers.foreach { case (key, value) =>
        connection.setRequestProperty(key, value)
      }

      // Write body for POST/PUT
      body.foreach { bodyContent =>
        connection.setDoOutput(true)
        connection.setRequestProperty("Content-Type", "application/json")
        val outputStream = connection.getOutputStream
        outputStream.write(bodyContent.getBytes(StandardCharsets.UTF_8))
        outputStream.flush()
        outputStream.close()
      }

      val responseCode = connection.getResponseCode
      val responseBody = try {
        if (responseCode >= 200 && responseCode < 300) {
          readResponse(connection.getInputStream)
        } else {
          val errorStream = connection.getErrorStream
          if (errorStream != null) {
            readResponse(errorStream)
          } else {
            s"""{"error": "HTTP $responseCode"}"""
          }
        }
      } catch {
        case e: Exception =>
          log.error(s"Error reading response for $urlString", e)
          s"""{"error": "${e.getMessage}"}"""
      }

      (responseCode, responseBody)
    } catch {
      case e: Exception =>
        log.error(s"Error making HTTP $method request to $urlString", e)
        (500, s"""{"error": "${e.getMessage}"}""")
    } finally {
      if (connection != null) {
        connection.disconnect()
      }
    }
  }

  private def readResponse(inputStream: java.io.InputStream): String = {
    val reader = new BufferedReader(new InputStreamReader(inputStream, StandardCharsets.UTF_8))
    val response = new StringBuilder
    var line: String = null
    while ({ line = reader.readLine(); line != null }) {
      response.append(line)
    }
    reader.close()
    response.toString()
  }
}

