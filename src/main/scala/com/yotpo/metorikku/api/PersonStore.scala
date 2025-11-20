package com.yotpo.metorikku.api

import scala.collection.mutable
import scala.util.Random

/**
 * In-memory store for Person entities
 * Thread-safe operations for concurrent access
 */
object PersonStore {
  private val store: mutable.Map[Long, Person] = mutable.Map.empty
  private var nextId: Long = 1
  private val lock = new Object()

  /**
   * Create a new person and return with assigned ID
   */
  def create(person: Person): Person = {
    lock.synchronized {
      val id = nextId
      nextId += 1
      val personWithId = person.copy(id = Some(id))
      store(id) = personWithId
      personWithId
    }
  }

  /**
   * Get a person by ID
   */
  def get(id: Long): Option[Person] = {
    lock.synchronized {
      store.get(id)
    }
  }

  /**
   * Get all persons
   */
  def getAll: List[Person] = {
    lock.synchronized {
      store.values.toList
    }
  }

  /**
   * Update a person by ID
   */
  def update(id: Long, person: Person): Option[Person] = {
    lock.synchronized {
      if (store.contains(id)) {
        val updatedPerson = person.copy(id = Some(id))
        store(id) = updatedPerson
        Some(updatedPerson)
      } else {
        None
      }
    }
  }

  /**
   * Delete a person by ID
   */
  def delete(id: Long): Boolean = {
    lock.synchronized {
      store.remove(id).isDefined
    }
  }

  /**
   * Search persons by email
   */
  def findByEmail(email: String): Option[Person] = {
    lock.synchronized {
      store.values.find(_.email.equalsIgnoreCase(email))
    }
  }

  /**
   * Clear all persons (useful for testing)
   */
  def clear(): Unit = {
    lock.synchronized {
      store.clear()
      nextId = 1
    }
  }

  /**
   * Get count of persons
   */
  def count: Int = {
    lock.synchronized {
      store.size
    }
  }
}

