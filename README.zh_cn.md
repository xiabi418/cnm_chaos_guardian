# CNM Chaos Guardian

**龙之研究（Draconic Evolution）** 的一个小附加模组，只做两件事，分两个独立版本发布：

| Minecraft | 加载器 | 文件 |
|---|---|---|
| 1.20.1 | Forge 47.x | `cnm_chaos_guardian-1.20.1-1.0.0.jar` |
| 1.21.1 | NeoForge 21.1.x | `cnm_chaos_guardian-1.21.1-1.0.0.jar` |

两个 jar 都在 [`release/`](release/) 目录下。

## 功能

### 一、把混沌守卫变成"傻子"

混沌守卫（`DraconicGuardianEntity`）不再移动、不再飞行、不再撞人、不再咬人、不再破坏方块，
也不会再释放任何技能 —— 没有火球、没有激光、没有冲击波、不会冲锋。它只会停在原地悬浮。

守卫的全部 AI 都在 `aiStep()` 里：它会 tick 当前阶段，然后朝 `phase.getTargetLocation()`
转向和移动。本模组没有直接取消 `aiStep()`（那样会把翅膀动画和你需要瞄准的判定箱一起冻结），
而是每 tick 把守卫锁定到 `PhaseType.HOVER` 阶段。`HoverPhase.serverTick()` 只会把目标位置
设为守卫自己的位置，所以移动计算的结果是零位移，雕像就停在原地。

翅膀撞击、头颈撕咬和地形破坏这三项不在阶段系统里，因此单独做了取消作为兜底。

`DYING`（死亡）阶段被刻意保留：水晶全部打掉后，守卫依然可以被击杀。

### 二、混沌水晶可被任何伤害破坏

黑曜石柱子上的混沌水晶（`GuardianCrystalEntity`）现在可以被**任何**伤害来源摧毁 ——
近战、弓箭、爆炸、魔法，甚至空手 —— 而不只是被"失稳"时才能打掉。

在原版龙之研究中，`hurt()` 只有在晶体失稳时才会真正掉血。护盾存在时，
`GuardianFightManager.getCrystalDamageModifier` 对普通攻击返回 `0`，`hurt()` 只会播放
护盾充能动画并返回 `false`，因此水晶对除了混沌伤害以外的一切攻击免疫。

本模组在原始 `hurt()` 执行之前，把水晶护盾归零并清除生成时的无敌状态。原版代码随后会自己
走"护盾已空"的分支：移除水晶、生成爆炸、并以 `destroyed = true` 通知战斗管理器。
龙之研究自带的死亡特效因此全部保留。

## 前置要求

必须安装对应版本的龙之研究及其两个硬依赖，否则模组会拒绝加载：

| | 1.20.1 | 1.21.1 |
|---|---|---|
| 龙之研究 Draconic Evolution | 3.1.2+ | 3.1.4+ |
| BrandonsCore | 3.2.1+ | 3.2.1+ |
| CodeChickenLib | 4.4.0 - 4.x | 4.6.1 - 4.x |

客户端和服务端都需要安装。装在专用服务器上时，会自动同步给客户端。

## 从源码构建

两个版本是互相独立的 Gradle 工程，需要分别构建。

```bash
cd 1.20.1 && ./gradlew build     # 需要 JDK 17
cd 1.21.1 && ./gradlew build     # 需要 JDK 21
```

产物位于 `<版本>/build/libs/`。

### 依赖 jar

本仓库**不**分发龙之研究、BrandonsCore 和 CodeChickenLib。构建前请把对应的 universal jar
放进 `1.20.1/libs/` 和 `1.21.1/libs/`，具体文件名写在各版本的 `build.gradle` 里。

## 实现说明

两个版本都用 Mixin，但注入的方法名不同，因为两版龙之研究编译时使用的映射表不一样：

- **1.20.1** 发布的是 SRG 命名的 universal jar，所以 mixin 注入 SRG 名
  （`m_8107_`、`m_6469_`），并带 `remap = false`。
- **1.21.1** 发布的是官方映射，所以 mixin 直接用源码名（`aiStep`、`hurt`）。

Mixin 配置通过 `META-INF/mods.toml` / `META-INF/neoforge.mods.toml` 里的 `[[mixins]]` 声明，
这种方式在开发环境和生产环境都能生效。

## 许可证

MIT。
