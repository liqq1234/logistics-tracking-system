# -*- coding: utf-8 -*-
"""图3-3 系统E-R图"""
import os, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from fig_common import *

fig, ax = plt.subplots(figsize=(13, 8))
ax.set_xlim(0, 13); ax.set_ylim(0, 8); ax.axis('off')
fig.patch.set_facecolor(C_BG)

# 实体位置
ents = {
    '消费者\n(User)':              (2.2,  6.8, C_BLUE_L,   C_BLUE),
    '物流订单\n(LogisticsOrder)':  (6.5,  6.8, C_GREEN_L,  C_GREEN),
    '物流轨迹\n(LogisticsTrace)':  (11.0, 6.8, C_ORANGE_L, C_ORANGE),
    '快递员\n(Courier)':           (2.2,  3.5, C_PURPLE_L, C_PURPLE),
    '物流网点\n(Station)':         (2.2,  1.0, C_RED_L,    C_RED),
    '管理员\n(Admin)':             (6.5,  1.0, C_GRAY_L,   C_GRAY),
    '异常记录\n(Exception)':       (11.0, 3.5, C_ORANGE_L, C_ORANGE),
}
attrs = {
    '消费者\n(User)':             'ID · 账号 · 密码\n昵称 · 手机 · 邮箱',
    '物流订单\n(LogisticsOrder)': '运单号 · 用户ID\n发/收件人 · 状态',
    '物流轨迹\n(LogisticsTrace)': '运单号 · 动作类型\n描述 · 经纬度 · 时间',
    '快递员\n(Courier)':          'ID · 工号 · 姓名\n电话 · 网点ID',
    '物流网点\n(Station)':        'ID · 名称 · 地址\n经纬度 · 联系人',
    '管理员\n(Admin)':            'ID · 账号 · 密码\n角色 · 创建时间',
    '异常记录\n(Exception)':      '运单号 · 类别\n描述 · 处理状态',
}

for name, (x, y, fc, ec) in ents.items():
    rbox(ax, x, y, 2.2, 0.72, name, fc=fc, ec=ec, fs=9, bold=True, r=0.05)
    ax.text(x, y - 0.72, attrs[name], fontsize=6.8, ha='center', va='top',
            color=C_DARK, linespacing=1.5,
            bbox=dict(boxstyle='round,pad=0.2', fc=C_WHITE, ec=ec, lw=0.7))

def rel(ax, n1, n2, label, cx=None, cy=None):
    x1, y1 = ents[n1][0], ents[n1][1]
    x2, y2 = ents[n2][0], ents[n2][1]
    # midpoint for label
    mx = (x1 + x2) / 2 if cx is None else cx
    my = (y1 + y2) / 2 if cy is None else cy
    ax.annotate('', xy=(x2, y2), xytext=(x1, y1),
                arrowprops=dict(arrowstyle='->', color=C_GRAY, lw=1.6,
                               connectionstyle='arc3,rad=0.0'))
    ax.text(mx, my + 0.18, label, fontsize=8.5, ha='center', color=C_GRAY,
            fontweight='bold',
            bbox=dict(boxstyle='round,pad=0.15', fc=C_WHITE, ec=C_GRAY, lw=0.6))

# 关系线
# 消费者 → 订单
ax.annotate('', xy=(6.5-1.1, 6.8), xytext=(2.2+1.1, 6.8),
            arrowprops=dict(arrowstyle='->', color=C_BLUE, lw=1.8))
ax.text(4.35, 7.05, '1 : N  拥有', fontsize=8.5, ha='center', color=C_BLUE,
        fontweight='bold', bbox=dict(boxstyle='round,pad=0.15', fc=C_WHITE, ec=C_BLUE, lw=0.6))

# 订单 → 轨迹
ax.annotate('', xy=(11.0-1.1, 6.8), xytext=(6.5+1.1, 6.8),
            arrowprops=dict(arrowstyle='->', color=C_GREEN, lw=1.8))
ax.text(8.75, 7.05, '1 : N  包含', fontsize=8.5, ha='center', color=C_GREEN,
        fontweight='bold', bbox=dict(boxstyle='round,pad=0.15', fc=C_WHITE, ec=C_GREEN, lw=0.6))

# 订单 → 异常
ax.annotate('', xy=(11.0, 3.5+0.36), xytext=(6.5+0.8, 6.8-0.36),
            arrowprops=dict(arrowstyle='->', color=C_ORANGE, lw=1.8,
                           connectionstyle='arc3,rad=-0.18'))
ax.text(9.5, 5.1, '1 : N  关联', fontsize=8.5, ha='center', color=C_ORANGE,
        fontweight='bold', bbox=dict(boxstyle='round,pad=0.15', fc=C_WHITE, ec=C_ORANGE, lw=0.6))

# 快递员 → 网点
ax.annotate('', xy=(2.2, 1.0+0.36), xytext=(2.2, 3.5-0.36),
            arrowprops=dict(arrowstyle='->', color=C_PURPLE, lw=1.8))
ax.text(2.75, 2.25, 'N : 1  属于', fontsize=8.5, ha='center', color=C_PURPLE,
        fontweight='bold', bbox=dict(boxstyle='round,pad=0.15', fc=C_WHITE, ec=C_PURPLE, lw=0.6))

# 快递员 → 异常
ax.annotate('', xy=(11.0-1.1, 3.5), xytext=(2.2+1.1, 3.5),
            arrowprops=dict(arrowstyle='->', color=C_RED, lw=1.8))
ax.text(6.6, 3.72, '上  报', fontsize=8.5, ha='center', color=C_RED,
        fontweight='bold', bbox=dict(boxstyle='round,pad=0.15', fc=C_WHITE, ec=C_RED, lw=0.6))

# 管理员 → 异常
ax.annotate('', xy=(11.0-0.8, 3.5-0.2), xytext=(6.5+0.5, 1.0+0.36),
            arrowprops=dict(arrowstyle='->', color=C_GRAY, lw=1.8,
                           connectionstyle='arc3,rad=0.2'))
ax.text(9.5, 2.3, '处理', fontsize=8.5, ha='center', color=C_GRAY,
        fontweight='bold', bbox=dict(boxstyle='round,pad=0.15', fc=C_WHITE, ec=C_GRAY, lw=0.6))

ax.set_title('图3-3  系统E-R图', fontsize=13, fontweight='bold', color=C_DARK, pad=14)
fig.tight_layout()
fig.savefig(os.path.join(FIG_DIR, '图3-3_系统ER图.png'), dpi=DPI, bbox_inches='tight', facecolor=C_BG)
plt.close(fig)
print("✓ 已生成 图3-3_系统ER图.png")
