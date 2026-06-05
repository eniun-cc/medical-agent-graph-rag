#!/usr/bin/env python3
# coding: utf-8
# File: build_medicalgraph.py
# Author: Adapted from lhy<lhy_in_blcu@126.com> for Medical Agent Graph RAG project
# Description: 从 medical.json 读取医疗数据，构建 Neo4j 知识图谱节点和关系

import os
import json
import sys
from neo4j import GraphDatabase
from tqdm import tqdm


class MedicalGraph:
    def __init__(self, uri="bolt://localhost:7687", user=None, password=None):
        cur_dir = os.path.dirname(os.path.abspath(__file__))
        self.data_path = os.path.join(cur_dir, 'data', 'medical.json')
        if not os.path.exists(self.data_path):
            print(f"[ERROR] 数据文件不存在: {self.data_path}")
            print("请确保 medical.json 已放在 kg-python/data/ 目录下。")
            sys.exit(1)
        print(f"[INFO] 连接 Neo4j: {uri}")
        if user and password:
            self.driver = GraphDatabase.driver(uri, auth=(user, password))
        else:
            self.driver = GraphDatabase.driver(uri, auth=None)
        # 验证连接
        with self.driver.session() as session:
            session.run("RETURN 1")
        print(f"[INFO] Neo4j 连接成功")

    def close(self):
        self.driver.close()

    '''读取文件'''
    def read_nodes(self):
        # 共7类节点
        drugs = []          # 药品
        foods = []          # 食物
        checks = []         # 检查
        departments = []    # 科室
        producers = []      # 药品生产商
        diseases = []       # 疾病
        symptoms = []       # 症状

        disease_infos = []  # 疾病信息

        # 构建节点实体关系
        rels_department = []        # 科室－科室关系
        rels_noteat = []            # 疾病－忌吃食物关系
        rels_doeat = []             # 疾病－宜吃食物关系
        rels_recommandeat = []      # 疾病－推荐吃食物关系
        rels_commonddrug = []       # 疾病－通用药品关系
        rels_recommanddrug = []     # 疾病－热门药品关系
        rels_check = []             # 疾病－检查关系
        rels_drug_producer = []     # 厂商－药物关系
        rels_symptom = []           # 疾病症状关系
        rels_acompany = []          # 疾病并发关系
        rels_category = []          # 疾病与科室之间的关系

        # 统计行数
        total_lines = sum(1 for _ in open(self.data_path, 'r', encoding='utf-8'))
        print(f"[INFO] 共发现 {total_lines} 条疾病记录")

        count = 0
        for data in tqdm(open(self.data_path, 'r', encoding='utf-8'), total=total_lines, desc="读取数据"):
            count += 1
            data_json = json.loads(data)
            disease = data_json['name']
            disease_dict = {
                'name': disease, 'desc': '', 'prevent': '', 'cause': '',
                'easy_get': '', 'cure_department': '', 'cure_way': '',
                'cure_lasttime': '', 'symptom': '', 'cured_prob': ''
            }
            diseases.append(disease)

            if 'symptom' in data_json:
                symptoms += data_json['symptom']
                for symptom in data_json['symptom']:
                    rels_symptom.append([disease, symptom])

            if 'acompany' in data_json:
                for acompany in data_json['acompany']:
                    rels_acompany.append([disease, acompany])

            for key in ['desc', 'prevent', 'cause']:
                if key in data_json:
                    disease_dict[key] = data_json[key]

            if 'get_prob' in data_json:
                disease_dict['get_prob'] = data_json['get_prob']

            if 'easy_get' in data_json:
                disease_dict['easy_get'] = data_json['easy_get']

            if 'cure_department' in data_json:
                cure_department = data_json['cure_department']
                if len(cure_department) == 1:
                    rels_category.append([disease, cure_department[0]])
                if len(cure_department) == 2:
                    big = cure_department[0]
                    small = cure_department[1]
                    rels_department.append([small, big])
                    rels_category.append([disease, small])
                disease_dict['cure_department'] = cure_department
                departments += cure_department

            if 'cure_way' in data_json:
                disease_dict['cure_way'] = data_json['cure_way']
            if 'cure_lasttime' in data_json:
                disease_dict['cure_lasttime'] = data_json['cure_lasttime']
            if 'cured_prob' in data_json:
                disease_dict['cured_prob'] = data_json['cured_prob']

            if 'common_drug' in data_json:
                common_drug = data_json['common_drug']
                for drug in common_drug:
                    rels_commonddrug.append([disease, drug])
                drugs += common_drug

            if 'recommand_drug' in data_json:
                recommand_drug = data_json['recommand_drug']
                drugs += recommand_drug
                for drug in recommand_drug:
                    rels_recommanddrug.append([disease, drug])

            if 'not_eat' in data_json:
                not_eat = data_json['not_eat']
                for _not in not_eat:
                    rels_noteat.append([disease, _not])
                foods += not_eat
                do_eat = data_json['do_eat']
                for _do in do_eat:
                    rels_doeat.append([disease, _do])
                foods += do_eat
                recommand_eat = data_json['recommand_eat']
                for _recommand in recommand_eat:
                    rels_recommandeat.append([disease, _recommand])
                foods += recommand_eat

            if 'check' in data_json:
                check = data_json['check']
                for _check in check:
                    rels_check.append([disease, _check])
                checks += check

            if 'drug_detail' in data_json:
                drug_detail = data_json['drug_detail']
                producer = [i.split('(')[0] for i in drug_detail]
                rels_drug_producer += [
                    [i.split('(')[0], i.split('(')[-1].replace(')', '')]
                    for i in drug_detail
                ]
                producers += producer

            disease_infos.append(disease_dict)

        return (set(drugs), set(foods), set(checks), set(departments),
                set(producers), set(symptoms), set(diseases), disease_infos,
                rels_check, rels_recommandeat, rels_noteat, rels_doeat,
                rels_department, rels_commonddrug, rels_drug_producer,
                rels_recommanddrug, rels_symptom, rels_acompany, rels_category)

    '''建立节点（批量）'''
    def create_node(self, label, nodes):
        batch = list(nodes)
        if not batch:
            return
        with self.driver.session() as session:
            session.run(
                f"UNWIND $batch AS name CREATE (n:{label} {{name: name}})",
                batch=batch
            )
        print(f"  {label}: 创建 {len(batch)} 个节点")

    '''创建知识图谱中心疾病的节点（批量）'''
    def create_diseases_nodes(self, disease_infos):
        batch = [
            {
                'name': d['name'],
                'desc': d.get('desc', ''),
                'prevent': d.get('prevent', ''),
                'cause': d.get('cause', ''),
                'easy_get': d.get('easy_get', ''),
                'cure_lasttime': d.get('cure_lasttime', ''),
                'cure_department': str(d.get('cure_department', '')),
                'cure_way': d.get('cure_way', ''),
                'cured_prob': d.get('cured_prob', ''),
            }
            for d in disease_infos
        ]
        with self.driver.session() as session:
            session.run(
                "UNWIND $batch AS d "
                "CREATE (n:Disease {name: d.name, desc: d.desc, prevent: d.prevent, "
                "cause: d.cause, easy_get: d.easy_get, cure_lasttime: d.cure_lasttime, "
                "cure_department: d.cure_department, cure_way: d.cure_way, "
                "cured_prob: d.cured_prob})",
                batch=batch
            )
        print(f"  Disease: 创建 {len(batch)} 个节点")

    '''创建知识图谱实体节点类型schema'''
    def create_graphnodes(self):
        (Drugs, Foods, Checks, Departments, Producers, Symptoms, Diseases,
         disease_infos, rels_check, rels_recommandeat, rels_noteat, rels_doeat,
         rels_department, rels_commonddrug, rels_drug_producer, rels_recommanddrug,
         rels_symptom, rels_acompany, rels_category) = self.read_nodes()

        print(f"\n[INFO] 共解析到: "
              f"疾病{len(Diseases)}, 药品{len(Drugs)}, 食物{len(Foods)}, "
              f"检查{len(Checks)}, 科室{len(Departments)}, "
              f"生产商{len(Producers)}, 症状{len(Symptoms)}")

        print("\n[STEP 1/6] 创建疾病节点...")
        self.create_diseases_nodes(disease_infos)

        print("[STEP 2/6] 创建药品节点...")
        self.create_node('Drug', Drugs)

        print("[STEP 3/6] 创建食物节点...")
        self.create_node('Food', Foods)

        print("[STEP 4/6] 创建检查节点...")
        self.create_node('Check', Checks)

        print("[STEP 5/6] 创建科室节点...")
        self.create_node('Department', Departments)

        print("[STEP 6/6] 创建生产商和症状节点...")
        self.create_node('Producer', Producers)
        self.create_node('Symptom', Symptoms)

        return (rels_check, rels_recommandeat, rels_noteat, rels_doeat,
                rels_department, rels_commonddrug, rels_drug_producer,
                rels_recommanddrug, rels_symptom, rels_acompany, rels_category)

    '''创建实体关系边（批量）'''
    def create_relationship(self, start_node, end_node, edges, rel_type, rel_name):
        # 去重处理
        unique = list(set(['###'.join(e) for e in edges]))
        all_count = len(unique)
        print(f"[REL] {rel_name} ({rel_type}): {all_count} 条关系")

        # 分批处理，每批 500 条
        batch_size = 500
        with self.driver.session() as session:
            total_created = 0
            for i in range(0, len(unique), batch_size):
                batch_data = []
                for edge_str in unique[i:i + batch_size]:
                    p, q = edge_str.split('###')
                    batch_data.append({'p': p, 'q': q})

                try:
                    result = session.run(
                        f"UNWIND $batch AS row "
                        f"MATCH (p:{start_node} {{name: row.p}}) "
                        f"MATCH (q:{end_node} {{name: row.q}}) "
                        f"CREATE (p)-[r:{rel_type} {{name: $rname}}]->(q) "
                        f"RETURN count(r) AS created",
                        batch=batch_data, rname=rel_name
                    )
                    created = result.single()['created']
                    total_created += created
                except Exception as e:
                    print(f"  [WARN] 批次失败: {e}")

                if (i // batch_size + 1) % 20 == 0:
                    print(f"  {rel_name}: {total_created}/{all_count}")

        print(f"[DONE] {rel_name}: 成功创建 {total_created}/{all_count} 条")

    def create_graphrels(self):
        (Drugs, Foods, Checks, Departments, Producers, Symptoms, Diseases,
         disease_infos, rels_check, rels_recommandeat, rels_noteat, rels_doeat,
         rels_department, rels_commonddrug, rels_drug_producer, rels_recommanddrug,
         rels_symptom, rels_acompany, rels_category) = self.read_nodes()

        print("\n[INFO] 开始创建 11 类关系...")

        rels_config = [
            ('Disease', 'Food', rels_recommandeat, 'recommand_eat', '推荐食谱'),
            ('Disease', 'Food', rels_noteat, 'no_eat', '忌吃'),
            ('Disease', 'Food', rels_doeat, 'do_eat', '宜吃'),
            ('Department', 'Department', rels_department, 'belongs_to', '属于'),
            ('Disease', 'Drug', rels_commonddrug, 'common_drug', '常用药品'),
            ('Producer', 'Drug', rels_drug_producer, 'drugs_of', '生产药品'),
            ('Disease', 'Drug', rels_recommanddrug, 'recommand_drug', '好评药品'),
            ('Disease', 'Check', rels_check, 'need_check', '诊断检查'),
            ('Disease', 'Symptom', rels_symptom, 'has_symptom', '症状'),
            ('Disease', 'Disease', rels_acompany, 'acompany_with', '并发症'),
            ('Disease', 'Department', rels_category, 'belongs_to', '所属科室'),
        ]

        for start_node, end_node, edges, rel_type, rel_name in rels_config:
            self.create_relationship(start_node, end_node, edges, rel_type, rel_name)

    '''导出词典（备用）'''
    def export_data(self):
        (Drugs, Foods, Checks, Departments, Producers, Symptoms, Diseases,
         disease_infos, *_) = self.read_nodes()

        dict_dir = os.path.join(os.path.dirname(os.path.abspath(__file__)), 'dict')
        os.makedirs(dict_dir, exist_ok=True)

        files_data = [
            ('drug.txt', Drugs), ('food.txt', Foods), ('check.txt', Checks),
            ('department.txt', Departments), ('producer.txt', Producers),
            ('symptom.txt', Symptoms), ('disease.txt', Diseases),
        ]
        for fname, data in files_data:
            path = os.path.join(dict_dir, fname)
            with open(path, 'w', encoding='utf-8') as f:
                f.write('\n'.join(sorted(data)))
            print(f"[EXPORT] {fname}: {len(data)} 条")


if __name__ == '__main__':
    print("=" * 60)
    print("  医疗知识图谱数据导入工具 (Medical Agent Graph RAG)")
    print("=" * 60)

    uri = os.environ.get('NEO4J_URI', 'bolt://localhost:7687')
    user = os.environ.get('NEO4J_USER', '')
    password = os.environ.get('NEO4J_PASSWORD', '')

    handler = MedicalGraph(uri=uri, user=user or None, password=password or None)

    print("\n[STEP 1] 读取并解析数据...")
    rels = handler.create_graphnodes()

    print("\n[STEP 2] 创建图谱关系...")
    handler.create_graphrels()

    print("\n[STEP 3] 导出词典文件...")
    handler.export_data()

    handler.close()

    print("\n" + "=" * 60)
    print("  知识图谱构建完成！")
    print("=" * 60)
