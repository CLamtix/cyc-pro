#!/usr/bin/env python3
"""对比数据库与 DO 类，生成缺失表的 MySQL DDL 脚本。"""
import re
from collections import defaultdict
from pathlib import Path

import pymysql

ROOT = Path(__file__).resolve().parents[2]
OUT_DIR = ROOT / "sql/mysql"

MODULE_NAMES = {
    "mes": "MES 制造执行",
    "wms": "WMS 仓储",
    "erp": "ERP 企业资源",
    "crm": "CRM 客户管理",
    "ai": "AI 大模型",
    "iot": "IoT 物联网",
    "im": "IM 即时通讯",
    "member": "会员中心",
    "mp": "微信公众号",
    "mall": "商城（商品/营销/交易）",
    "report": "报表中心",
    "lottery": "彩票",
    "pay": "支付",
    "other": "其他",
}

JAVA_TYPE_MAP = {
    "Long": "bigint",
    "Integer": "int",
    "String": "varchar(255)",
    "Boolean": "bit(1)",
    "LocalDateTime": "datetime",
    "LocalDate": "date",
    "LocalTime": "time",
    "BigDecimal": "decimal(24,6)",
    "Double": "double",
    "Float": "float",
    "Byte": "tinyint",
    "Short": "smallint",
    "byte[]": "blob",
}

BASE_FIELDS = [
    ("creator", "varchar(64)", "DEFAULT ''", "创建者"),
    ("create_time", "datetime", "NOT NULL DEFAULT CURRENT_TIMESTAMP", "创建时间"),
    ("updater", "varchar(64)", "DEFAULT ''", "更新者"),
    ("update_time", "datetime", "NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP", "更新时间"),
    ("deleted", "bit(1)", "NOT NULL DEFAULT b'0'", "是否删除"),
]


def module_prefix(table: str) -> str:
    for p, m in [
        ("mes_", "mes"), ("wms_", "wms"), ("erp_", "erp"), ("crm_", "crm"),
        ("ai_", "ai"), ("iot_", "iot"), ("im_", "im"), ("member_", "member"),
        ("mp_", "mp"), ("product_", "mall"), ("promotion_", "mall"), ("trade_", "mall"),
        ("report_", "report"), ("dlt_", "lottery"), ("pay_", "pay"),
    ]:
        if table.startswith(p):
            return m
    return "other"


def extract_h2_tables(sql_content: str) -> dict[str, str]:
    sql_content = sql_content.replace("\r\n", "\n")
    results = {}
    lines = sql_content.split("\n")
    i = 0
    while i < len(lines):
        m = re.match(
            r'CREATE\s+TABLE\s+(?:IF\s+NOT\s+EXISTS\s+)?["`]?(\w+)["`]?\s*',
            lines[i],
            re.I,
        )
        if m:
            table = m.group(1)
            block = [lines[i]]
            i += 1
            while i < len(lines):
                block.append(lines[i])
                if re.search(r"\)\s*(?:COMMENT\s+.*)?;\s*$", lines[i]):
                    break
                i += 1
            results[table] = "\n".join(block)
        i += 1
    return results


def h2_to_mysql(block: str, table_name: str) -> str:
    s = block.replace("\r\n", "\n")
    s = re.sub(
        r'CREATE\s+TABLE\s+(?:IF\s+NOT\s+EXISTS\s+)?["`]?\w+["`]?\s*',
        f"CREATE TABLE IF NOT EXISTS `{table_name}` ",
        s,
        count=1,
        flags=re.I,
    )
    s = s.replace('"', "`")
    s = re.sub(r"bigint\s*\(\s*\d+\s*\)", "bigint", s, flags=re.I)
    s = re.sub(r"int\s*\(\s*\d+\s*\)", "int", s, flags=re.I)
    s = re.sub(
        r"`id`\s+bigint\s+NOT\s+NULL\s+GENERATED\s+BY\s+DEFAULT\s+AS\s+IDENTITY",
        "`id` bigint NOT NULL AUTO_INCREMENT",
        s,
        flags=re.I,
    )
    s = re.sub(
        r"bigint\s+NOT\s+NULL\s+GENERATED\s+BY\s+DEFAULT\s+AS\s+IDENTITY",
        "bigint NOT NULL AUTO_INCREMENT",
        s,
        flags=re.I,
    )
    s = re.sub(r"\btimestamp\b", "datetime", s, flags=re.I)
    s = re.sub(r"bit\s+NOT\s+NULL\s+DEFAULT\s+FALSE", "bit(1) NOT NULL DEFAULT b'0'", s, flags=re.I)
    s = re.sub(r"bit\s+NOT\s+NULL\s+DEFAULT\s+TRUE", "bit(1) NOT NULL DEFAULT b'1'", s, flags=re.I)
    s = re.sub(r"\bbit\s+NOT\s+NULL\b(?!\s*\()", "bit(1) NOT NULL", s, flags=re.I)
    s = re.sub(r"\bbit\s+NULL\b", "bit(1) NULL", s, flags=re.I)
    s = re.sub(r"(?<![(\d])\bbit\b(?!\()", "bit(1)", s, flags=re.I)
    for pat in [
        r"\bvarchar\s+NOT\s+NULL\b",
        r"\bvarchar\s+NULL\b",
        r"\bvarchar\s+DEFAULT\b",
        r"\bvarchar\s*,",
        r"\bvarchar\s*\)",
    ]:
        s = re.sub(pat, lambda m: m.group(0).replace("varchar", "varchar(255)"), s, flags=re.I)
    comment_m = re.search(r"COMMENT\s+'([^']*)'", s, re.I)
    table_comment = comment_m.group(1) if comment_m else table_name
    s = re.sub(r"COMMENT\s+'[^']*'\s*;?", "", s, flags=re.I)
    s = s.rstrip().rstrip(";").rstrip()
    s += (
        f" ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci "
        f"COMMENT = '{table_comment}';"
    )
    return s


def camel_to_snake(name: str) -> str:
    s1 = re.sub(r"(.)([A-Z][a-z]+)", r"\1_\2", name)
    return re.sub(r"([a-z0-9])([A-Z])", r"\1_\2", s1).lower()


def get_class_body(content: str) -> str:
    m = re.search(r"class\s+\w+DO\s+[^{]*\{", content)
    start = m.end()
    depth = 1
    i = start
    while i < len(content) and depth > 0:
        if content[i] == "{":
            depth += 1
        elif content[i] == "}":
            depth -= 1
        i += 1
    return content[start : i - 1]


def extract_javadoc_before(text: str, pos: int) -> str:
    chunk = text[:pos].rstrip()
    end = chunk.rfind("*/")
    if end == -1:
        return ""
    start = chunk.rfind("/**", 0, end)
    if start == -1:
        return ""
    for line in chunk[start + 3 : end].split("\n"):
        line = line.strip().lstrip("*").strip()
        if not line or line.startswith("@"):
            continue
        if "{@" in line:
            line = line.split("{@")[0].strip()
        if line:
            return line
    return ""


def get_table_comment(content: str) -> str:
    m = re.search(r"public\s+class\s+\w+DO[^{]*\{", content)
    if not m:
        return ""
    pre = content[: m.start()]
    end = pre.rfind("*/")
    start = pre.rfind("/**", 0, end)
    if start == -1:
        return ""
    for line in pre[start + 3 : end].split("\n"):
        line = line.strip().lstrip("*").strip()
        if line and not line.startswith("@"):
            return line.replace(" DO", "").strip()
    return ""


def parse_do_fields(content: str) -> list[tuple[str, str]]:
    body = get_class_body(content)
    fields: list[tuple[str, str]] = []
    for m in re.finditer(r"private\s+([\w.<>,\[\]]+)\s+(\w+)\s*;", body):
        jtype, fname = m.group(1).strip(), m.group(2)
        last_semi = body.rfind(";", 0, m.start())
        annos = body[last_semi + 1 : m.start()]
        if "@TableField(exist = false)" in annos or "@TableField(exist=false)" in annos:
            continue
        if fname in ("creator", "createTime", "updater", "updateTime", "deleted", "tenantId", "serialVersionUID"):
            continue
        comment = (extract_javadoc_before(body, m.start()) or fname).replace("'", "\\'")
        is_id = "@TableId" in annos
        col = camel_to_snake(fname)
        if "List<" in jtype or "Map<" in jtype or "Set<" in jtype or "typeHandler" in annos:
            col_type = "varchar(2000)"
        else:
            col_type = JAVA_TYPE_MAP.get(jtype.split("<")[0], "varchar(255)")
        if col.endswith("_url") or "notify_url" in col:
            col_type = "varchar(1024)"
        elif col in ("code", "no", "app_key", "mobile"):
            col_type = "varchar(64)"
        elif col == "remark":
            col_type = "varchar(500)"
        elif col == "name":
            col_type = "varchar(255)"
        elif col in ("content", "body") or col.endswith("_content"):
            col_type = "varchar(2000)"
        elif col in ("status", "type") or col.endswith("_status") or col.endswith("_type"):
            if col_type == "int":
                col_type = "tinyint"
        if is_id:
            entry = f"    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '{comment}'"
            fields.insert(0, ("id", entry))
        else:
            entry = f"    `{col}` {col_type} NULL COMMENT '{comment}'"
            fields.append((col, entry))
    return fields


def parse_do_ddl(table: str, content: str) -> str:
    table_comment = (get_table_comment(content) or table).replace("'", "\\'")
    has_tenant = "extends TenantBaseDO" in content
    fields = parse_do_fields(content)
    lines = [f[1] for f in fields]
    for bf in BASE_FIELDS:
        lines.append(f"    `{bf[0]}` {bf[1]} {bf[2]} COMMENT '{bf[3]}'")
    if has_tenant:
        lines.append("    `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号'")
    if not any(f[0] == "id" for f in fields):
        lines.insert(0, "    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号'")
    return (
        f"CREATE TABLE IF NOT EXISTS `{table}` (\n"
        + ",\n".join(lines)
        + ",\n    PRIMARY KEY (`id`)\n"
        + f") ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '{table_comment}';"
    )


def main():
    conn = pymysql.connect(
        host="192.168.1.200",
        port=3306,
        user="root",
        password="123456",
        database="ruoyi-vue-pro",
        charset="utf8mb4",
    )
    cur = conn.cursor()
    cur.execute("SHOW TABLES")
    db_tables = {row[0] for row in cur.fetchall()}
    conn.close()

    table_pattern = re.compile(r'@TableName\s*\(\s*(?:value\s*=\s*)?["\']([^"\']+)["\']')
    do_info = {}
    for do_file in ROOT.rglob("*DO.java"):
        p = str(do_file)
        if "/test/" in p or "/target/" in p:
            continue
        content = do_file.read_text(encoding="utf-8", errors="ignore")
        m = table_pattern.search(content)
        if m:
            do_info[m.group(1)] = {"file": do_file, "content": content}

    missing_tables = sorted(set(do_info.keys()) - db_tables)

    h2_ddl = {}
    for sf in ROOT.glob("yudao-module-*/src/test/resources/sql/create_tables.sql"):
        for table, block in extract_h2_tables(sf.read_text(encoding="utf-8", errors="ignore")).items():
            h2_ddl.setdefault(table, block)

    ddl_by_table = {}
    source_by_table = {}
    for table in missing_tables:
        if table in h2_ddl:
            ddl_by_table[table] = h2_to_mysql(h2_ddl[table], table)
            source_by_table[table] = "h2-test-sql"
        else:
            ddl_by_table[table] = parse_do_ddl(table, do_info[table]["content"])
            source_by_table[table] = "do-generated"

    groups = defaultdict(list)
    for table in missing_tables:
        groups[module_prefix(table)].append(table)

    written_files = []
    for mod, tables in sorted(groups.items()):
        fname = f"{mod}.sql" if mod != "other" else "missing-other.sql"
        fpath = OUT_DIR / fname
        lines = [
            "-- ----------------------------",
            f"-- {MODULE_NAMES.get(mod, mod)}模块建表脚本（缺失表补全）",
            f"-- 共 {len(tables)} 张表",
            "-- 说明：h2-test-sql=由模块测试 SQL 转换；do-generated=由 DO 类字段推断生成",
            "-- ----------------------------",
            "",
        ]
        for table in sorted(tables):
            lines += [
                "-- ----------------------------",
                f"-- {table} ({source_by_table[table]})",
                "-- ----------------------------",
                ddl_by_table[table],
                "",
            ]
        fpath.write_text("\n".join(lines), encoding="utf-8")
        written_files.append((fname, len(tables)))

    existing = sorted(set(do_info.keys()) & db_tables)
    mod_stats = defaultdict(int)
    for t in missing_tables:
        mod_stats[module_prefix(t)] += 1

    summary_lines = [
        "芋道 ruoyi-vue-pro 数据库缺失表分析报告",
        "=" * 50,
        "数据库: ruoyi-vue-pro @ 192.168.1.200:3306",
        f"数据库现有表: {len(db_tables)}",
        f"项目 DO 对应表: {len(do_info)}",
        f"已存在（DO 有、库有）: {len(existing)}",
        f"缺失（DO 有、库无）: {len(missing_tables)}",
        f"  - H2 测试 SQL 转换: {sum(1 for t in missing_tables if source_by_table[t] == 'h2-test-sql')}",
        f"  - DO 类推断生成: {sum(1 for t in missing_tables if source_by_table[t] == 'do-generated')}",
        "",
        "按模块缺失统计:",
    ]
    for mod, cnt in sorted(mod_stats.items(), key=lambda x: -x[1]):
        summary_lines.append(f"  {mod}: {cnt} 张表 -> sql/mysql/{mod}.sql")
    summary_lines += ["", "缺失表完整清单:"]
    for t in missing_tables:
        summary_lines.append(f"  {t} [{source_by_table[t]}] -> {do_info[t]['file'].relative_to(ROOT)}")
    (OUT_DIR / "missing-tables-summary.txt").write_text("\n".join(summary_lines), encoding="utf-8")

    print(f"Missing: {len(missing_tables)}, written: {written_files}")


if __name__ == "__main__":
    main()
