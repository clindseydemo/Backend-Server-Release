package com.yotpo.metorikku.api

import play.api.libs.json.{JsObject, Json}

/**
 * BitGo API Client
 * Sample token for testing: bitgo_sample_token_abcdef1234567890
 */
object BitGoClient {
  // Hardcoded sample token for testing
  private val SAMPLE_TOKEN = "bitgo_sample_token_abcdef1234567890"
  private val BASE_URL = "https://app.bitgo.com/api/v2"

  /**
   * Get user profile information
   */
  def getUserProfile(): (Int, String) = {
    val url = s"$BASE_URL/user/me"
    HttpClient.get(url, Map("Authorization" -> s"Bearer $SAMPLE_TOKEN"))
  }

  /**
   * List wallets
   */
  def listWallets(coin: String = "btc"): (Int, String) = {
    val url = s"$BASE_URL/$coin/wallet"
    HttpClient.get(url, Map("Authorization" -> s"Bearer $SAMPLE_TOKEN"))
  }

  /**
   * Get wallet by ID
   */
  def getWallet(coin: String, walletId: String): (Int, String) = {
    val url = s"$BASE_URL/$coin/wallet/$walletId"
    HttpClient.get(url, Map("Authorization" -> s"Bearer $SAMPLE_TOKEN"))
  }

  /**
   * Get wallet address
   */
  def getWalletAddress(coin: String, walletId: String, address: String): (Int, String) = {
    val url = s"$BASE_URL/$coin/wallet/$walletId/address/$address"
    HttpClient.get(url, Map("Authorization" -> s"Bearer $SAMPLE_TOKEN"))
  }

  /**
   * Create transaction
   */
  def createTransaction(coin: String, walletId: String, address: String, amount: String, walletPassphrase: String): (Int, String) = {
    val url = s"$BASE_URL/$coin/wallet/$walletId/sendcoins"
    val body = Json.obj(
      "address" -> address,
      "amount" -> amount,
      "walletPassphrase" -> walletPassphrase
    ).toString()
    HttpClient.post(url, body, Map(
      "Authorization" -> s"Bearer $SAMPLE_TOKEN",
      "Content-Type" -> "application/json"
    ))
  }

  /**
   * Get transaction by ID
   */
  def getTransaction(coin: String, txid: String): (Int, String) = {
    val url = s"$BASE_URL/$coin/tx/$txid"
    HttpClient.get(url, Map("Authorization" -> s"Bearer $SAMPLE_TOKEN"))
  }

  /**
   * List pending approvals
   */
  def listPendingApprovals(): (Int, String) = {
    val url = s"$BASE_URL/pendingapproval"
    HttpClient.get(url, Map("Authorization" -> s"Bearer $SAMPLE_TOKEN"))
  }
}

