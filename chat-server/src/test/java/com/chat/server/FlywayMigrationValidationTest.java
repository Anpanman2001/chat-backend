package com.chat.server;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("flyway-check")
class FlywayMigrationValidationTest {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    void migrationCreatesSchemaMatchingEntities() {
        assertThat(jdbcTemplate.queryForObject(
                "select count(*) from users", Integer.class)).isZero();
        assertThat(jdbcTemplate.queryForObject(
                "select count(*) from messages", Integer.class)).isEqualTo(3);
        assertThat(jdbcTemplate.queryForObject(
                "select count(*) from game_scores", Integer.class)).isZero();
        assertThat(jdbcTemplate.queryForObject(
                "select count(*) from flyway_schema_history where version = '1' and success = true",
                Integer.class)).isEqualTo(1);
    }
}
