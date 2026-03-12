# -*- coding: utf-8 -*-
"""论文排版配置常量"""
import os
from docx.shared import Pt, Cm

BASE_DIR      = os.path.dirname(os.path.abspath(__file__))
TEMPLATE_PATH = os.path.join(BASE_DIR, "人大学院毕业设计（创作）说明书通用模板202602.docx")
CHAPTERS_DIR  = os.path.join(BASE_DIR, "chapters")
FIGURES_DIR   = os.path.join(BASE_DIR, "figures")
OUTPUT_PATH   = os.path.join(BASE_DIR, "毕业设计说明书_吴俊杰.docx")

# 字号
SZ_H1   = Pt(14)    # 四号  → 一级标题
SZ_H2   = Pt(12)    # 小四  → 二级标题
SZ_H3   = Pt(12)    # 小四  → 三级标题
SZ_BODY = Pt(12)    # 小四  → 正文
SZ_FIG  = Pt(10.5)  # 五号  → 图/表标题、参考文献、摘要

# 字体
FT_HEI  = "黑体"
FT_SONG = "宋体"
FT_EN   = "Times New Roman"

# 固定行距 21 磅
LS_21 = Pt(21)

# 页边距
M_TOP    = Cm(2.5)
M_BOTTOM = Cm(2.5)
M_LEFT   = Cm(3.0)
M_RIGHT  = Cm(2.5)

HEADER_TEXT = "广州科技职业技术大学毕业设计（创作）说明书"
