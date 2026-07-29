#!/usr/bin/env python3
"""Generate yudao-server/.../sql/h2/schema-and-data.sql from init.sql"""
import re
from pathlib import Path

ROOT = Path(__file__).resolve().parents[2]
src = ROOT / 'script/sql/init.sql'
dst = ROOT / 'yudao-server/src/main/resources/sql/h2/schema-and-data.sql'

text = src.read_text(encoding='utf-8')
text = re.sub(r'^SET NAMES .*$', '', text, flags=re.M)
text = re.sub(r'^SET FOREIGN_KEY_CHECKS\s*=\s*\d+\s*;?\s*$', '', text, flags=re.M)
text = re.sub(r'\s+CHARACTER SET\s+\w+', '', text, flags=re.I)
text = re.sub(r'\s+COLLATE\s+\w+', '', text, flags=re.I)
text = re.sub(
    r'\)\s*ENGINE\s*=\s*\w+(?:\s+AUTO_INCREMENT\s*=\s*\d+)?(?:\s+CHARACTER SET\s*=\s*\w+)?(?:\s+COLLATE\s*=\s*\w+)?(?:\s+COMMENT\s*=\s*(\'[^\']*\'))?',
    lambda m: ')' + (f" COMMENT {m.group(1)}" if m.group(1) else ''),
    text,
    flags=re.I,
)
text = re.sub(r'\s+USING\s+BTREE', '', text, flags=re.I)
text = re.sub(r'`(\w+)`\s+ASC', r'`\1`', text, flags=re.I)
text = re.sub(r'`(\w+)`\s+DESC', r'`\1`', text, flags=re.I)
text = re.sub(r'\s+ON UPDATE CURRENT_TIMESTAMP', '', text, flags=re.I)
text = re.sub(r'\bbit\(1\)', 'BOOLEAN', text, flags=re.I)
text = re.sub(r"\bb'0'", 'FALSE', text)
text = re.sub(r"\bb'1'", 'TRUE', text)
text = re.sub(r'\btinyint\(\d+\)', 'TINYINT', text, flags=re.I)
text = re.sub(
    r',?\s*\n\s*((?:UNIQUE\s+)?(?:INDEX|KEY))\s+(?:`[^`]+`|\w+)\s*\([^)]*\)(?:\s+COMMENT\s+\'[^\']*\')?',
    '',
    text,
    flags=re.I,
)
text = re.sub(r'^CREATE\s+(?:UNIQUE\s+)?INDEX\s+.*?;\s*$', '', text, flags=re.M | re.I)
text = re.sub(r',(\s*\n\s*\))', r'\1', text)
text = re.sub(r'(PRIMARY\s+KEY\s*\([^)]*\))\s+COMMENT\s+\'[^\']*\'', r'\1', text, flags=re.I)
text = re.sub(r'[ \t]+\n', '\n', text)
text = re.sub(r'\n{3,}', '\n\n', text)

header = """-- H2-compatible schema + seed data for local profile (generated from script/sql/init.sql)
-- MODE=MYSQL expected in JDBC URL
-- Reset: delete ./data/ and restart
-- Note: secondary indexes stripped (H2 requires globally unique index names)
-- Regenerate: python3 script/sql/generate-h2-schema.py

"""
dst.parent.mkdir(parents=True, exist_ok=True)
dst.write_text(header + text.strip() + '\n', encoding='utf-8')
print(f'Wrote {dst}')
