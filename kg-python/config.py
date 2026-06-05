#!/usr/bin/env python3
# coding: utf-8
# File: config.py
# Description: Neo4j 连接配置（供 build_medicalgraph.py 使用）

# Neo4j 连接配置（可通过环境变量覆盖）
NEO4J_CONFIG = {
    "uri": "bolt://localhost:7687",
    "user": "neo4j",
    "password": "medical_kg_2024",
}

# 数据文件路径
DATA_PATH = "data/medical.json"
