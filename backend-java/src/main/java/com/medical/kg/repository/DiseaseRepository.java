package com.medical.kg.repository;

import com.medical.kg.domain.entity.DiseaseEntity;
import org.springframework.data.neo4j.repository.Neo4jRepository;
import org.springframework.data.neo4j.repository.query.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DiseaseRepository extends Neo4jRepository<DiseaseEntity, String> {

    // 查询指定疾病的所有症状
    @Query("MATCH (d:Disease {name: $name})-[r:has_symptom]->(s:Symptom) RETURN d.name as disease, type(r) as relation, s.name as symptom")
    List<Object[]> findSymptomsByDisease(@Param("name") String name);

    // 查询指定疾病的推荐药品
    @Query("MATCH (d:Disease {name: $name})-[r:recommand_drug]->(drug:Drug) RETURN d.name as disease, type(r) as relation, drug.name as drug")
    List<Object[]> findRecommandDrugByDisease(@Param("name") String name);

    // 查询指定疾病的常用药品
    @Query("MATCH (d:Disease {name: $name})-[r:common_drug]->(drug:Drug) RETURN d.name as disease, type(r) as relation, drug.name as drug")
    List<Object[]> findCommonDrugByDisease(@Param("name") String name);

    // 查询指定疾病的必做检查
    @Query("MATCH (d:Disease {name: $name})-[r:need_check]->(check:Check) RETURN d.name as disease, type(r) as relation, check.name as checkName")
    List<Object[]> findNeedCheckByDisease(@Param("name") String name);

    // 查询推荐食用的食物
    @Query("MATCH (d:Disease {name: $name})-[r:do_eat]->(f:Food) RETURN d.name as disease, type(r) as relation, f.name as food")
    List<Object[]> findDoEatByDisease(@Param("name") String name);

    // 查询忌食的食物
    @Query("MATCH (d:Disease {name: $name})-[r:no_eat]->(f:Food) RETURN d.name as disease, type(r) as relation, f.name as food")
    List<Object[]> findNoEatByDisease(@Param("name") String name);

    // 查询推荐食用的食物（recommand_eat 关系）
    @Query("MATCH (d:Disease {name: $name})-[r:recommand_eat]->(f:Food) RETURN d.name as disease, type(r) as relation, f.name as food")
    List<Object[]> findRecommandEatByDisease(@Param("name") String name);

    // 查询并发症
    @Query("MATCH (d:Disease {name: $name})-[r:acompany_with]->(other:Disease) RETURN d.name as disease, type(r) as relation, other.name as accompanyDisease")
    List<Object[]> findAcompanyWithByDisease(@Param("name") String name);

    // 查询疾病所属科室
    @Query("MATCH (d:Disease {name: $name})-[r:belongs_to]->(dep:Department) RETURN d.name as disease, type(r) as relation, dep.name as department")
    List<Object[]> findDepartmentByDisease(@Param("name") String name);

    // 查询疾病的药品列表（drugs_of 关系）
    @Query("MATCH (d:Disease {name: $name})-[r:drugs_of]->(drug:Drug) RETURN d.name as disease, type(r) as relation, drug.name as drug")
    List<Object[]> findDrugsOfByDisease(@Param("name") String name);
}
