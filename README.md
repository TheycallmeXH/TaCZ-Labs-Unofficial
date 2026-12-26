# TaCZ: Labs (Unofficial Enhanced Fork)

[![Minecraft](https://img.shields.io/badge/Minecraft-1.20.1%20Forge-brightgreen.svg)](https://files.minecraftforge.net/)
[![TaCZ](https://img.shields.io/badge/TaCZ-1.1.4%2B%20%2F%201.2.0-orange.svg)](https://www.curseforge.com/minecraft/mc-mods/timeless-and-classics-zero)
[![License](https://img.shields.io/badge/License-GPL--3.0-blue.svg)](LICENSE)

> **版权与原作者声明 / Original Author & Credits**
>
> 本项目是开源模组 **[Txt-Text/TaCZ-Labs](https://github.com/Txt-Text/TaCZ-Labs)**（原作者：**Txt_Text**）的非官方增强改版（Unofficial Fork）。
>
> - 原项目仓库：<https://github.com/Txt-Text/TaCZ-Labs>
> - 原作者：`Txt_Text`
> - 开源协议：遵循原项目 **[GNU General Public License v3.0 (GPL-3.0)](LICENSE)** 协议开源。
> - 本改版保持 `mod_id = taczlabs`，为纯客户端模组，可直接作为原版 `TaCZ: Labs` 的无缝替代版本使用（保留旧配置键名兼容）。

---

## 核心特性（中文说明）

### 1. 与 `CrosshairBobbingMod` (`xbob`) 深度兼容与联动
- **修复上游矩阵忽略问题**：将全部准星与指示器重构为单次 DrawCall 的 `Matrix4f` 批处理渲染器（`CrosshairBatch`），完整响应 `GuiGraphics.pose()` 变换，彻底解决上游版本准星不随视角晃动移动的问题。
- **三种视角晃动跟随模式**（可配置跟随强度 `0.0 ~ 2.0`）：
  - **仅位移跟随（默认推荐）**：通过矩阵分解精准提取屏幕中心的视角/镜头晃动位移，自动过滤 `CrosshairBobbingMod` 潜行时的 `-70°` 歪斜旋转与攻击缩放变形，保持战术准星水平锐利；
  - **完整矩阵跟随**：完整继承位移、旋转与缩放；
  - **不跟随**：锁定屏幕中心。
- **换弹/动画隐藏兼容**：针对 `CrosshairBobbingMod` 绕过 TaCZ 换弹隐藏准星的问题，提供 `隐藏`（默认）/ `淡化 (25%)` / `保持显示` 三种策略。

### 2. 《彩虹六号：围攻》风格击杀指示 & 优化击中指示（严格受 `TaCZ Tweaks` 支配）
- **《彩虹六号：围攻》风格击杀红叉**：
  - **由外向内迅速辐合**（默认，还原彩六原汁原味的向内收拢锁死动画），并可在配置中自由切换 **由内向外扩散**、调整 **辐合动画耗时 (ms)** 与 **起始距离 (px)**；
  - **四角锐尖菱形刀翼 + GPU 边缘羽化柔化**：四个外角收尖并包裹 GPU 线性渐变柔化边缘（可调柔化宽度），在任意高分辨率与 GUI 缩放下都清晰柔和无锯齿；
  - **三种风格预设**：
    - `R6S 经典 + 爆头炽核强化`（默认）：统一干净的四翼红叉轮廓，爆头击杀时叠加炽亮核心高光脊线与绯红柔光；
    - `R6S 纯经典统一红叉`：普通与爆头击杀完全统一；
    - `极简战术红叉`：更紧凑小巧，减少视野遮挡。
- **优化击中指示**：
  - 亚像素矢量渲染，腰射时内径可动态贴合当前准星散布，开镜（ADS）自动收紧；
  - 区分普通命中（白色）与爆头未致死（琥珀金色），连射命中具备节奏感回弹；
  - 同发致死射击时击杀红叉自动压制底层白叉（击杀后立刻转火命中新目标仍正常反馈）。
- **开镜（ADS）真实准星中心实时追踪**：
  - 在第一人称枪械渲染管线中直接投影当前激活瞄具（红点/全息/多倍率瞄具/侧瞄/机瞄）的 3D 光轴至屏幕空间，开镜时击中与击杀指示精准跟随真实准星位置，而非固定在屏幕几何中心；
  - 自动兼容 **TaCZ 原版后坐力**、**[TaCZ Additions](https://www.curseforge.com/minecraft/mc-mods/tacz-additions)**（自由瞄准 `FreeAim`、枪身惯性摆动、视觉后坐力踢动）、**FPS Recoil Curves** 等后坐力/瞄准改版模组。
- **严格受 `TaCZ Tweaks` 支配**：
  - 启用时完全替换 TaCZ 原版 `renderHitMarker`；
  - 通过 Mixin 优先级（`priority = 1100`）与软反射双保险，同时兼容 **`TaCZ Tweaks 2.x`** 与 **`TaCZ Tweaks 3.x`**，当客户端或服务端同步开启「隐藏命中标记 (`hideHitMarkers`)」时自动隐藏。

### 3. 与 `gd656killicon` 及其他 UI 模组的兼容联动
- **独立私有 `BufferBuilder` + 严格 GL 状态复位**：完全隔离 Minecraft 全局 `Tesselator`，杜绝与 `EnhancedVisuals`、`Oculus`、`Embeddium`、`AcceleratedRendering`、`gd656killicon` 等模组的渲染缓冲或着色器颜色冲突。
- **界面自动避让**：打开任意 GUI（如 `gd656killicon` 实时配置预览界面、`TaCZ: Z-Tweaks` 改装界面、Cloth Config）时自动隐藏准星与指示器。
- **原版连杀计数防重叠**：检测到 **[gd656killicon](https://github.com/MinecraftGD656/gd656killicon)** 加载时默认自动隐藏 TaCZ 热键栏上方 `x1/x2` 原版连杀计数（可配置）。
- **可选跨事件击杀联动**（零硬依赖，运行时条件加载 `IMixinConfigPlugin` + `require = 0`）：支持在收到 `gd656killicon` 的非枪械击杀确认（爆炸、手雷、近战、摧毁载具等）时联动触发 R6S 击杀红叉，内置 150ms 同实体去重，不会与 TaCZ 枪械击杀重复双闪。

### 4. 其他优化与上游 Bug 修复
- 新增 **「仅击中击杀指示（隐藏所有准星）」** 选项：同时隐藏 TaCZ 原版与本模组准星，适合硬核无准星、镭射红点或搭配其他准星模组使用。
- 新增 **开镜平滑淡出** 与可用的 **单枪自定义准星名单**（`namespace:gun_id=CROSSHAIR_TYPE`）。
- 修复上游 `RenderCrosshairEventMixin` 遗漏 `return;` 导致的空指针与开镜仍显示准星问题。
- 修复上游 `CrosshairType.POINT` 点状准星失效与每帧重复 `new` 对象问题。
- 修复上游 `REAL` 散布模式重复叠加开火后坐力惩罚、以及高/低帧率下插值速度不一致问题。
- 为可选依赖 `Cloth Config` 增加运行时加载检查，未安装 Cloth Config 时不会崩溃。

---

## 联动与兼容一览 / Mod Compatibility

| 模组 / Mod | 依赖类型 | 联动 / 兼容说明 |
| :--- | :--- | :--- |
| **TaCZ (Timeless and Classics Zero)** | 必需 (`1.1.4+` / `1.2.0`) | 核心依赖 |
| **[CrosshairBobbingMod](https://github.com/Krash220/CrosshairBobbingMod)** | 可选软联动 | 矩阵位移分解（默认过滤潜行 `-70°` 旋转）、可调强度与换弹准星策略 |
| **[TaCZ Tweaks](https://github.com/MUKSC/TaCZTweaks)** (`2.x` & `3.x`) | 可选软联动 | 严格服从客户端及服务端同步的 `hideHitMarkers` 规则 |
| **[gd656killicon](https://github.com/MinecraftGD656/gd656killicon)** | 可选软联动 | 自动隐藏 TaCZ 原版底部连杀计数、预览界面避让、可选非枪械击杀联动（150ms 去重） |
| **TaCZ Additions / FPS Recoil Curves** | 自动兼容 | 开镜 3D 光轴投影自动同步 `FreeAim`、枪身摆动与各类自定义后坐力 |
| **Cloth Config** | 可选软依赖 | 提供 3 页签图形化配置界面（准星 HUD / 击中与击杀指示 / 模组兼容与联动） |
| **Embeddium / Oculus / EnhancedVisuals** | 自动兼容 | 独立私有 `BufferBuilder` + 完整 GL 状态隔离，无 `Already building!` 冲突 |

---

## Overview (English)

An unofficial enhanced client-side fork of **[Txt-Text/TaCZ-Labs](https://github.com/Txt-Text/TaCZ-Labs)** (original author: **Txt_Text**, licensed under **GPL-3.0**) for **Minecraft 1.20.1 (Forge)** and **TaCZ 1.1.4+ / 1.2.0**.

### Highlights
- **CrosshairBobbingMod (`xbob`) Matrix Sync**: Single-draw-call `Matrix4f`-aware `CrosshairBatch` with configurable **Translate Only** (default — smooth view/camera bobbing without crouch `-70°` tilt), **Full Matrix**, or **None**, plus reload crosshair visibility control (`HIDE` / `DIM` / `SHOW`).
- **Rainbow Six Siege Style Kill X & Enhanced Hitmarker**:
  - Configurable **Converge Inward** (R6S default) or **Expand Outward** animation with adjustable convergence duration (`ms`), start distance (`px`), razor-sharp outer tips, and GPU-feathered soft edges.
  - Sleek unified **Headshot Hot-Core** emphasis (or authentic **R6S Classic Unified** / **Minimal Tactical** styles).
  - **Live 3D ADS True Sight Center Tracking**: Projects the active 3D optic / iron-sight axis onto screen space inside TaCZ's first-person gun render pipeline, keeping hit & kill indicators aligned with the true sight reticle even under `TaCZ Additions` FreeAim/sway/visual recoil and `FPS Recoil Curves`.
  - **Strictly Governed by `TaCZ Tweaks` (2.x & 3.x)**: Replaces TaCZ's vanilla `renderHitMarker` while obeying both client and server-synced `hideHitMarkers`.
- **`gd656killicon` & UI Mod Synergy**: Isolated private `BufferBuilder` & strict GL state cleanup, GUI screen auto-hide, automatic hiding of TaCZ's redundant `KillAmountOverlay`, and optional zero-hard-dependency cross-event kill indicator linkage with 150ms deduplication.
- **Indicator-Only Mode & Upstream Fixes**: Option to hide all crosshairs (vanilla TaCZ + TaCZ:Labs) while keeping hit/kill indicators only; fixes upstream NPEs, broken `POINT` crosshair, per-frame allocations, double-counted shooting recoil spread, FPS-dependent smoothing, and implements per-gun `customCrosshairs` overrides.

---

## 构建说明 / Building from Source

需要 **JDK 17**（Minecraft 1.20.1 Forge）。

```bash
# 可选：将本地 TaCZ 1.20.1 jar 放入 libs/tacz-1.20.1-1.2.0-hotfix.jar（若未放置将自动从 CurseMaven 拉取）
./gradlew test build
```

编译产物位于 `build/libs/taczlabs-1.20.1-<version>.jar`。

## 开源协议 / License

本项目沿用上游仓库 **[Txt-Text/TaCZ-Labs](https://github.com/Txt-Text/TaCZ-Labs)** 的 **[GNU General Public License v3.0](LICENSE)**。感谢原作者 **Txt_Text** 的优秀开源工作！
