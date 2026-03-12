# -*- coding: utf-8 -*-
"""字体/段落格式工具函数 + 各类段落添加函数"""
import re
from docx.shared import Pt
from docx.enum.text import WD_ALIGN_PARAGRAPH, WD_LINE_SPACING
from docx.enum.table import WD_TABLE_ALIGNMENT
from docx.oxml.ns import qn, nsdecls
from docx.oxml import parse_xml
from thesis_config import *


def _set_rfonts(run, cn, en):
    r = run._element
    rPr = r.find(qn('w:rPr'))
    if rPr is None:
        rPr = parse_xml(f'<w:rPr {nsdecls("w")}></w:rPr>')
        r.insert(0, rPr)
    rFonts = rPr.find(qn('w:rFonts'))
    if rFonts is None:
        rFonts = parse_xml(f'<w:rFonts {nsdecls("w")}/>')
        rPr.insert(0, rFonts)
    rFonts.set(qn('w:eastAsia'), cn)
    rFonts.set(qn('w:ascii'), en)
    rFonts.set(qn('w:hAnsi'), en)


def fmt_run(run, cn=FT_SONG, en=FT_EN, size=SZ_BODY, bold=False):
    run.font.size = size
    run.font.name = en
    run.bold = bold
    _set_rfonts(run, cn, en)


def fmt_para(p, align=None, spacing=LS_21, sb=Pt(0), sa=Pt(0),
             indent=None, left=None):
    pf = p.paragraph_format
    pf.line_spacing_rule = WD_LINE_SPACING.EXACTLY
    pf.line_spacing = spacing
    pf.space_before = sb
    pf.space_after = sa
    if align is not None:
        pf.alignment = align
    if indent is not None:
        pf.first_line_indent = indent
    if left is not None:
        pf.left_indent = left


def _blank_line(doc):
    p = doc.add_paragraph("")
    fmt_para(p)
    return p


def _parse_bold(p, text, cn=FT_SONG, en=FT_EN, size=SZ_BODY):
    parts = re.split(r'(\*\*.*?\*\*)', text)
    for part in parts:
        if part.startswith('**') and part.endswith('**'):
            run = p.add_run(part[2:-2])
            fmt_run(run, cn=cn, en=en, size=size, bold=True)
        else:
            run = p.add_run(part)
            fmt_run(run, cn=cn, en=en, size=size)


# ==================== 段落类型 ====================

def add_h1(doc, text):
    _blank_line(doc)
    p = doc.add_paragraph()
    run = p.add_run(text)
    fmt_run(run, cn=FT_HEI, size=SZ_H1, bold=True)
    fmt_para(p, align=WD_ALIGN_PARAGRAPH.LEFT)
    try:
        p.style = doc.styles['Heading 1']
        for r in p.runs:
            fmt_run(r, cn=FT_HEI, size=SZ_H1, bold=True)
        fmt_para(p, align=WD_ALIGN_PARAGRAPH.LEFT)
    except KeyError:
        pass
    _blank_line(doc)
    return p


def add_h2(doc, text):
    _blank_line(doc)
    p = doc.add_paragraph()
    run = p.add_run(text)
    fmt_run(run, cn=FT_HEI, size=SZ_H2, bold=True)
    fmt_para(p, align=WD_ALIGN_PARAGRAPH.LEFT)
    try:
        p.style = doc.styles['Heading 2']
        for r in p.runs:
            fmt_run(r, cn=FT_HEI, size=SZ_H2, bold=True)
        fmt_para(p, align=WD_ALIGN_PARAGRAPH.LEFT)
    except KeyError:
        pass
    return p


def add_h3(doc, text):
    p = doc.add_paragraph()
    run = p.add_run(text)
    fmt_run(run, cn=FT_HEI, size=SZ_H3, bold=True)
    fmt_para(p, align=WD_ALIGN_PARAGRAPH.LEFT)
    try:
        p.style = doc.styles['Heading 3']
        for r in p.runs:
            fmt_run(r, cn=FT_HEI, size=SZ_H3, bold=True)
        fmt_para(p, align=WD_ALIGN_PARAGRAPH.LEFT)
    except KeyError:
        pass
    return p


def add_body(doc, text):
    p = doc.add_paragraph()
    _parse_bold(p, text)
    fmt_para(p, align=WD_ALIGN_PARAGRAPH.JUSTIFY, indent=Pt(24))
    return p


def add_abstract_title(doc, text, is_en=False):
    _blank_line(doc)
    p = doc.add_paragraph()
    run = p.add_run(text)
    fmt_run(run, cn=FT_HEI, size=SZ_H1, bold=True)
    fmt_para(p, align=WD_ALIGN_PARAGRAPH.CENTER)
    style_name = "英文摘要标题" if is_en else "中文摘要标题"
    try:
        p.style = doc.styles[style_name]
        for r in p.runs:
            fmt_run(r, cn=FT_HEI, size=SZ_H1, bold=True)
        fmt_para(p, align=WD_ALIGN_PARAGRAPH.CENTER)
    except KeyError:
        pass
    _blank_line(doc)
    return p


def add_abstract_body(doc, text, is_en=False):
    p = doc.add_paragraph()
    _parse_bold(p, text, size=SZ_FIG)
    fmt_para(p, align=WD_ALIGN_PARAGRAPH.JUSTIFY, indent=Pt(21))
    return p


def add_keywords(doc, label, text):
    p = doc.add_paragraph()
    rl = p.add_run(label)
    fmt_run(rl, cn=FT_HEI, size=SZ_FIG, bold=True)
    rt = p.add_run(text)
    fmt_run(rt, size=SZ_FIG)
    fmt_para(p, align=WD_ALIGN_PARAGRAPH.LEFT)
    return p


def add_ref_title(doc):
    _blank_line(doc)
    p = doc.add_paragraph()
    run = p.add_run("参考文献")
    fmt_run(run, cn=FT_HEI, size=SZ_H2, bold=True)
    fmt_para(p, align=WD_ALIGN_PARAGRAPH.CENTER)
    try:
        p.style = doc.styles['参考文献标题']
        for r in p.runs:
            fmt_run(r, cn=FT_HEI, size=SZ_H2, bold=True)
        fmt_para(p, align=WD_ALIGN_PARAGRAPH.CENTER)
    except KeyError:
        pass
    _blank_line(doc)
    return p


def add_ref_entry(doc, text):
    p = doc.add_paragraph()
    run = p.add_run(text)
    fmt_run(run, size=SZ_FIG)
    fmt_para(p, align=WD_ALIGN_PARAGRAPH.JUSTIFY)
    return p


def add_ack_title(doc):
    _blank_line(doc)
    p = doc.add_paragraph()
    run = p.add_run("致 谢")
    fmt_run(run, cn=FT_HEI, size=SZ_H1, bold=True)
    fmt_para(p, align=WD_ALIGN_PARAGRAPH.CENTER)
    try:
        p.style = doc.styles['致谢标题']
        for r in p.runs:
            fmt_run(r, cn=FT_HEI, size=SZ_H1, bold=True)
        fmt_para(p, align=WD_ALIGN_PARAGRAPH.CENTER)
    except KeyError:
        pass
    _blank_line(doc)
    return p


def add_table_title(doc, text):
    p = doc.add_paragraph()
    run = p.add_run(text)
    fmt_run(run, cn=FT_HEI, size=SZ_FIG, bold=True)
    fmt_para(p, align=WD_ALIGN_PARAGRAPH.CENTER)
    return p


def add_figure_title(doc, text):
    """图标题：5号 黑体 居中 置于图下方"""
    p = doc.add_paragraph()
    run = p.add_run(text)
    fmt_run(run, cn=FT_HEI, size=SZ_FIG, bold=True)
    fmt_para(p, align=WD_ALIGN_PARAGRAPH.CENTER)
    return p


def add_code_table(doc, code_text):
    table = doc.add_table(rows=1, cols=1)
    table.style = "Table Grid"
    table.alignment = WD_TABLE_ALIGNMENT.CENTER
    cell = table.rows[0].cells[0]
    cell.paragraphs[0].clear()
    lines = code_text.strip().split("\n")
    for idx, line in enumerate(lines):
        p = cell.paragraphs[0] if idx == 0 else cell.add_paragraph()
        run = p.add_run(line)
        run.font.name = "Consolas"
        run.font.size = Pt(9)
        _set_rfonts(run, "Consolas", "Consolas")
        pf = p.paragraph_format
        pf.space_before = Pt(0)
        pf.space_after = Pt(0)
        pf.line_spacing_rule = WD_LINE_SPACING.EXACTLY
        pf.line_spacing = Pt(14)
    try:
        for p in cell.paragraphs:
            p.style = doc.styles["代码展示"]
    except KeyError:
        pass


def add_md_table(doc, header_line, rows):
    headers = [c.strip() for c in header_line.strip("|").split("|")]
    nc = len(headers)
    table = doc.add_table(rows=1, cols=nc)
    table.style = "Table Grid"
    table.alignment = WD_TABLE_ALIGNMENT.CENTER
    for i, h in enumerate(headers):
        cell = table.rows[0].cells[i]
        cell.text = ""
        p = cell.paragraphs[0]
        run = p.add_run(h)
        fmt_run(run, cn=FT_HEI, size=SZ_FIG, bold=True)
        p.alignment = WD_ALIGN_PARAGRAPH.CENTER
    for row_text in rows:
        cells = [c.strip() for c in row_text.strip("|").split("|")]
        row = table.add_row()
        for i, t in enumerate(cells):
            if i < nc:
                cell = row.cells[i]
                cell.text = ""
                p = cell.paragraphs[0]
                run = p.add_run(t)
                fmt_run(run, size=SZ_FIG)
                p.alignment = WD_ALIGN_PARAGRAPH.CENTER
