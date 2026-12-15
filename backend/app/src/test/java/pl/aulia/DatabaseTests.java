package pl.aulia;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

@SpringBootTest
@Testcontainers
class DatabaseTests {

  @Container @ServiceConnection
  static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:19.0-alpine");

  @Autowired JdbcClient jdbc;

  @Test
  void seedsCategories() {
    long topLevel =
        jdbc.sql("select count(*) from categories where parent_id is null")
            .query(Long.class)
            .single();

    assertThat(topLevel).isEqualTo(9);
  }
}
