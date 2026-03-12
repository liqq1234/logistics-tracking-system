# -*- coding: utf-8 -*-
"""公共配置与工具函数"""
import os
import matplotlib
matplotlib.use('Agg')
import matplotlib.pyplot as plt
import matplotlib.patches as mpatches
from matplotlib.patches import FancyBboxPatch
import numpy as np

plt.rcParams['font.sans-serif'] = ['SimHei', 'Microsoft YaHei', 'STHeiti']
plt.rcParams['axes.unicode_minus'] = False

BASE_DIR = os.path.dirname(os.path.abspath(__file__))
FIG_DIR = os.path.join(BASE_DIR, "figures")
os.makedirs(FIG_DIR, exist_ok=True)

C_BG      = '#F8FAFC'
C_BLUE    = '#2563EB'; C_BLUE_L   = '#DBEAFE'
C_GREEN   = '#059669'; C_GREEN_L  = '#D1FAE5'
C_ORANGE  = '#D97706'; C_ORANGE_L = '#FEF3C7'
C_RED     = '#DC2626'; C_RED_L    = '#FEE2E2'
C_PURPLE  = '#7C3AED'; C_PURPLE_L = '#EDE9FE'
C_GRAY    = '#64748B'; C_GRAY_L   = '#F1F5F9'
C_WHITE   = '#FFFFFF'; C_DARK     = '#1E293B'
DPI = 200

def rbox(ax, x, y, w, h, text, fc=C_BLUE_L, ec=C_BLUE, fs=9,
         tc=C_DARK, lw=1.2, r=0.03, bold=False):
    box = FancyBboxPatch((x-w/2, y-h/2), w, h,
                         boxstyle=f"round,pad=0,rounding_size={r}",
                         facecolor=fc, edgecolor=ec, linewidth=lw, zorder=2)
    ax.add_patch(box)
    ax.text(x, y, text, ha='center', va='center', fontsize=fs,
            color=tc, fontweight='bold' if bold else 'normal', zorder=3, linespacing=1.4)

def arr(ax, x1, y1, x2, y2, color=C_GRAY, lw=1.3, label='', lpos='mid'):
    ax.annotate('', xy=(x2, y2), xytext=(x1, y1),
                arrowprops=dict(arrowstyle='->', color=color, lw=lw), zorder=1)
    if label:
        mx = (x1+x2)/2 + (0.12 if lpos=='right' else 0)
        my = (y1+y2)/2 + (0.08 if lpos=='top' else 0)
        ax.text(mx, my, label, fontsize=7.5, color=color, fontweight='bold',
                bbox=dict(boxstyle='round,pad=0.1', fc=C_WHITE, ec='none'))

def diamond(ax, x, y, w, h, text, fc=C_ORANGE_L, ec=C_ORANGE, fs=8):
    pts = np.array([[x, y+h/2],[x+w/2, y],[x, y-h/2],[x-w/2, y],[x, y+h/2]])
    ax.fill(pts[:,0], pts[:,1], fc=fc, ec=ec, lw=1.3, zorder=2)
    ax.text(x, y, text, ha='center', va='center', fontsize=fs,
            color=C_DARK, zorder=3, linespacing=1.3)
