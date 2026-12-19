# Changelog

## v1.0.0 — 2026-12-07

首个版本。

- **不误伤**：主人（以及同队且关闭友伤的玩家）对女仆的伤害完全无效：不掉血、不播受击音、不打断动作；怪物/火焰/摔落等照常。可通过 `enableFriendlyFireFix` 开关。
- **法术任务空闲游走**：「法术战斗 / 远程法术」任务没有目标时会在活动范围内游走。可通过 `enableSpellTaskWander` 开关；默认 `wanderOnlyWhenNoTarget = true`，只在该女仆完全没有攻击目标时才游走，有目标时保持原位。
- 修复逻辑改为独立附属模组，不再需要修改车万女仆 / 万法皆通的 jar；删除即卸载。
- 游戏内 NeoForge 模组配置页（中文 / English）与 `config/maidfix-common.toml`。
- 未安装「万法皆通」时自动跳过游走 Mixin，不报错。
