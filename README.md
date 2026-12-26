# TooltipFix

[![Build](https://github.com/TiecodeUser/TooltipFix/actions/workflows/build.yml/badge.svg)](https://github.com/TiecodeUser/TooltipFix/actions/workflows/build.yml)
[![License](https://img.shields.io/badge/license-MIT-green)](LICENSE)

面向 Minecraft Java Edition 1.21.1 的 **Fabric 纯客户端模组**。

它主要解决两件事：

- 修复超长物品提示（Tooltip）显示不全、重建卡顿的问题；
- 将原版红心血量显示替换为红面黑边的横向进度条，并在右侧显示血量数值。

> 本模组只在客户端运行，不添加方块、物品或网络协议内容。

## 功能特性

### 物品 Tooltip 增强

- **自动换行**：按像素宽度自动折行，保留原有颜色与格式。
- **折叠与滚动**：Tooltip 超过设定行数时折叠为滚动窗口，使用鼠标滚轮查看其余内容，`Shift + 滚轮` 快速翻页。
- **构建缓存**：按物品、组件数据、高级提示开关和玩家状态缓存 Tooltip 文本行，减少每帧重建造成的卡顿。
- **安全上限**：TTL、缓存条目数和最大行数均可配置，避免缓存无限增长或极端 Tooltip 卡死。
- **配置界面**：基于 Cloth Config，游戏内即可修改；安装 ModMenu 后会显示配置按钮。

### 血量进度条

- 原版红心改为横向血量条：**红色填充、2px 黑色边框**，从左向右增长。
- 进度条宽度按 `当前血量 / 最大血量` 计算。
- 右侧显示整数血量数值，**100 及以上显示为 `99+`**。
- 伤害吸收（金心）会以黄色进度条显示在血量条上方。
- 可在配置中关闭血量条，恢复原版红心显示。

## 环境要求

| 项目 | 要求 |
| --- | --- |
| Minecraft | 1.21.1 |
| 加载器 | Fabric Loader `>= 0.16.0` |
| Java | 21 |
| 必需依赖 | Fabric API、Cloth Config |
| 可选依赖 | ModMenu（提供配置入口） |

当前构建使用的依赖版本：

- Fabric API `0.116.19+1.21.1`
- Cloth Config `15.0.140`
- ModMenu `11.0.3`（可选）

`fabric.mod.json` 中声明的最低要求为：Fabric Loader `>= 0.16.0`、Minecraft `~1.21.1`、Java `>= 21`、Cloth Config `>= 15.0.140`，Fabric API 为必需依赖。

## 安装

1. 安装适用于 Minecraft 1.21.1 的 Fabric Loader 与 Java 21。
2. 将 Fabric API、Cloth Config 放入游戏的 `mods` 文件夹。
3. 将本模组的 `tooltipfix-<版本>.jar` 放入 `mods` 文件夹。
4. 如需在游戏内通过 ModMenu 打开配置，再安装 ModMenu。

下载方式：

- 在 GitHub Actions 最近一次成功构建的 Artifact 中下载编译好的 jar；
- 或按照下方「从源码构建」自行构建。

## 使用与配置

### 打开配置

- 安装 ModMenu 后：`Mods` → `Tooltip Fix` → 配置按钮；
- 或进入 `设置 → 控制 → 按键绑定`，为「打开 Tooltip 配置」绑定一个按键（默认未绑定）。

配置文件位于 `.minecraft/config/tooltipfix.json`，保存后立即生效。

### 配置项

| 配置项 | 默认值 | 说明 |
| --- | --- | --- |
| `enabled` | `true` | 模组总开关 |
| `healthBarEnabled` | `true` | 是否用血量进度条替换原版红心 |
| `maxVisibleLines` | `20` | Tooltip 折叠前最多显示的行数（4–60） |
| `wrapEnabled` | `true` | 是否自动换行 |
| `maxLineWidth` | `260` | 自动换行的最大像素宽度（80–600） |
| `cacheEnabled` | `true` | 是否缓存 Tooltip 文本行 |
| `cacheTtlMillis` | `1000` | 缓存有效期（毫秒），`0` 表示永不过期 |
| `cacheMaxEntries` | `256` | 缓存条目上限（16–1024） |
| `hardLineCap` | `4096` | Tooltip 硬性行数上限（100–16384） |

## 从源码构建

需要 JDK 21 和 Gradle 8.10.2（仓库暂未包含 Gradle Wrapper）。

```bash
git clone git@github.com:TiecodeUser/TooltipFix.git
cd TooltipFix
gradle build
```

构建产物位于 `build/libs/`。首次构建需要联网下载 Minecraft、Fabric Loom 与依赖。

## 持续集成

仓库已配置 GitHub Actions 工作流 [`.github/workflows/build.yml`](.github/workflows/build.yml)：

- 每次 push、Pull Request 以及手动触发时自动构建；
- 使用 JDK 21、Gradle 8.10.2；
- 构建成功后上传 `build/libs/*.jar` 作为 Artifact，保留 30 天。

## 项目结构

```text
src/main/java/com/qwen/tooltipfix/
├── TooltipFix.java              # 客户端入口与快捷键注册
├── TooltipFixConfig.java        # Cloth Config 配置定义
├── HealthBarRenderer.java       # 血量进度条绘制
├── TextWrap.java                # Tooltip 自动换行
├── TooltipCache.java            # Tooltip 缓存
├── TooltipScrollState.java      # Tooltip 滚动状态
├── TooltipFixModMenu.java       # ModMenu 软依赖入口
└── mixin/
    ├── DrawContextMixin.java    # Tooltip 折叠/滚动注入
    ├── InGameHudMixin.java      # 血量条 HUD 注入
    ├── MouseMixin.java          # 滚轮事件注入
    └── ScreenMixin.java         # Tooltip 文本构建注入
```

## 许可证

本项目使用 [MIT License](LICENSE) 开源。
