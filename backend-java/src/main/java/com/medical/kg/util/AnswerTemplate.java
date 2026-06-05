package com.medical.kg.util;

import com.medical.kg.domain.enums.QuestionTypeEnum;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class AnswerTemplate {

    private static final Map<QuestionTypeEnum, String> templates = Map.ofEntries(
            Map.entry(QuestionTypeEnum.disease_symptom, "{entity}的典型症状包括：{result}"),
            Map.entry(QuestionTypeEnum.symptom_disease, "出现{symptom}症状可能患有的疾病包括：{result}"),
            Map.entry(QuestionTypeEnum.disease_cause, "{entity}可能的病因包括：{result}"),
            Map.entry(QuestionTypeEnum.disease_acompany, "{entity}可能引发的并发症包括：{result}"),
            Map.entry(QuestionTypeEnum.disease_not_food, "{entity}患者忌食的食物包括：{result}"),
            Map.entry(QuestionTypeEnum.disease_do_food, "{entity}患者建议食用的食物包括：{result}"),
            Map.entry(QuestionTypeEnum.food_not_disease, "忌食{food}的疾病包括：{result}"),
            Map.entry(QuestionTypeEnum.food_do_disease, "建议食用{food}的疾病包括：{result}"),
            Map.entry(QuestionTypeEnum.disease_drug, "{entity}的治疗药物包括：{result}"),
            Map.entry(QuestionTypeEnum.drug_disease, "{drug}可用于治疗以下疾病：{result}"),
            Map.entry(QuestionTypeEnum.disease_check, "{entity}通常需要做的检查包括：{result}"),
            Map.entry(QuestionTypeEnum.check_disease, "需要做{check}检查的疾病包括：{result}"),
            Map.entry(QuestionTypeEnum.disease_prevent, "{entity}的预防措施包括：{result}"),
            Map.entry(QuestionTypeEnum.disease_lasttime, "{entity}的治疗周期一般为：{result}"),
            Map.entry(QuestionTypeEnum.disease_cureway, "{entity}的治疗方式包括：{result}"),
            Map.entry(QuestionTypeEnum.disease_cureprob, "{entity}的治愈概率约为：{result}"),
            Map.entry(QuestionTypeEnum.disease_easyget, "{entity}的易感人群包括：{result}"),
            Map.entry(QuestionTypeEnum.disease_desc, "关于{entity}的基本信息：{result}")
    );

    public String getTemplate(QuestionTypeEnum questionType) {
        return templates.getOrDefault(questionType, "关于您的问题，以下是相关信息：{result}");
    }

    public String format(QuestionTypeEnum questionType, Map<String, String> placeholders, String result) {
        String template = getTemplate(questionType);
        for (Map.Entry<String, String> entry : placeholders.entrySet()) {
            template = template.replace("{" + entry.getKey() + "}", entry.getValue());
        }
        template = template.replace("{result}", result);
        return template;
    }
}
