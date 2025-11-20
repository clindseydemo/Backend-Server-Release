package com.yotpo.metorikku.api

import play.api.libs.json.{JsObject, Json}

/**
 * Discord API Client
 * Sample token for testing: discord_sample_token_1234567890abcdefghijklmnop
 */
object DiscordClient {
  // Hardcoded sample token for testing
  private val SAMPLE_TOKEN = "discord_sample_token_1234567890abcdefghijklmnop"
  private val BASE_URL = "https://discord.com/api/v10"

  /**
   * Get current user information
   */
  def getCurrentUser(): (Int, String) = {
    val url = s"$BASE_URL/users/@me"
    HttpClient.get(url, Map(
      "Authorization" -> s"Bot $SAMPLE_TOKEN",
      "Content-Type" -> "application/json"
    ))
  }

  /**
   * Get user by ID
   */
  def getUser(userId: String): (Int, String) = {
    val url = s"$BASE_URL/users/$userId"
    HttpClient.get(url, Map(
      "Authorization" -> s"Bot $SAMPLE_TOKEN",
      "Content-Type" -> "application/json"
    ))
  }

  /**
   * Get guild (server) information
   */
  def getGuild(guildId: String): (Int, String) = {
    val url = s"$BASE_URL/guilds/$guildId"
    HttpClient.get(url, Map(
      "Authorization" -> s"Bot $SAMPLE_TOKEN",
      "Content-Type" -> "application/json"
    ))
  }

  /**
   * Send message to a channel
   */
  def sendMessage(channelId: String, content: String): (Int, String) = {
    val url = s"$BASE_URL/channels/$channelId/messages"
    val body = Json.obj("content" -> content).toString()
    HttpClient.post(url, body, Map(
      "Authorization" -> s"Bot $SAMPLE_TOKEN",
      "Content-Type" -> "application/json"
    ))
  }

  /**
   * Get channel messages
   */
  def getChannelMessages(channelId: String, limit: Int = 50): (Int, String) = {
    val url = s"$BASE_URL/channels/$channelId/messages?limit=$limit"
    HttpClient.get(url, Map(
      "Authorization" -> s"Bot $SAMPLE_TOKEN",
      "Content-Type" -> "application/json"
    ))
  }

  /**
   * Get channel information
   */
  def getChannel(channelId: String): (Int, String) = {
    val url = s"$BASE_URL/channels/$channelId"
    HttpClient.get(url, Map(
      "Authorization" -> s"Bot $SAMPLE_TOKEN",
      "Content-Type" -> "application/json"
    ))
  }

  /**
   * Create a channel
   */
  def createChannel(guildId: String, name: String, channelType: Int = 0): (Int, String) = {
    val url = s"$BASE_URL/guilds/$guildId/channels"
    val body = Json.obj(
      "name" -> name,
      "type" -> channelType
    ).toString()
    HttpClient.post(url, body, Map(
      "Authorization" -> s"Bot $SAMPLE_TOKEN",
      "Content-Type" -> "application/json"
    ))
  }

  /**
   * Get guild channels
   */
  def getGuildChannels(guildId: String): (Int, String) = {
    val url = s"$BASE_URL/guilds/$guildId/channels"
    HttpClient.get(url, Map(
      "Authorization" -> s"Bot $SAMPLE_TOKEN",
      "Content-Type" -> "application/json"
    ))
  }
}

