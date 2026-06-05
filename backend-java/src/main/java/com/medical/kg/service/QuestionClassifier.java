package com.medical.kg.service;

import com.medical.kg.domain.enums.QuestionTypeEnum;
import com.medical.kg.util.AhoCorasickUtil;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class QuestionClassifier {

    private final AhoCorasickUtil ahoCorasickUtil;

    /**
     * 问题类型 → 匹配模式列表（每个模式含正则 + 实体占位说明）
     * 匹配流程：先用 AC 自动机提取所有实体，替换后判断问题类型
     */
    private static final Map<QuestionTypeEnum, List<String>> PATTERNS = new LinkedHashMap<>();

    static {
        PATTERNS.put(QuestionTypeEnum.disease_symptom, List.of("症状", "有哪些症状", "什么症状", "临床表现", "表现"));
        PATTERNS.put(QuestionTypeEnum.symptom_disease, List.of("是什么病", "什么病", "可能是什么病", "可能是什么疾病", "是什么疾病", "可能患什么病"));
        PATTERNS.put(QuestionTypeEnum.disease_cause, List.of("原因", "病因", "什么原因", "为什么"));
        PATTERNS.put(QuestionTypeEnum.disease_acompany, List.of("并发症", "伴随", "并发", "合并"));
        PATTERNS.put(QuestionTypeEnum.disease_not_food, List.of("忌食", "不能吃", "不能吃什么", "不能吃哪些", "忌口"));
        PATTERNS.put(QuestionTypeEnum.disease_do_food, List.of("吃什么", "宜吃", "建议吃", "适合吃", "推荐吃", "建议食用"));
        PATTERNS.put(QuestionTypeEnum.food_not_disease, List.of("什么人不能吃", "谁不能吃", "哪些人不适合吃", "不宜吃", "不能吃"));
        PATTERNS.put(QuestionTypeEnum.food_do_disease, List.of("什么人适合吃", "谁适合吃", "哪些人适合吃", "适合什么人吃"));
        PATTERNS.put(QuestionTypeEnum.disease_drug, List.of("药", "药物", "药品", "用什么药", "吃什么药", "用药"));
        PATTERNS.put(QuestionTypeEnum.drug_disease, List.of("治什么", "治疗什么", "对什么病", "用于"));
        PATTERNS.put(QuestionTypeEnum.disease_check, List.of("检查", "查什么", "做什么检查", "需要做什么检查"));
        PATTERNS.put(QuestionTypeEnum.check_disease, List.of("需要做什么检查", "什么病需要"));
        PATTERNS.put(QuestionTypeEnum.disease_prevent, List.of("预防", "如何预防", "怎么预防", "怎样预防"));
        PATTERNS.put(QuestionTypeEnum.disease_lasttime, List.of("多久", "多长时间", "周期", "疗程"));
        PATTERNS.put(QuestionTypeEnum.disease_cureway, List.of("治疗", "怎么治", "如何治疗", "治疗方法", "治疗方案"));
        PATTERNS.put(QuestionTypeEnum.disease_cureprob, List.of("治愈", "概率", "几率", "能治好吗", "能不能治好"));
        PATTERNS.put(QuestionTypeEnum.disease_easyget, List.of("哪些人", "易感", "高发人群", "容易得", "易得"));
        PATTERNS.put(QuestionTypeEnum.disease_desc, List.of("是什么", "什么是", "介绍", "说明", "描述"));
    }

    public QuestionClassifier(AhoCorasickUtil ahoCorasickUtil) {
        this.ahoCorasickUtil = ahoCorasickUtil;
    }

    /**
     * 分类结果
     */
    public static class ClassificationResult {
        private QuestionTypeEnum questionType;
        private String entityName;
        private String entityType;

        public ClassificationResult(QuestionTypeEnum questionType, String entityName, String entityType) {
            this.questionType = questionType;
            this.entityName = entityName;
            this.entityType = entityType;
        }

        public QuestionTypeEnum getQuestionType() { return questionType; }
        public String getEntityName() { return entityName; }
        public String getEntityType() { return entityType; }

        public boolean isValid() { return questionType != null && entityName != null && !entityName.isEmpty(); }
    }

    /**
     * 对用户问题进行分类
     */
    public ClassificationResult classify(String question) {
        if (question == null || question.trim().isEmpty()) {
            return new ClassificationResult(null, null, null);
        }

        // 1. 用 AC 自动机提取实体
        Map<String, List<String>> entities = ahoCorasickUtil.extractEntities(question);
        if (entities.isEmpty()) {
            return new ClassificationResult(QuestionTypeEnum.others, null, null);
        }

        // 2. 找到第一个（优先级最高）实体作为主实体
        Map.Entry<String, List<String>> primaryEntity = entities.entrySet().iterator().next();
        String entityType = primaryEntity.getKey();
        String entityName = primaryEntity.getValue().get(0);

        // 3. 替换实体名后的剩余文本
        String remaining = question;
        for (List<String> names : entities.values()) {
            for (String name : names) {
                remaining = remaining.replace(name, "___");
            }
        }

        // 4. 匹配问题类型
        for (Map.Entry<QuestionTypeEnum, List<String>> entry : PATTERNS.entrySet()) {
            for (String keyword : entry.getValue()) {
                if (remaining.contains(keyword)) {
                    return new ClassificationResult(entry.getKey(), entityName, entityType);
                }
            }
        }

        // 5. 如果只找到实体但没匹配到问题类型，返回 others 带走实体信息
        return new ClassificationResult(QuestionTypeEnum.others, entityName, entityType);
    }
}
