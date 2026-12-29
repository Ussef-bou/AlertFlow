package com.alertflow.simulateur.resolver;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Component
public class SourceIdResolver {

    private final JdbcTemplate jdbcTemplate;
    private Map<String, UUID> nameToId;

    public SourceIdResolver(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public synchronized UUID resolve(String sourceName) {
        if (nameToId == null) {
            load();
        }
        UUID id = nameToId.get(sourceName);
        if (id == null) {
            throw new IllegalStateException(
                    "Source introuvable en base : " + sourceName
                            + " — vérifie que init.sql a bien été exécuté"
            );
        }
        return id;
    }

    private void load() {
        Map<String, UUID> result = new HashMap<>();
        jdbcTemplate.query(
                "SELECT id, name FROM sources WHERE active = true",
                rs -> {
                    result.put(rs.getString("name"), UUID.fromString(rs.getString("id")));
                }
        );
        this.nameToId = result;
    }
}