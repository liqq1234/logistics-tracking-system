# -*- coding: utf-8 -*-
"""图3-1 系统总体架构图"""
import os, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from fig_common import *

fig, ax = plt.subplots(figsize=(10, 7))
ax.set_xlim(0, 10); ax.set_ylim(0, 7); ax.axis('off')
fig.patch.set_facecolor(C_BG)

layers = [
    (6.1, '表  现  层', C_BLUE_L, C_BLUE,
     'Vue 3 + Vite  |  Element Plus  |  Pinia  |  Vue Router  |  ECharts  |  高德地图 API  |  Axios'),
    (4.9, '接  口  层 (Controller)', C_GREEN_L, C_GREEN,
     '@RestController  |  参数校验 @Validated  |  统一响应 CommonResult<T>'),
    (3.7, '业务逻辑层 (Service)', C_ORANGE_L, C_ORANGE,
     '订单管理  |  轨迹追踪  |  异常处理  |  统计分析  |  认证服务'),
    (2.5, '数据访问层 (Mapper)', C_PURPLE_L, C_PURPLE,
     'MyBatis-Plus BaseMapper  |  LambdaQueryWrapper  |  XML 映射'),
    (1.3, '数  据  存  储  层', C_RED_L, C_RED,
     'MySQL 8.0  (logistics_manage)'),
]

for cy, title, fc, ec, items in layers:
    from matplotlib.patches import FancyBboxPatch
    box = FancyBboxPatch((0.4, cy-0.44), 7.8, 0.88,
                         boxstyle="round,pad=0,rounding_size=0.07",
                         facecolor=fc, edgecolor=ec, linewidth=1.5, zorder=1, alpha=0.75)
    ax.add_patch(box)
    ax.text(0.75, cy, title, fontsize=10, fontweight='bold', color=ec, va='center', zorder=3)
    ax.text(4.8, cy, items, fontsize=7.8, color=C_DARK, va='center', ha='center', zorder=3)

# 层间箭头
for i in range(4):
    top_y = layers[i][0] - 0.44
    bot_y = layers[i+1][0] + 0.44
    ax.annotate('', xy=(4.3, bot_y), xytext=(4.3, top_y),
                arrowprops=dict(arrowstyle='<->', color=C_GRAY, lw=1.5), zorder=0)

# 右侧 Shiro 框
from matplotlib.patches import FancyBboxPatch
shiro = FancyBboxPatch((8.4, 2.2), 1.35, 4.1,
                       boxstyle="round,pad=0,rounding_size=0.08",
                       facecolor=C_ORANGE_L, edgecolor=C_ORANGE, linewidth=1.5, alpha=0.6)
ax.add_patch(shiro)
ax.text(9.07, 4.25, 'Apache\nShiro\n安全框架', fontsize=9, fontweight='bold',
        color=C_ORANGE, va='center', ha='center', linespacing=1.6)
ax.text(9.07, 3.1, '认证\n授权\n过滤链', fontsize=8, color=C_DARK,
        va='center', ha='center', linespacing=1.5)

ax.set_title('图3-1  系统总体架构图', fontsize=13, fontweight='bold', color=C_DARK, pad=14)
fig.tight_layout()
fig.savefig(os.path.join(FIG_DIR, '图3-1_系统总体架构图.png'), dpi=DPI, bbox_inches='tight', facecolor=C_BG)
plt.close(fig)
print("✓ 已生成 图3-1_系统总体架构图.png")
