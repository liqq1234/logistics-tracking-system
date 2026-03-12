# -*- coding: utf-8 -*-
"""图3-2 系统功能模块图"""
import os, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from fig_common import *

fig, ax = plt.subplots(figsize=(16, 9))
ax.set_xlim(0, 16); ax.set_ylim(0, 9); ax.axis('off')
fig.patch.set_facecolor(C_BG)

# 根节点
rbox(ax, 8.0, 8.2, 4.2, 0.56, '电商订单物流跟踪系统',
     fc=C_BLUE, ec=C_BLUE, fs=12, tc=C_WHITE, bold=True, r=0.05)

# 4个子系统
SUB_Y = 6.4
subs = [
    (1.6,  SUB_Y, '公共服务模块',   C_GREEN_L,  C_GREEN),
    (5.8,  SUB_Y, '消费者子系统',   C_BLUE_L,   C_BLUE),
    (10.0, SUB_Y, '快递员子系统',   C_ORANGE_L, C_ORANGE),
    (14.2, SUB_Y, '管理员子系统',   C_PURPLE_L, C_PURPLE),
]
for x, y, name, fc, ec in subs:
    rbox(ax, x, y, 2.7, 0.52, name, fc=fc, ec=ec, fs=9, bold=True)
    arr(ax, 8.0, 7.92, x, y + 0.26, color=ec, lw=1.3)

# 各子系统功能项（从子系统框底部往下排列）
mod_data = [
    (1.6,  ['统一登录认证', '退出登录', '运单号公开查询'],
     C_GREEN_L,  C_GREEN),
    (5.8,  ['订单列表/状态筛选', '物流轨迹时间轴', '地图轨迹可视化', '签收确认', '服务评价'],
     C_BLUE_L,   C_BLUE),
    (10.0, ['任务列表(揽件/派件)', '轨迹节点录入', '异常上报'],
     C_ORANGE_L, C_ORANGE),
    (14.2, ['全局订单搜索', '异常处理', '用户管理', '快递员管理', '网点管理', '数据统计看板'],
     C_PURPLE_L, C_PURPLE),
]

BOX_H   = 0.44   # 每个模块框高度
GAP_TOP = 0.28   # 子系统框底部到第一个模块框顶部的间距
SPACING = 0.16   # 模块框之间的间距
SUB_BOTTOM = SUB_Y - 0.26  # 子系统框底部 y

for px, items, fc, ec in mod_data:
    for j, item in enumerate(items):
        # 第 j 个框的中心 y（从上往下）
        iy = SUB_BOTTOM - GAP_TOP - BOX_H / 2 - j * (BOX_H + SPACING)
        rbox(ax, px, iy, 2.4, BOX_H, item, fc=fc, ec=ec, fs=8, lw=1.0)
        # 箭头：从子系统框底部到模块框顶部
        ax.annotate('', xy=(px, iy + BOX_H / 2),
                    xytext=(px, SUB_BOTTOM),
                    arrowprops=dict(arrowstyle='->', color=ec, lw=1.0), zorder=1)

ax.set_title('图3-2  系统功能模块图', fontsize=13, fontweight='bold', color=C_DARK, pad=12)
fig.tight_layout()
fig.savefig(os.path.join(FIG_DIR, '图3-2_系统功能模块图.png'),
            dpi=DPI, bbox_inches='tight', facecolor=C_BG)
plt.close(fig)
print("✓ 已生成 图3-2_系统功能模块图.png")
