package ru.mephi.orm;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.jdbc.core.JdbcTemplate;
import ru.mephi.orm.config.DemoDataInitializer;
import static org.assertj.core.api.Assertions.assertThat;

@ActiveProfiles({"test", "demo"})
class DemoDataTest extends ApplicationContextTest {
    @Autowired DemoDataInitializer initializer;
    @Autowired JdbcTemplate jdbc;

    @Test void demoCreatesCompleteScenarioAndIsRepeatable() {
        assertThat(jdbc.queryForObject("select count(*) from app_users", Long.class)).isEqualTo(3);
        assertThat(jdbc.queryForObject("select count(*) from course_modules", Long.class)).isEqualTo(2);
        assertThat(jdbc.queryForObject("select count(*) from submissions where score is not null", Long.class)).isEqualTo(1);
        assertThat(jdbc.queryForObject("select count(*) from quiz_submissions where score = 1", Long.class)).isEqualTo(1);
        initializer.run(); initializer.run();
        assertThat(jdbc.queryForObject("select count(*) from courses", Long.class)).isEqualTo(1);
        assertThat(jdbc.queryForObject("select count(*) from app_users", Long.class)).isEqualTo(3);
        assertThat(jdbc.queryForObject("select count(*) from course_reviews", Long.class)).isEqualTo(1);
    }
}
