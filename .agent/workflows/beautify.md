---
description: 自动检测 UI-UX Pro Max 技能并深度美化前端页面
---

# 🎨 UI-UX Pro Max 智能美化工作流 (Beautify Workflow)

此工作流用于随时对前端项目/页面进行“史诗级”视觉升级。无论您当前的项目是否安装了美化技能，只要输入 `/beautify [页面名称/要求]`，助理将执行以下标准流程：

### 1. 技能状态巡检 (Skill Check)
- **环境探测**: 检查当前项目根目录下的 `.agent/skills/ui-ux-pro-max` 文件夹是否存在。
- **自动补齐 (// turbo-all)**: 
  - 如果不存在，自动在前端目录下执行局部安装以注入 AI 审美大脑：
    1. `npm install uipro-cli --no-save`
    2. `npx uipro init --ai antigravity`
    3. 校验 Python 3 环境是否就绪 (`python --version`)。

### 2. 审美意图提取 (Intent Resolution)
- **读取需求**: 提取用户输入在 `/beautify` 后的页面名称或具体风格（如“极简风格的登录页”、“SaaS 数据大屏”）。
- **生成设计系统 (// turbo-all)**: 
  - 自动调用底层推理引擎：
    `python .agent/skills/ui-ux-pro-max/scripts/search.py "[页面关键词/行业]" --design-system -p "MyProject" -f markdown`
  - 提取色彩 (HSL)、光影 (Shadows)、抗锯齿抗反模式 (Anti-patterns) 规范。

### 3. 页面重构与装配 (Component Rewrite)
- **CSS 核心层**: 若尚未升级，先重写全局 `index.css` 或 `style.css`，注入玻璃拟态与流体渐变基础变量。
- **页面视图层**: 读取并分析目标页面（如 `UserManage.vue` 或 `OrderList.vue`）。
- **结构升级**: 用现代 Bento Grid、卡片悬浮、平滑动效替换原生 Element Plus/原生 HTML 的死板结构。

### 4. 交付验证 (Pre-Delivery Check)
- 对照设计系统返回的 `Pre-Delivery Checklist` 检查代码：
  - [x] 是否包含 smooth transitions (150-300ms)
  - [x] 交互组件是否添加了 cursor-pointer
  - [x] 颜色使用是否高级和谐（剔除高饱和辣眼色）
