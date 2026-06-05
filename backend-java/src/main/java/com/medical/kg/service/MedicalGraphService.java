package com.medical.kg.service;

import com.medical.kg.domain.enums.QuestionTypeEnum;
import com.medical.kg.repository.Neo4jRepository;
import com.medical.kg.service.QuestionClassifier.ClassificationResult;
import com.medical.kg.util.AnswerTemplate;
import com.medical.kg.util.CypherBuilder;
import org.neo4j.driver.Record;
import org.neo4j.driver.Value;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class MedicalGraphService {

    private final Neo4jRepository neo4jRepository;
    private final QuestionClassifier questionClassifier;
    private final CypherBuilder cypherBuilder;
    private final AnswerTemplate answerTemplate;
    private final DeepSeekService deepSeekService;

    public MedicalGraphService(Neo4jRepository neo4jRepository,
                               QuestionClassifier questionClassifier,
                               CypherBuilder cypherBuilder,
                               AnswerTemplate answerTemplate,
                               DeepSeekService deepSeekService) {
        this.neo4jRepository = neo4jRepository;
        this.questionClassifier = questionClassifier;
        this.cypherBuilder = cypherBuilder;
        this.answerTemplate = answerTemplate;
        this.deepSeekService = deepSeekService;
    }

    /**
     * 聊天主入口——先尝试图谱查询，失败则 fallback 到大模型
     */
    public ChatResult chat(String question) {
        // 1. 问题分类
        ClassificationResult classification = questionClassifier.classify(question);

        // 2. 如果能识别出实体 + 问题类型，走图谱查询
        if (classification.isValid()) {
            try {
                String graphAnswer = queryGraph(classification.getQuestionType(),
                        classification.getEntityName(),
                        classification.getEntityType());
                if (graphAnswer != null && !graphAnswer.contains("未查询到相关信息")) {
                    return new ChatResult(graphAnswer, true, "graph");
                }
            } catch (Exception e) {
                // 图谱查询失败，fallback 到大模型
            }
        }

        // 3. Fallback：调用 DeepSeek 大模型
        try {
            String llmAnswer = deepSeekService.chat(question);
            return new ChatResult(llmAnswer, true, "llm");
        } catch (Exception e) {
            return new ChatResult("抱歉，暂时无法回答您的问题，请稍后再试。", false, "error");
        }
    }

    /**
     * 执行图谱查询，返回自然语言回答
     */
    private String queryGraph(QuestionTypeEnum questionType, String entityName, String entityType) {
        // 1. 构建 Cypher
        String cypher = cypherBuilder.buildCypher(questionType, entityName, entityType);
        Map<String, Object> params = Map.of("entityName", entityName);

        // 2. 执行查询
        List<Record> records = neo4jRepository.executeRead(cypher, params);

        if (records.isEmpty()) {
            return "未查询到相关信息。";
        }

        // 3. 格式化结果
        String resultStr = formatGraphResult(questionType, records);

        // 4. 填充模板
        Map<String, String> placeholders = new HashMap<>();
        placeholders.put("entity", entityName);
        placeholders.put("symptom", entityName);
        placeholders.put("food", entityName);
        placeholders.put("drug", entityName);
        placeholders.put("check", entityName);

        return answerTemplate.format(questionType, placeholders, resultStr);
    }

    /**
     * 将图谱查询结果格式化为可读文本
     */
    private String formatGraphResult(QuestionTypeEnum questionType, List<Record> records) {
        if (records.isEmpty()) return "无数据";

        return switch (questionType) {
            case disease_symptom, symptom_disease,
                 disease_acompany, disease_not_food, disease_do_food,
                 food_not_disease, food_do_disease,
                 disease_drug, drug_disease,
                 disease_check, check_disease -> {
                List<String> items = records.stream()
                        .map(r -> {
                            // 取返回结果中最后一个非 name 的列值
                            for (String key : r.keys()) {
                                if (!key.equals("d.name") && !key.equals("d") && !"d.name".equals(key)) {
                                    Value val = r.get(key);
                                    if (!val.isNull()) return val.asString();
                                }
                            }
                            return "";
                        })
                        .filter(s -> !s.isEmpty())
                        .distinct()
                        .collect(Collectors.toList());
                yield items.isEmpty() ? "无数据" : String.join("、", items);
            }
            case disease_cause, disease_prevent,
                 disease_lasttime, disease_cureway,
                 disease_cureprob, disease_easyget, disease_desc -> {
                // 属性查询，取属性值
                String attr = records.stream()
                        .map(r -> {
                            for (String key : r.keys()) {
                                if (!"d.name".equals(key) && !"name".equals(key)) {
                                    Value val = r.get(key);
                                    if (!val.isNull()) return val.asString();
                                }
                            }
                            return "";
                        })
                        .filter(s -> !s.isEmpty())
                        .findFirst()
                        .orElse("无数据");
                yield attr;
            }
            default -> "无法处理该类型的查询结果。";
        };
    }

    /**
     * 聊天结果
     */
    public static class ChatResult {
        private final String answer;
        private final boolean success;
        private final String source; // "graph" 或 "llm" 或 "error"

        public ChatResult(String answer, boolean success, String source) {
            this.answer = answer;
            this.success = success;
            this.source = source;
        }

        public String getAnswer() { return answer; }
        public boolean isSuccess() { return success; }
        public String getSource() { return source; }
    }
}
