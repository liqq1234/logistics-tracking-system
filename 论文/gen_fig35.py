# -*- coding: utf-8 -*-
"""图3-5 订单状态机流转图"""
import os, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from fig_common import *

fig, ax = plt.subplots(figsize=(13, 4.5))
ax.set_xlim(0, 13); ax.set_ylim(0, 4.5); ax.axis('off')
fig.patch.set_facecolor(C_BG)

states = [
    (1.3,  2.2, '待发货\nstatus=0', C_GRAY_L,   C_GRAY),
    (3.9,  2.2, '已揽收\nstatus=1', C_BLUE_L,   C_BLUE),
    (6.5,  2.2, '运输中\nstatus=2', C_GREEN_L,  C_GREEN),
    (9.1,  2.2, '正在派送\nstatus=3', C_ORANGE_L, C_ORANGE),
    (11.7, 2.2, '已签收\nstatus=4', C_RED_L,    C_RED),
]

for x, y, label, fc, ec in states:
    rbox(ax, x, y, 1.9, 0.85, label, fc=fc, ec=ec, fs=9, bold=True, r=0.05)

transitions = [
    (1.3, 3.9, '揽收 / 入库',     C_BLUE),
    (3.9, 6.5, '运输 / 发往',     C_GREEN),
    (6.5, 9.1, '派送中',         C_ORANGE),
    (9.1, 11.7,'签收',           C_RED),
]
for x1, x2, trigger, ec in transitions:
    ax.annotate('', xy=(x2-0.95, 2.2), xytext=(x1+0.95, 2.2),
                arrowprops=dict(arrowstyle='->', color=ec, lw=2.2))
    ax.text((x1+x2)/2, 2.9, trigger, fontsize=8.5, ha='center', color=ec,
            fontweight='bold',
            bbox=dict(boxstyle='round,pad=0.18', fc=C_WHITE, ec=ec, lw=0.9))

# 底部说明
ax.text(6.5, 0.5,
        '物流轨迹录入动作 → 自动触发订单状态推进（@Transactional 事务保护，轨迹写入与状态更新原子执行）',
        fontsize=9, ha='center', color=C_GRAY, style='italic')

# 顶部说明
ax.text(6.5, 3.8, '状态流转路径（单向推进，不可逆）', fontsize=9, ha='center',
        color=C_DARK, fontweight='bold')

ax.set_title('图3-5  订单状态机流转图', fontsize=13, fontweight='bold', color=C_DARK, pad=14)
fig.tight_layout()
fig.savefig(os.path.join(FIG_DIR, '图3-5_订单状态机流转图.png'), dpi=DPI, bbox_inches='tight', facecolor=C_BG)
plt.close(fig)
print("✓ 已生成 图3-5_订单状态机流转图.png")
