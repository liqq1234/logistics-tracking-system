# -*- coding: utf-8 -*-
"""
论文自动排版入口脚本 (build_thesis.py)
广州科技职业技术大学毕业设计（创作）说明书

模块结构：
  thesis_config.py    — 路径、字号、字体等常量
  thesis_styles.py    — fmt_run / fmt_para / add_h1 / add_body 等段落工具
  thesis_pagesetup.py — 页边距 / 页眉 / 页脚页码 / 分节
  thesis_render.py    — Markdown 解析引擎（含图片插入）
  build_thesis.py     — 主流程（本文件）
"""

import os
from docx import Document

from thesis_config import TEMPLATE_PATH, OUTPUT_PATH
from thesis_pagesetup import (
    setup_section_margins, add_header, add_page_number,
    clear_footer, add_section,
)
from thesis_render import render_md, read_md


def main():
    print("=" * 60)
    print("论文自动排版脚本  build_thesis.py")
    print("广州科技职业技术大学 模板规范")
    print("=" * 60)

    # ---- 加载模板 ----
    print(f"\n[1] 加载模板: {TEMPLATE_PATH}")
    if not os.path.exists(TEMPLATE_PATH):
        print("  [ERROR] 模板文件不存在!")
        return
    doc = Document(TEMPLATE_PATH)

    # ---- 检查模板样式 ----
    print("\n[2] 检查模板样式:")
    avail = [s.name for s in doc.styles if s.type is not None]
    for k in ["Heading 1", "Heading 2", "Heading 3", "Normal",
              "中文摘要标题", "英文摘要标题", "参考文献标题", "致谢标题", "代码展示"]:
        print(f"  {'✓' if k in avail else '✗'} {k}")

    print(f"\n[3] 模板段落数: {len(doc.paragraphs)}")

    # ==================== 第一节：封面（模板自带，不编页码） ====================
    sec0 = doc.sections[0]
    setup_section_margins(sec0)
    clear_footer(sec0)

    # ==================== 第二节：摘要（有页眉，不编页码） ====================
    sec_abs = add_section(doc)
    setup_section_margins(sec_abs)
    add_header(sec_abs)
    clear_footer(sec_abs)

    print("\n[4] 写入摘要...")
    render_md(doc, read_md("00-摘要.md"), mode="abstract")

    # ==================== 第三节：正文（页码从1开始） ====================
    sec_body = add_section(doc)
    setup_section_margins(sec_body)
    add_header(sec_body)
    add_page_number(sec_body, start=1, fmt="decimal")

    chapter_files = [
        ("01-绪论.md",           "第1章"),
        ("02-相关技术介绍.md",   "第2章"),
        ("03-系统分析与设计.md", "第3章"),
        ("04-系统实现.md",       "第4章"),
        ("05-系统测试.md",       "第5章"),
        ("06-总结与展望.md",     "第6章"),
    ]

    for idx, (fn, label) in enumerate(chapter_files):
        print(f"\n[5-{idx+1}] 写入 {label}: {fn}")
        render_md(doc, read_md(fn), mode="body")
        if idx < len(chapter_files) - 1:
            doc.add_page_break()

    # ---- 参考文献 ----
    doc.add_page_break()
    print("\n[6] 写入参考文献...")
    render_md(doc, read_md("07-参考文献.md"), mode="references")

    # ---- 致谢 ----
    doc.add_page_break()
    print("\n[7] 写入致谢...")
    render_md(doc, read_md("08-致谢.md"), mode="ack")

    # ---- 保存 ----
    print(f"\n[8] 保存: {OUTPUT_PATH}")
    doc.save(OUTPUT_PATH)
    print("\n" + "=" * 60)
    print("论文生成完成!")
    print(f"输出: {OUTPUT_PATH}")
    print("=" * 60)


if __name__ == "__main__":
    main()
