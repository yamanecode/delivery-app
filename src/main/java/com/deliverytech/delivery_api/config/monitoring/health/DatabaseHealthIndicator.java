package com.deliverytech.delivery_api.config.monitoring.health;

import java.sql.Connection;
import java.sql.SQLException;
import javax.sql.DataSource;
import org.springframework.boot.health.contributor.Health;
import org.springframework.boot.health.contributor.HealthIndicator;
import org.springframework.stereotype.Component;

@Component("database")
public class DatabaseHealthIndicator implements HealthIndicator {

  private final DataSource dataSource;

  public DatabaseHealthIndicator(DataSource dataSource) {
    this.dataSource = dataSource;
  }

  @Override
  public Health health() {
    /*
        Tries to open a connection to the database and checks whether it is valid.
        If the connection is valid, returns status "up".
        Otherwise, returns status "down" with the error details.
        */
    try (Connection connection = dataSource.getConnection()) {
      if (connection.isValid(1)) {
        return Health.up()
          .withDetail("Database", "H2")
          .withDetail("Status", "Connection is valid")
          .withDetail("validationQuery", "SELECT 1")
          .build();
      }
      /*
      Catches the SQLException in case an error happens while
      trying to connect to the database.
      */
    } catch (SQLException e) {
      return Health.down()
        .withDetail("Database", "H2")
        /*
        Using the exception's getMessage() method we get
        a detailed error message describing why the connection
        to the database failed.
        */
        .withDetail("Error", e.getMessage())
        .build();
    }
    /*
    Finally, returns that the connection is not valid, with status "down"
    and the error details.
    */
    return Health.down()
      .withDetail("Database", "H2")
      .withDetail("Error", "Connection is not valid")
      .build();
  }
}
