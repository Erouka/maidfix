# 车万女仆：酒狐修复（MaidFix）

[Touhou Little Maid（车万女仆）](https://www.curseforge.com/minecraft/mc-mods/touhou-little-maid) 的 NeoForge 1.21.1 附属模组，提供两个可单独开关的修复：

| 功能 | 默认 | 说明 |
| --- | --- | --- |
| 主人不误伤女仆 | 开 | 主人（以及同队且关闭友伤的玩家）对女仆的伤害完全无效：不掉血、不播受击音、不打断动作。怪物、火焰、摔落等伤害照常。 |
| 法术任务空闲游走 | 开 | 「法术战斗 / 远程法术」任务（来自「万法皆通」）在没有目标时会像原版「空闲 / 攻击」任务一样在活动范围内游走。默认**只在完全没有攻击目标时**才游走，有目标时保持原位，施法间隙不乱走。 |

## 为什么需要它

- **误伤**：TLM 的 `EntityMaid#hurt` 对被“主人/同队玩家”造成的伤害只做削弱（`clamp(amount / 5, 0, 2)`，每下最多掉 2 点），打久了还是会把女仆砍死。
- **站桩**：万法皆通的 `SpellCombatMeleeTask#enableLookAndRandomWalk()` 写死返回 `false`，TLM 因此不会给这两个任务挂“看向附近生物 + 随机游走”的行为；而 TLM 自己的任务默认返回 `true`。

## 安装

1. 需要 Minecraft **1.21.1** + **NeoForge 21.1.x** + **车万女仆（Touhou Little Maid）1.5.4**。
2. 把 [dist/maidfix-1.0.0.jar](dist/maidfix-1.0.0.jar)（或 [Releases](https://github.com/Erouka/maidfix/releases) 里的附件）放进 `mods/` 目录。
3. 「万法皆通（Touhou Little Maid: Spell）」是可选依赖：装了才有法术任务游走修复，没装也能正常加载。

**不要**同时使用之前那种直接修改 TLM / 万法皆通 jar 的补丁——硬补丁会把行为写死，让这里的开关失效。

## 配置

游戏内：**模组列表 → “车万女仆：酒狐修复” → 配置**（NeoForge 自动生成的配置页，带中文标签/说明）。

或直接编辑 `config/maidfix-common.toml`：

```toml
enableFriendlyFireFix = true   # 主人不误伤女仆
enableSpellTaskWander = true   # 法术任务空闲游走
wanderOnlyWhenNoTarget = true  # 只在没有攻击目标时游走；关掉则任务启用期间都允许游走
```

> 配置页是 NeoForge 按模组隔离的，所以它作为 TLM 的附属条目「车万女仆：酒狐修复」出现在模组列表里，无法塞进 TLM 自己的配置页。

## 工作原理

- **不误伤**：监听 NeoForge 的 `LivingIncomingDamageEvent`（在 `LivingEntity#hurt` 真正扣血之前触发），当受伤者是 `EntityMaid`、伤害来源是玩家、且 `maid.isAlliedTo(player)` 时取消事件。判定沿用 TLM 自己的 `isAlliedTo`，所以同队且关闭友伤的队友也一样打不到。
- **游走**：用 Mixin 注入 `SpellCombatMeleeTask#enableLookAndRandomWalk` 的 `HEAD`，按配置接管返回值：
  - `enableSpellTaskWander = false` → 不干预，保持万法皆通原本的站桩；
  - `wanderOnlyWhenNoTarget = true`（默认）→ 女仆 brain 的 `ATTACK_TARGET` 记忆为空才返回 `true`；
  - `wanderOnlyWhenNoTarget = false` → 直接返回 `true`。
- `SpellCombatFarTask` 委托给 `SpellCombatMeleeTask`，因此「远程法术」一并生效；法术任务自身行为的优先级是 1~2，TLM 的随机游走是 20（数字越小越优先），不会抢占战斗行为。
- 未安装万法皆通时，Mixin 配置的 plugin 会直接跳过该 Mixin，不会报错。

## 卸载 / 回退

删除 `maidfix-1.0.0.jar` 即可，完全不改动 TLM 和万法皆通本体。

## 构建

本仓库没有用 Gradle。`scripts/build.ps1` 是实际打包时用的脚本：直接以游戏实例里的 NeoForge / MC / TLM / 万法皆通的 jar 作为编译依赖，用 JDK 21 以 `--release 17` 编译并打包（不需要联网下载依赖）。

```powershell
powershell -ExecutionPolicy Bypass -File .\scripts\build.ps1 `
  -Jdk "C:\Program Files\Java\jdk-21.0.12" `
  -LibrariesDir "D:\PCI\.minecraft\libraries" `
  -ModsDir "D:\PCI\.minecraft\versions\1.21.1-NeoForge_21.1.267\mods"
```

产物在 `dist\maidfix-1.0.0.jar`。需要 JDK 21、Minecraft 1.21.1 + NeoForge 21.1.267 的客户端库（`libraries/`）以及已安装 TLM 1.5.4 的 mods 目录。

## 已验证

- 对真实游戏依赖（MC 1.21.1 + NeoForge 21.1.267 + TLM 1.5.4 + 万法皆通 1.9.3-alpha.1）编译通过；
- 离线自检：`mods.toml`、`maidfix.mixins.json` 解析正确；6 个类全部加载+链接成功（含 `MaidFixConfig` 静态初始化真实构建出 `ModConfigSpec`）；
- Mixin 注解反编译核对：`targets=SpellCombatMeleeTask`、`remap=false`、`method=enableLookAndRandomWalk`、`at=HEAD`、`cancellable=true`，回调描述符与目标方法 `(EntityMaid)Z` 匹配；
- 目标方法在已安装的万法皆通 jar 中确认存在。

> 未在带图形界面的游戏内实际启动测试，第一次进游戏请确认开关页与两个功能表现。

## English summary

**MaidFix** is a NeoForge 1.21.1 addon for Touhou Little Maid with two toggleable fixes:

1. **No friendly fire from the owner** — incoming damage to a maid from its owner (or allied players, matching TLM's `isAlliedTo`) is cancelled via `LivingIncomingDamageEvent`.
2. **Spell-combat tasks wander when idle** — a Mixin on Touhou Little Maid: Spell's `SpellCombatMeleeTask#enableLookAndRandomWalk` makes the spell-combat tasks wander around like vanilla tasks, but only when there is no attack target (configurable).

All options live in `config/maidfix-common.toml` and in the in-game config screen for **“车万女仆：酒狐修复”**. Delete the jar to uninstall; the original mods are untouched.

## License

[MIT](LICENSE)
