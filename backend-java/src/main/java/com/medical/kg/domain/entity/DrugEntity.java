package com.medical.kg.domain.entity;

import lombok.Data;
import org.springframework.data.neo4j.core.schema.Id;
import org.springframework.data.neo4j.core.schema.Node;

@Node("Drug")
@Data
public class DrugEntity {
    @Id
    private String name;
}
