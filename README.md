# Medical Agent Graph RAG

基于 **Agent + Graph RAG** 的医疗知识图谱问答系统。

用户可通过自然语言查询疾病、症状、药品、食物、检查等医学信息，系统从 **Neo4j 知识图谱**中检索结构化医学证据，结合 **DeepSeek 大模型**生成准确、安全的回答。

> 本项目知识图谱数据与问答设计参考了 [QASystemOnMedicalKG](https://github.com/liuhuanyong/QASystemOnMedicalKG)，在此感谢原作者的贡献。

---

## 技术栈

### 后端（Java 17 + Spring Boot 3.2.5）

| 组件 | 技术选型 | 用途 |
|------|---------|------|
| 框架 | Spring Boot 3.2.5 | RESTful API 服务 |
| 图数据库 | Neo4j 5.26.26 + Spring Data Neo4j | 医疗知识图谱存储与查询 |
| 大模型 | DeepSeek API | LLM 问答（图谱查询 fallback） |
| 文本匹配 | Aho-Corasick（ahocorasick 0.6.3） | AC 自动机医学实体识别 |
| 构建工具 | Maven 3.9.9 | 项目构建与依赖管理 |

### 前端（Vue 3 + Vite 4）

| 组件 | 技术选型 | 用途 |
|------|---------|------|
| 框架 | Vue 3 + Vite 4 | 前端单页应用 |
| UI 组件 | Element Plus | 聊天界面与 UI 组件 |
| 请求库 | Axios | 后端 API 通信 |

---

## 项目结构

```
medical-agent-graph-rag/
├── backend-java/                          # Spring Boot 后端
│   ├── src/main/java/com/medical/kg/
│   │   ├── MedicalKgAgentApplication.java # 入口
│   │   ├── config/                        # 配置类（Neo4j/DeepSeek/CORS）
│   │   ├── controller/                    # REST API 控制器
│   │   │   └── ChatController.java        # POST /api/kg/chat
│   │   ├── domain/
│   │   │   ├── dto/                       # 请求响应 DTO
│   │   │   ├── entity/                    # 7种图谱映射实体
│   │   │   └── enums/                     # 实体/关系/问题类型/安全/工具枚举
│   │   ├── repository/
│   │   │   ├── DiseaseRepository.java     # Spring Data Neo4j 仓储（11+ 查询）
│   │   │   └── Neo4jRepository.java       # 通用 Cypher 执行器
│   │   ├── service/
│   │   │   ├── MedicalGraphService.java   # ★ 核心编排器
│   │   │   ├── QuestionClassifier.java    # AC 自动机问题分类
│   │   │   ├── DeepSeekService.java       # LLM 问答服务
│   │   │   └── IntentService.java         # API 入口封装
│   │   ├── util/
│   │   │   ├── AhoCorasickUtil.java       # 医学实体识别
│   │   │   ├── CypherBuilder.java         # 18种问答 → Cypher
│   │   │   └── AnswerTemplate.java        # 中文回答模板
│   │   └── agent/tool/
│   │       ├── AgentTool.java             # 抽象基类
│   │       ├── DiseaseQATool.java         # 5个 Agent QA 工具
│   │       └── ToolRegistry.java          # 工具注册中心
│   └── src/main/resources/
│       ├── application.yml                # 主配置
│       ├── cypher/                        # Cypher 模板文件
│       └── dict/                          # 医学实体词典（7类）
├── frontend-vue/                          # Vue 3 前端
│   ├── src/
│   │   ├── views/ChatView.vue             # 聊天主界面
│   │   ├── api/chat.js                    # Axios API 封装
│   │   └── router/index.js                # Vue Router
│   ├── vite.config.js                     # Vite 配置（含代理）
│   └── package.json
├── kg-python/                             # Python 数据导入工具
│   ├── build_medicalgraph.py              # 图谱构建脚本
│   ├── config.py                          # Neo4j 连接配置
│   └── requirements.txt
├── tools/                                 # 本地开发工具
│   ├── jdk/jdk-17.0.12+7/                 # JDK 17
│   ├── maven/apache-maven-3.9.9/          # Maven
│   └── neo4j/neo4j-community-5.26.26/     # Neo4j
├── scripts/                               # 启动脚本
├── docs/                                  # 设计文档
└── .env                                   # 环境变量配置
```

---

## 核心架构

```
                 ┌────────────────────────────────────────────────┐
                 │                 前端 Vue 3                     │
                 │      POST /api/kg/chat  ← Axios → 编辑框       │
                 └──────────────────┬─────────────────────────────┘
                                    │
                 ┌──────────────────▼─────────────────────────────┐
                 │           Spring Boot 后端 (port:8080)          │
                 │                                                │
                 │  ChatController → IntentService                │
                 │       ↓                                       │
                 │  MedicalGraphService (核心编排)                │
                 │       ↓                                       │
                 │  ┌─ QuestionClassifier (AC自动机)               │
                 │  │  ↓                                          │
                 │  │  CypherBuilder → Neo4jRepository             │
                 │  │  ↓                                          │
                 │  │  AnswerTemplate → 回答模板填充                │
                 │  │  ↓                                          │
                 │  └─ 失败 → DeepSeekService (LLM fallback)       │
                 └──────────────────┬─────────────────────────────┘
                                    │
                 ┌──────────────────▼─────────────────────────────┐
                 │       Neo4j 5.26.26 知识图谱                   │
                 │                                                │
                 │  44,112 节点          291,167 关系              │
                 │  Disease  Drug        has_symptom  no_eat       │
                 │  Food     Check       do_eat       recommand_eat│
                 │  Department  Producer  acompany_with           │
                 │  Symptom              belongs_to  drugs_of      │
                 └────────────────────────────────────────────────┘
```

### 数据流

```
用户输入 → AC自动机提取实体 → 替换实体 → 关键词匹配问题类型
     ├─ 匹配成功 → CypherBuilder → 参数化查询 → Neo4j → 格式化 → 模板回答
     └─ 未匹配或查询为空 → DeepSeek API → LLM回答
```

### Agent 工具

| 工具 | 触发场景 |
|------|---------|
| DiseaseQA | 疾病相关问题（症状/原因/预防/治疗/饮食） |
| DrugQA | 药品相关问题 |
| SymptomQA | 症状相关问题 |
| FoodQA | 食物相关问答 |
| CheckQA | 检查相关问题 |

---

## 环境要求

| 工具 | 最低版本 |
|------|---------|
| JDK | 17+ |
| Maven | 3.8+ |
| Node.js | 18+ |
| Neo4j | 5.x |
| Python | 3.9+（仅数据导入需要） |

---

## 快速开始

### 1. 克隆项目

```bash
git clone <your-repo-url>
cd medical-agent-graph-rag
```

### 2. 配置 Neo4j 数据库

项目内已包含 Neo4j 5.26.26 Community，也可使用已有实例。

#### 使用项目内嵌 Neo4j（推荐）

```bash
# Windows
scripts\start-neo4j.bat

# 或直接执行
tools\neo4j\neo4j-community-5.26.26\bin\neo4j.bat console
```

首次启动后访问 http://localhost:7474，初始账号 `neo4j`，密码 `123456`。

> **注意**：当前配置文件为无认证模式（`dbms.security.auth_enabled=false`），
> 如需开启认证请修改 `conf/neo4j.conf`。

#### 使用已有 Neo4j 实例

确认 Bolt 端口为 `localhost:7687`，修改 `application.yml` 中的连接信息。

### 3. 导入医疗知识图谱数据

```bash
cd kg-python

# 创建 conda 环境
conda create -n medical-kg python=3.10 -y
conda activate medical-kg
pip install neo4j tqdm

# 运行导入脚本
python build_medicalgraph.py
```

导入完成后：**44,112 节点 + 291,167 关系**。

### 4. 启动后端

```bash
cd backend-java

# Windows
set JAVA_HOME=D:\path\to\jdk-17
mvn spring-boot:run
```

后端默认运行在 **http://localhost:8080**。

### 5. 启动前端

```bash
cd frontend-vue

npm install
npm run dev
```

前端默认运行在 **http://localhost:5173**，已配置代理到后端 `/api` 路径。

---

## API 文档

### 聊天接口

```
POST /api/kg/chat
Content-Type: application/json

{
    "question": "感冒有哪些症状？",
    "sessionId": "optional-session-id"
}
```

**响应示例：**

```json
{
    "answer": "感冒的典型症状包括：打喷嚏、鼻塞、流清水样鼻涕、咽部不适、咳嗽、发热等。",
    "success": true,
    "source": "graph"
}
```

| 字段 | 说明 |
|------|------|
| `answer` | 回答文本 |
| `success` | 是否成功 |
| `source` | 数据来源：`graph`（图谱）、`llm`（大模型）、`error`（错误） |

### 健康检查

```
GET /api/kg/health

响应: OK
```

---

## 知识图谱结构

### 实体类型（7 类，44,112 节点）

| 标签 | 数量 | 说明 |
|------|:----:|------|
| Disease | 8,808 | 疾病（含病因/预防/治疗/症状等属性） |
| Drug | 3,828 | 药品 |
| Food | 4,870 | 食物 |
| Check | 3,353 | 医学检查 |
| Department | 54 | 科室 |
| Producer | 17,201 | 药品生产商 |
| Symptom | 5,998 | 症状 |

### 关系类型（10 种，291,167 条）

| 关系 | 数量 | 语义 |
|------|:----:|------|
| has_symptom | 54,717 | 疾病 → 症状 |
| recommand_drug | 59,467 | 疾病 → 推荐药品 |
| common_drug | 14,649 | 疾病 → 常用药品 |
| need_check | 39,425 | 疾病 → 检查 |
| acompany_with | 12,029 | 疾病 → 并发症 |
| recommand_eat | 40,236 | 疾病 → 推荐食谱 |
| do_eat | 22,238 | 疾病 → 宜吃食物 |
| no_eat | 22,247 | 疾病 → 忌食食物 |
| drugs_of | 17,315 | 生产商 → 药品 |
| belongs_to | 8,844 | 科室 → 科室 / 疾病 → 科室 |

### 问答类型（18 种）

| 类型 | 示例问题 |
|------|---------|
| DISEASE_SYMPTOM | 感冒有哪些症状？ |
| SYMPTOM_DISEASE | 出现发热可能是什么病？ |
| DISEASE_CAUSE | 高血压的病因是什么？ |
| DISEASE_ACOMPANY | 糖尿病的并发症有哪些？ |
| DISEASE_NOT_FOOD | 胃炎患者不能吃什么？ |
| DISEASE_DO_FOOD | 高血压患者宜吃什么？ |
| FOOD_NOT_DISEASE | 什么人不能吃辣椒？ |
| FOOD_DO_DISEASE | 什么人适合吃大蒜？ |
| DISEASE_DRUG | 感冒应该吃什么药？ |
| DRUG_DISEASE | 阿司匹林治什么病？ |
| DISEASE_CHECK | 肝炎需要做什么检查？ |
| CHECK_DISEASE | 需要做胃镜的疾病有哪些？ |
| DISEASE_PREVENT | 如何预防心脏病？ |
| DISEASE_LASTTIME | 肺炎的治疗周期是多久？ |
| DISEASE_CUREWAY | 湿疹怎么治疗？ |
| DISEASE_CUREPROB | 肺癌的治愈概率是多少？ |
| DISEASE_EASYGET | 哪些人容易得糖尿病？ |
| DISEASE_DESC | 什么是冠心病？ |

---

## 开发指南

### 添加新的实体词典

编辑 `backend-java/src/main/resources/dict/` 下的对应 `.txt` 文件，每行一个实体名称。
AhoCorasickUtil 在应用启动时自动加载所有词典文件。

### 添加新的问答类型

1. 在 `QuestionTypeEnum.java` 中添加枚举值
2. 在 `CypherBuilder.java` 的 `switch` 中添加 Cypher 模板
3. 在 `QuestionClassifier.java` 的 `PATTERNS` 中添加匹配关键词
4. 在 `AnswerTemplate.java` 中添加回答模板

### 添加新的 Agent 工具

1. 在 `AgentToolEnum.java` 中添加枚举值
2. 创建 `XxxQATool.java` 继承 `AgentTool`
3. 在 `ToolRegistry.java` 中注册

---

## 部署

### 后端打包

```bash
cd backend-java
mvn clean package -DskipTests
java -jar target/medical-kg-rag-1.0.0.jar
```

### 前端构建

```bash
cd frontend-vue
npm run build
# 构建产物在 dist/ 目录
```

---

## 本地启动流程

项目自带了 JDK、Maven、Neo4j（在 `tools/` 目录下），无需额外安装。Node.js 需要本机已安装。

打开三个 CMD 终端窗口，按顺序启动：

### 窗口1 — Neo4j 数据库

```cmd
cd /d D:\code\workbody\kg_agent\medical-agent-graph-rag
scripts\start-neo4j-simple.bat
```

看到 `Started.` 表示 Neo4j 就绪，保持窗口运行。

### 窗口2 — 后端

```cmd
cd /d D:\code\workbody\kg_agent\medical-agent-graph-rag
call scripts\setup-env.bat
cd backend-java
mvn spring-boot:run
```

看到 `Started MedicalKgAgentApplication` 表示后端就绪，端口 8080。

首次启动会下载 Maven 依赖（几百 MB），之后走本地缓存秒起。

### 窗口3 — 前端

```cmd
cd /d D:\code\workbody\kg_agent\medical-agent-graph-rag\frontend-vue
npm install
npm run dev
```

浏览器打开 `http://localhost:5173` 即可使用。

### 退出

后端和 Neo4j 窗口按 `Ctrl+C` 正常退出，前端随意。

---

## License

MIT
