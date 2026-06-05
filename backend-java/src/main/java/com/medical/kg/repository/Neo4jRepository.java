package com.medical.kg.repository;

import org.neo4j.driver.Driver;
import org.neo4j.driver.Record;
import org.neo4j.driver.Result;
import org.neo4j.driver.Session;
import org.springframework.stereotype.Repository;

import java.util.Collections;
import java.util.List;
import java.util.Map;

@Repository
public class Neo4jRepository {

    private final Driver driver;

    public Neo4jRepository(Driver driver) {
        this.driver = driver;
    }

    /**
     * 执行只读 Cypher 查询，返回 Record 列表。
     * 仅允许 MATCH / RETURN / LIMIT / OPTIONAL MATCH / WITH / WHERE / ORDER BY 等只读操作。
     */
    public List<Record> executeRead(String cypher, Map<String, Object> params) {
        try (Session session = driver.session()) {
            Result result = session.run(cypher, params);
            return result.list();
        }
    }

    public List<Record> executeRead(String cypher) {
        return executeRead(cypher, Collections.emptyMap());
    }
}
