package com.yotpo.metorikku.api

import org.apache.log4j.LogManager

/**
 * Main class to start the Person API Server
 * Usage: scala PersonApiMain [port]
 * Default port: 8080
 */
object PersonApiMain extends App {
  private val log = LogManager.getLogger(this.getClass)

  val port = args.headOption.map(_.toInt).getOrElse(8080)

  log.info("Starting Person API Server...")
  log.info("This server provides CRUD operations for Person entities with PII data")
  log.info("Endpoints:")
  log.info("  GET    /api/persons       - Get all persons")
  log.info("  GET    /api/persons/:id   - Get person by ID")
  log.info("  POST   /api/persons       - Create a new person")
  log.info("  PUT    /api/persons/:id   - Update a person")
  log.info("  DELETE /api/persons/:id   - Delete a person")

  PersonApiServer.start(port)

  // Add shutdown hook
  Runtime.getRuntime.addShutdownHook(new Thread {
    override def run(): Unit = {
      log.info("Shutting down Person API Server...")
      PersonApiServer.stop()
    }
  })

  // Keep the main thread alive
  Thread.currentThread().join()
}

