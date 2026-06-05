package com.medical.kg.domain.entity;

import lombok.Data;
import org.springframework.data.neo4j.core.schema.Id;
import org.springframework.data.neo4j.core.schema.Node;

@Node("Food")
@Data
public class FoodEntity {
    @Id
    private String name;
}
