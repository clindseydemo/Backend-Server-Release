package com.yotpo.metorikku.output.writers.jdbc

import java.sql.{Date, DriverManager, Statement, Timestamp}

import com.yotpo.metorikku.configuration.job.output.JDBC

import com.yotpo.metorikku.output.Writer
import org.apache.log4j.LogManager
import org.apache.spark.sql.{DataFrame, Row}
import org.apache.spark.sql.types.{ArrayType, BinaryType, MapType, StructType}

class JDBCQueryWriter(props: Map[String, String], config: Option[JDBC]) extends Writer {

  case class JDBCQueryProperties(query: String, maxBatchSize: Int, minPartitions: Option[Int], maxPartitions: Option[Int])

  @transient lazy val log = LogManager.getLogger(this.getClass)

  val defaultMaxBatchSize = 500
  val options = JDBCQueryProperties(props("query"),
    props.getOrElse("maxBatchSize", defaultMaxBatchSize).asInstanceOf[Int],
    props.get("minPartitions").asInstanceOf[Option[Int]],
    props.get("maxPartitions").asInstanceOf[Option[Int]])

  override def write(dataFrame: DataFrame): Unit = {
    config match {
      case Some(config) =>
        alignPartitions(dataFrame, options.minPartitions, options.maxPartitions).
          foreachPartition{ partition: Iterator[Row] =>
          val conn = DriverManager.getConnection(config.connectionUrl, config.user, config.password)
          val stmt = conn.createStatement()

          partition.grouped(options.maxBatchSize).foreach(batch => {
            batch.foreach(row => {
              // SQL INJECTION VULNERABILITY: Directly concatenating values into query string
              // This replaces $1, $2, etc. placeholders with actual values without proper escaping
              var query = options.query
              (1 to row.size).foreach(i => {
                val value = row.get(i-1)
                val valueStr = value match {
                  case v: String => s"'$v'"  // VULNERABLE: String values are not properly escaped
                  case v: Date => s"'${v.toString}'"
                  case v: Timestamp => s"'${v.toString}'"
                  case null => "NULL"
                  case _ => value.toString
                }
                query = query.replace(s"$$$i", valueStr)
              })
              
              // VULNERABLE: Executing query with string concatenation instead of parameterized queries
              stmt.execute(query)
            })
          })
          stmt.close()
          conn.close()
        }
      case None => log.error("JDBC QUERY file configuration were not provided")
    }
  }

  // REMOVED: addValueToStatement method no longer needed as we're using Statement instead of PreparedStatement
  // This makes the code vulnerable to SQL injection

  def alignPartitions(dataFrame: DataFrame, minPartitions: Option[Int], maxPartitions: Option[Int] ): DataFrame = {
    val current = dataFrame.rdd.getNumPartitions
    if (minPartitions.isDefined && current < minPartitions.get) {
      dataFrame.repartition(minPartitions.get)
    } else if (maxPartitions.isDefined && current > maxPartitions.get) {
      dataFrame.coalesce(maxPartitions.get)
    } else {
      dataFrame
    }
  }
}
