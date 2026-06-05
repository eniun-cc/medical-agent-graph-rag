package com.medical.kg.util;

import com.medical.kg.domain.enums.QuestionTypeEnum;
import org.springframework.stereotype.Component;

@Component
public class CypherBuilder {

    /**
     * 根据问题类型和实体名称构建Cypher查询
     */
    public String buildCypher(QuestionTypeEnum questionType, String entityName, String entityType) {
        String param = "$entityName";
        return switch (questionType) {
            case disease_symptom -> String.format(
                    "MATCH (d:%s {name: %s})-[r:has_symptom]->(s:Symptom) RETURN d.name, type(r) as relation, s.name", entityType, param);
            case symptom_disease -> String.format(
                    "MATCH (d:Disease)-[r:has_symptom]->(s:%s {name: %s}) RETURN d.name, type(r) as relation, s.name", entityType, param);
            case disease_cause -> String.format(
                    "MATCH (d:%s {name: %s}) RETURN d.name, d.cause as attribute", entityType, param);
            case disease_acompany -> String.format(
                    "MATCH (d:%s {name: %s})-[r:acompany_with]->(other:Disease) RETURN d.name, type(r) as relation, other.name", entityType, param);
            case disease_not_food -> String.format(
                    "MATCH (d:%s {name: %s})-[r:no_eat]->(f:Food) RETURN d.name, type(r) as relation, f.name", entityType, param);
            case disease_do_food -> String.format(
                    "MATCH (d:%s {name: %s})-[r:do_eat]->(f:Food) RETURN d.name, type(r) as relation, f.name", entityType, param);
            case food_not_disease -> String.format(
                    "MATCH (d:Disease)-[r:no_eat]->(f:%s {name: %s}) RETURN d.name, type(r) as relation, f.name", entityType, param);
            case food_do_disease -> String.format(
                    "MATCH (d:Disease)-[r:do_eat]->(f:%s {name: %s}) RETURN d.name, type(r) as relation, f.name", entityType, param);
            case disease_drug -> String.format(
                    "MATCH (d:%s {name: %s})-[r:recommand_drug]->(drug:Drug) RETURN d.name, type(r) as relation, drug.name UNION MATCH (d:%s {name: %s})-[r:common_drug]->(drug:Drug) RETURN d.name, type(r) as relation, drug.name", entityType, param, entityType, param);
            case drug_disease -> String.format(
                    "MATCH (d:Disease)-[r:recommand_drug]->(drug:%s {name: %s}) RETURN d.name, type(r) as relation, drug.name UNION MATCH (d:Disease)-[r:common_drug]->(drug:%s {name: %s}) RETURN d.name, type(r) as relation, drug.name", entityType, param, entityType, param);
            case disease_check -> String.format(
                    "MATCH (d:%s {name: %s})-[r:need_check]->(c:Check) RETURN d.name, type(r) as relation, c.name", entityType, param);
            case check_disease -> String.format(
                    "MATCH (d:Disease)-[r:need_check]->(c:%s {name: %s}) RETURN d.name, type(r) as relation, c.name", entityType, param);
            case disease_prevent -> String.format(
                    "MATCH (d:%s {name: %s}) RETURN d.name, d.prevent as attribute", entityType, param);
            case disease_lasttime -> String.format(
                    "MATCH (d:%s {name: %s}) RETURN d.name, d.cure_lasttime as attribute", entityType, param);
            case disease_cureway -> String.format(
                    "MATCH (d:%s {name: %s}) RETURN d.name, d.cure_way as attribute", entityType, param);
            case disease_cureprob -> String.format(
                    "MATCH (d:%s {name: %s}) RETURN d.name, d.cured_prob as attribute", entityType, param);
            case disease_easyget -> String.format(
                    "MATCH (d:%s {name: %s}) RETURN d.name, d.easy_get as attribute", entityType, param);
            case disease_desc -> String.format(
                    "MATCH (d:%s {name: %s}) RETURN d.name, d.desc as attribute", entityType, param);
            default -> throw new IllegalArgumentException("Unsupported question type: " + questionType);
        };
    }
}
