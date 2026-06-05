package com.medical.kg.util;

import jakarta.annotation.PostConstruct;
import org.ahocorasick.trie.Emit;
import org.ahocorasick.trie.Trie;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.stream.Collectors;

@Component
public class AhoCorasickUtil {

    private final Map<String, Set<String>> entityDictionary = new HashMap<>();

    private Trie trie;

    @Value("classpath:dict/disease.txt")
    private Resource diseaseDict;

    @Value("classpath:dict/symptom.txt")
    private Resource symptomDict;

    @Value("classpath:dict/drug.txt")
    private Resource drugDict;

    @Value("classpath:dict/food.txt")
    private Resource foodDict;

    @Value("classpath:dict/check.txt")
    private Resource checkDict;

    @Value("classpath:dict/department.txt")
    private Resource departmentDict;

    @Value("classpath:dict/producer.txt")
    private Resource producerDict;

    @PostConstruct
    public void init() {
        try {
            loadDict("Disease", diseaseDict);
            loadDict("Symptom", symptomDict);
            loadDict("Drug", drugDict);
            loadDict("Food", foodDict);
            loadDict("Check", checkDict);
            loadDict("Department", departmentDict);
            loadDict("Producer", producerDict);

            // 构建AC自动机
            Trie.TrieBuilder builder = Trie.builder().onlyWholeWords().ignoreCase().ignoreOverlaps();
            for (Map.Entry<String, Set<String>> entry : entityDictionary.entrySet()) {
                for (String word : entry.getValue()) {
                    builder.addKeyword(word);
                }
            }
            this.trie = builder.build();
        } catch (Exception e) {
            throw new RuntimeException("Failed to initialize AhoCorasickUtil", e);
        }
    }

    private void loadDict(String type, Resource resource) throws Exception {
        Set<String> words = new HashSet<>();
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(resource.getInputStream(), StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String trimmed = line.trim();
                if (!trimmed.isEmpty()) {
                    words.add(trimmed);
                }
            }
        }
        entityDictionary.put(type, words);
    }

    /**
     * 从文本中识别出所有医学实体
     * @return Map<实体类型, List<实体名>>
     */
    public Map<String, List<String>> extractEntities(String text) {
        Map<String, List<String>> result = new HashMap<>();
        if (trie == null || text == null || text.isEmpty()) {
            return result;
        }

        Collection<Emit> emits = trie.parseText(text);
        for (Emit emit : emits) {
            String keyword = emit.getKeyword();
            String type = findEntityType(keyword);
            if (type != null) {
                result.computeIfAbsent(type, k -> new ArrayList<>()).add(keyword);
            }
        }
        return result;
    }

    private String findEntityType(String keyword) {
        for (Map.Entry<String, Set<String>> entry : entityDictionary.entrySet()) {
            if (entry.getValue().contains(keyword)) {
                return entry.getKey();
            }
        }
        return null;
    }

    public Set<String> getEntityByType(String type) {
        return entityDictionary.getOrDefault(type, Collections.emptySet());
    }

    public Map<String, Set<String>> getAllEntityDictionary() {
        return entityDictionary;
    }
}
