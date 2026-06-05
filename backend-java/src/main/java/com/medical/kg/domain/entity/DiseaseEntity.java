package com.medical.kg.domain.entity;

import lombok.Data;
import org.springframework.data.neo4j.core.schema.Id;
import org.springframework.data.neo4j.core.schema.Node;
import org.springframework.data.neo4j.core.schema.Property;

@Node("Disease")
@Data
public class DiseaseEntity {
    @Id
    private String name;
    private String desc;
    private String cause;
    private String prevent;
    @Property("cure_way")
    private String cureWay;
    @Property("cure_lasttime")
    private String cureLasttime;
    @Property("cured_prob")
    private String curedProb;
    @Property("easy_get")
    private String easyGet;
}
