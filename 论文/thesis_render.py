# -*- coding: utf-8 -*-
"""Markdown 解析引擎 + 图片插入"""
import re
import os
from docx.shared import Cm
from docx.enum.text import WD_ALIGN_PARAGRAPH
from thesis_config import *
from thesis_styles import (
    add_h1, add_h2, add_h3, add_body,
    add_abstract_title, add_abstract_body, add_keywords,
    add_ref_title, add_ref_entry, add_ack_title,
    add_table_title, add_figure_title,
    add_code_table, add_md_table,
    fmt_para,
)


def read_md(filename):
    path = os.path.join(CHAPTERS_DIR, filename)
    with open(path, "r", encoding="utf-8") as f:
        return f.read()


def add_figure(doc, img_path, caption):
    """插入图片（居中）+ 图标题（居中，图下方）"""
    if not os.path.exists(img_path):
        print(f"  [WARN] 图片不存在: {img_path}")
        return
    # 图片居中段落
    p = doc.add_paragraph()
    p.alignment = WD_ALIGN_PARAGRAPH.CENTER
    fmt_para(p, align=WD_ALIGN_PARAGRAPH.CENTER)
    run = p.add_run()
    run.add_picture(img_path, width=Cm(14))
    # 图标题
    add_figure_title(doc, caption)


def render_md(doc, md_content, mode="body"):
    """
    解析 Markdown 并写入 doc
    mode: body / abstract / references / ack
    支持语法：
      - # ## ### 标题
      - ``` 代码块
      - | 表格（含表标题行 "表X-X ..."）
      - ![图标题](figures/xxx.png)  插入图片
      - **加粗**
    """
    lines = md_content.split("\n")
    i = 0
    in_code = False
    code_buf = []
    tbl_hdr = None
    tbl_sep = False
    tbl_rows = []
    is_en_abs = False

    while i < len(lines):
        line = lines[i]

        # ---- 代码块 ----
        if line.strip().startswith("```"):
            if in_code:
                add_code_table(doc, "\n".join(code_buf))
                code_buf = []
                in_code = False
            else:
                in_code = True
            i += 1
            continue
        if in_code:
            code_buf.append(line)
            i += 1
            continue

        # ---- 表格 ----
        if line.strip().startswith("|"):
            if tbl_hdr is None:
                tbl_hdr = line
                tbl_sep = False
                tbl_rows = []
            elif not tbl_sep and re.match(r'^\|[\s\-:|]+\|$', line.strip()):
                tbl_sep = True
            else:
                tbl_rows.append(line)
            i += 1
            if i >= len(lines) or not lines[i].strip().startswith("|"):
                if tbl_hdr and tbl_rows:
                    add_md_table(doc, tbl_hdr, tbl_rows)
                    doc.add_paragraph("")
                tbl_hdr = None
                tbl_rows = []
            continue

        stripped = line.strip()

        # ---- 空行/分隔线 ----
        if stripped == "" or stripped == "---":
            i += 1
            continue

        # ---- 图片：![caption](path) ----
        img_match = re.match(r'^!\[(.+?)\]\((.+?)\)$', stripped)
        if img_match:
            caption = img_match.group(1)
            rel_path = img_match.group(2)
            img_path = os.path.join(BASE_DIR, rel_path)
            add_figure(doc, img_path, caption)
            i += 1
            continue

        # ---- 表标题行（如 "表4-1 系统软件环境"）----
        if mode == "body" and re.match(r'^表\d', stripped):
            add_table_title(doc, stripped)
            i += 1
            continue

        # ---- # 一级标题 ----
        if stripped.startswith("# "):
            title = stripped[2:].strip()
            if mode == "abstract":
                if title in ("摘 要", "摘要"):
                    add_abstract_title(doc, "摘  要", is_en=False)
                    is_en_abs = False
                elif title == "Abstract":
                    doc.add_page_break()
                    add_abstract_title(doc, "Abstract", is_en=True)
                    is_en_abs = True
                else:
                    add_h1(doc, title)
            elif mode == "references":
                add_ref_title(doc)
            elif mode == "ack":
                add_ack_title(doc)
            else:
                add_h1(doc, title)
            i += 1
            continue

        # ---- ## 二级标题 ----
        if stripped.startswith("## "):
            add_h2(doc, stripped[3:].strip())
            i += 1
            continue

        # ---- ### 三级标题 ----
        if stripped.startswith("### "):
            add_h3(doc, stripped[4:].strip())
            i += 1
            continue

        # ---- 关键词行 ----
        if mode == "abstract":
            if re.match(r'^\*\*关键词[：:]?\*\*', stripped):
                kw = re.sub(r'^\*\*关键词[：:]\*\*\s*', '', stripped)
                add_keywords(doc, "关键词：", kw)
                i += 1
                continue
            if re.match(r'^\*\*Keywords[：:]?\*\*', stripped):
                kw = re.sub(r'^\*\*Keywords[：:]\*\*\s*', '', stripped)
                add_keywords(doc, "Keywords: ", kw)
                i += 1
                continue

        # ---- 参考文献条目 ----
        if mode == "references":
            if re.match(r'^\[\d+\]', stripped):
                add_ref_entry(doc, stripped)
                i += 1
                continue

        # ---- 普通段落 ----
        if mode == "abstract":
            add_abstract_body(doc, stripped, is_en=is_en_abs)
        elif mode == "references":
            add_ref_entry(doc, stripped)
        elif mode == "ack":
            add_body(doc, stripped)
        else:
            add_body(doc, stripped)

        i += 1
