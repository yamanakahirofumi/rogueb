package net.hero.rogueb.world.repository;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
public class ServiceRepository {
    private final JdbcClient jdbcClient;

    public ServiceRepository(JdbcClient jdbcClient) {
        this.jdbcClient = jdbcClient;
    }

    public String findByType(int typeId) {
        return this.jdbcClient.sql("SELECT endpoint FROM Service WHERE service_type = :typeId")
                .param("typeId", typeId)
                .query(String.class)
                .optional()
                .orElse(null);
    }
}