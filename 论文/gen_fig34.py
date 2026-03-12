# -*- coding: utf-8 -*-
"""图3-4 物流轨迹追踪模块流程图"""
import os, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from fig_common import *

fig, ax = plt.subplots(figsize=(7, 11))
ax.set_xlim(0, 7); ax.set_ylim(0, 11); ax.axis('off')
fig.patch.set_facecolor(C_BG)

cx = 3.5

def step(y, text, fc, ec, w=4.0, h=0.48):
    rbox(ax, cx, y, w, h, text, fc=fc, ec=ec, fs=9)

def down(y1, y2):
    arr(ax, cx, y1, cx, y2, color=C_GRAY, lw=1.4)

# 开始
rbox(ax, cx, 10.4, 2.2, 0.48, '开 始', fc=C_BLUE, ec=C_BLUE, fs=11, tc=C_WHITE, bold=True)

down(10.16, 9.7)
step(9.46, 'GET /trace/query/{orderNo}  请求到达 TraceController', C_BLUE_L, C_BLUE)

down(9.22, 8.76)
step(8.52, '调用 OrderService.getByOrderNo() 查询订单', C_BLUE_L, C_BLUE)

down(8.28, 7.72)
diamond(ax, cx, 7.4, 3.0, 0.65, '订单是否存在？', fc=C_ORANGE_L, ec=C_ORANGE, fs=9)

# 否 → 右侧返回错误
arr(ax, cx+1.5, 7.4, 6.2, 7.4, color=C_RED, lw=1.4)
ax.text(cx+1.8, 7.55, '否', fontsize=8, color=C_RED, fontweight='bold')
rbox(ax, 6.2, 7.4, 1.2, 0.42, '返回\n错误提示', fc=C_RED_L, ec=C_RED, fs=7.5)

# 是 ↓
arr(ax, cx, 7.075, cx, 6.56, color=C_GRAY, lw=1.4)
ax.text(cx+0.18, 7.08, '是', fontsize=8, color=C_GREEN, fontweight='bold')
step(6.32, '查询全部轨迹记录（按 happenTime 降序）', C_GREEN_L, C_GREEN)

down(6.08, 5.56)
step(5.32, '过滤含经纬度记录，按时间正序排列 → mapPoints[]', C_GREEN_L, C_GREEN)

down(5.08, 4.56)
step(4.32, '收件人姓名脱敏处理（保留首字，其余替换为 *）', C_ORANGE_L, C_ORANGE)

down(4.08, 3.56)
step(3.32, '封装 OrderDetailVO（订单信息 + 轨迹列表 + mapPoints）', C_PURPLE_L, C_PURPLE)

down(3.08, 2.56)
step(2.32, '返回 CommonResult.success(vo)', C_PURPLE_L, C_PURPLE)

down(2.08, 1.56)
rbox(ax, cx, 1.32, 2.2, 0.48, '结 束', fc=C_BLUE, ec=C_BLUE, fs=11, tc=C_WHITE, bold=True)

ax.set_title('图3-4  物流轨迹追踪模块流程图', fontsize=13, fontweight='bold', color=C_DARK, pad=14)
fig.tight_layout()
fig.savefig(os.path.join(FIG_DIR, '图3-4_物流轨迹追踪流程图.png'), dpi=DPI, bbox_inches='tight', facecolor=C_BG)
plt.close(fig)
print("✓ 已生成 图3-4_物流轨迹追踪流程图.png")
