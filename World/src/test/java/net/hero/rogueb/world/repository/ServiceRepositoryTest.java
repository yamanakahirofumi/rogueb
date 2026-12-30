package net.hero.rogueb.world.repository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.jdbc.datasource.DriverManagerDataSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class ServiceRepositoryTest {
    private JdbcClient jdbcClient;
    private ServiceRepository serviceRepository;

    @BeforeEach
    void setUp() {
        DriverManagerDataSource dataSource = new DriverManagerDataSource();
        dataSource.setDriverClassName("org.h2.Driver");
        dataSource.setUrl("jdbc:h2:mem:service-repository;DB_CLOSE_DELAY=-1");
        dataSource.setUsername("sa");
        dataSource.setPassword("");
        this.jdbcClient = JdbcClient.create(dataSource);
        this.jdbcClient.sql("DROP TABLE IF EXISTS Service").update();
        this.jdbcClient.sql("CREATE TABLE Service (service_type INT NOT NULL, endpoint VARCHAR(255) NOT NULL)")
                .update();
        this.serviceRepository = new ServiceRepository(this.jdbcClient);
    }

    @Test
    void findByTypeReturnsMatchingEndpoint() {
        this.jdbcClient.sql("INSERT INTO Service (service_type, endpoint) VALUES (:typeId, :endpoint)")
                .param("typeId", 100)
                .param("endpoint", "http://world.example")
                .update();

        assertEquals("http://world.example", this.serviceRepository.findByType(100));
    }

    @Test
    void findByTypeReturnsNullWhenNoServiceMatches() {
        assertNull(this.serviceRepository.findByType(100));
    }
}