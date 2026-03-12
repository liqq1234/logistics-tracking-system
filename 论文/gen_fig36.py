# -*- coding: utf-8 -*-
"""图3-6 多角色统一认证流程图"""
import os, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from fig_common import *

fig, ax = plt.subplots(figsize=(8, 11))
ax.set_xlim(0, 8); ax.set_ylim(0, 11); ax.axis('off')
fig.patch.set_facecolor(C_BG)

cx = 4.0

def down(y1, y2):
    arr(ax, cx, y1, cx, y2, color=C_GRAY, lw=1.4)

# 开始
rbox(ax, cx, 10.4, 2.2, 0.48, '开 始', fc=C_BLUE, ec=C_BLUE, fs=11, tc=C_WHITE, bold=True)

down(10.16, 9.64)
rbox(ax, cx, 9.40, 4.8, 0.48,
     '前端提交  { username, password, roleType }', fc=C_BLUE_L, ec=C_BLUE, fs=9)

down(9.16, 8.56)
diamond(ax, cx, 8.24, 3.2, 0.65, 'roleType 路由判断', fc=C_ORANGE_L, ec=C_ORANGE, fs=9)

# 三路分支
# roleType=1 → user表
arr(ax, cx-1.6, 8.24, 1.0, 8.24, color=C_BLUE, lw=1.3)
ax.text(1.55, 8.42, '1\n消费者', fontsize=7.5, ha='center', color=C_BLUE, fontweight='bold')
rbox(ax, 1.0, 7.48, 1.7, 0.44, '查询\nuser 表', fc=C_BLUE_L, ec=C_BLUE, fs=8)

# roleType=2 → courier表
down(7.91, 7.3)
ax.text(cx+0.18, 7.96, '2\n快递员', fontsize=7.5, ha='left', color=C_ORANGE, fontweight='bold')
rbox(ax, cx, 7.06, 1.7, 0.44, '查询\ncourier 表', fc=C_ORANGE_L, ec=C_ORANGE, fs=8)

# roleType=3 → admin表
arr(ax, cx+1.6, 8.24, 7.0, 8.24, color=C_PURPLE, lw=1.3)
ax.text(6.3, 8.42, '3\n管理员', fontsize=7.5, ha='center', color=C_PURPLE, fontweight='bold')
rbox(ax, 7.0, 7.48, 1.7, 0.44, '查询\nadmin 表', fc=C_PURPLE_L, ec=C_PURPLE, fs=8)

# 三路汇合 → 密码校验
arr(ax, 1.0, 7.26, cx, 6.2, color=C_GRAY, lw=1.2)
arr(ax, cx, 6.84, cx, 6.2, color=C_GRAY, lw=1.2)
arr(ax, 7.0, 7.26, cx, 6.2, color=C_GRAY, lw=1.2)

rbox(ax, cx, 5.95, 4.0, 0.48, '密码校验（Bcrypt 比对）',
     fc=C_GREEN_L, ec=C_GREEN, fs=9, bold=True)

down(5.71, 5.1)
diamond(ax, cx, 4.78, 2.8, 0.65, '校验是否通过？', fc=C_ORANGE_L, ec=C_ORANGE, fs=9)

# 否
arr(ax, cx+1.4, 4.78, 6.8, 4.78, color=C_RED, lw=1.4)
ax.text(cx+1.6, 4.96, '否', fontsize=8.5, color=C_RED, fontweight='bold')
rbox(ax, 6.8, 4.78, 1.6, 0.44, '返回\n401 错误', fc=C_RED_L, ec=C_RED, fs=8)

# 是
arr(ax, cx, 4.45, cx, 3.88, color=C_GRAY, lw=1.4)
ax.text(cx+0.18, 4.5, '是', fontsize=8.5, color=C_GREEN, fontweight='bold')
rbox(ax, cx, 3.64, 4.8, 0.48,
     '构建 Principal = "roleType:username"', fc=C_GREEN_L, ec=C_GREEN, fs=9)

down(3.40, 2.88)
rbox(ax, cx, 2.64, 4.8, 0.48,
     'Shiro UsernamePasswordToken 绑定会话', fc=C_PURPLE_L, ec=C_PURPLE, fs=9)

down(2.40, 1.88)
rbox(ax, cx, 1.64, 4.8, 0.48,
     '后续请求：FilterChain 验证角色权限（authc）', fc=C_BLUE_L, ec=C_BLUE, fs=9)

down(1.40, 0.88)
rbox(ax, cx, 0.64, 2.2, 0.48, '结 束', fc=C_BLUE, ec=C_BLUE, fs=11, tc=C_WHITE, bold=True)

ax.set_title('图3-6  多角色统一认证流程图', fontsize=13, fontweight='bold', color=C_DARK, pad=14)
fig.tight_layout()
fig.savefig(os.path.join(FIG_DIR, '图3-6_多角色统一认证流程图.png'), dpi=DPI, bbox_inches='tight', facecolor=C_BG)
plt.close(fig)
print("✓ 已生成 图3-6_多角色统一认证流程图.png")
