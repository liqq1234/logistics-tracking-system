# -*- coding: utf-8 -*-
"""页面设置工具：页边距、页眉、页脚页码、分节"""
from docx.oxml.ns import qn, nsdecls
from docx.oxml import parse_xml
from thesis_config import *
from thesis_styles import fmt_run
from docx.enum.text import WD_ALIGN_PARAGRAPH


def setup_section_margins(section):
    section.top_margin    = M_TOP
    section.bottom_margin = M_BOTTOM
    section.left_margin   = M_LEFT
    section.right_margin  = M_RIGHT


def add_header(section, text=HEADER_TEXT):
    header = section.header
    header.is_linked_to_previous = False
    p = header.paragraphs[0] if header.paragraphs else header.add_paragraph()
    p.text = ""
    run = p.add_run(text)
    fmt_run(run, size=SZ_FIG)
    p.alignment = WD_ALIGN_PARAGRAPH.CENTER


def add_page_number(section, start=None, fmt="decimal"):
    footer = section.footer
    footer.is_linked_to_previous = False
    for p in footer.paragraphs:
        p.text = ""
    fp = footer.paragraphs[0] if footer.paragraphs else footer.add_paragraph()
    fp.alignment = WD_ALIGN_PARAGRAPH.CENTER

    run1 = fp.add_run()
    fmt_run(run1, size=SZ_FIG)
    run1._element.append(parse_xml(f'<w:fldChar {nsdecls("w")} w:fldCharType="begin"/>'))
    run2 = fp.add_run()
    fmt_run(run2, size=SZ_FIG)
    run2._element.append(parse_xml(f'<w:instrText {nsdecls("w")} xml:space="preserve"> PAGE </w:instrText>'))
    run3 = fp.add_run()
    run3._element.append(parse_xml(f'<w:fldChar {nsdecls("w")} w:fldCharType="end"/>'))

    sectPr = section._sectPr
    pgNum = sectPr.find(qn('w:pgNumType'))
    if pgNum is None:
        pgNum = parse_xml(f'<w:pgNumType {nsdecls("w")}/>')
        sectPr.append(pgNum)
    pgNum.set(qn('w:fmt'), fmt)
    if start is not None:
        pgNum.set(qn('w:start'), str(start))


def clear_footer(section):
    footer = section.footer
    footer.is_linked_to_previous = False
    for p in footer.paragraphs:
        p.text = ""


def add_section(doc):
    s = doc.add_section()
    s.start_type = 2  # NEW_PAGE
    return s
