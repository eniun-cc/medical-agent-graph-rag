package com.medical.kg.domain.entity;

import lombok.Data;
import org.springframework.data.neo4j.core.schema.Id;
import org.springframework.data.neo4j.core.schema.Node;

@Node("Producer")
@Data
public class ProducerEntity {
    @Id
    private String name;
}
