package com.yotpo.metorikku.api

import play.api.libs.json.{Format, Json}

/**
 * Person model containing PII (Personally Identifiable Information) data
 * Used for testing PII data handling and security
 */
case class Person(
  id: Option[Long],
  firstName: String,
  lastName: String,
  email: String,
  phoneNumber: String,
  ssn: String,  // Social Security Number - sensitive PII
  dateOfBirth: String,  // Date of birth - sensitive PII
  address: Address,
  creditCardNumber: Option[String] = None,  // Highly sensitive PII
  passportNumber: Option[String] = None,  // Sensitive PII
  driverLicenseNumber: Option[String] = None  // Sensitive PII
)

case class Address(
  street: String,
  city: String,
  state: String,
  zipCode: String,
  country: String = "USA"
)

object Person {
  implicit val addressFormat: Format[Address] = Json.format[Address]
  implicit val personFormat: Format[Person] = Json.format[Person]
}

