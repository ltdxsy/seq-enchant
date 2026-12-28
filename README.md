# Sequence Enchant（seq-enchant）

Minecraft Fabric mod：用「组块 → 模板 → 序列附魔槽」拼装序列附魔。

- 组块：四种类型——触发条件、效果、目标、数值。
- 模板：物品，四个框各装 1 个对应型组块，外加质量。
- 序列附魔槽：武器上 1 个，按顺序容纳多个模板；命中时依次询问模板并结算。
- 规则口径见 `docs/rules.md`，组块词条表见 `docs/blocks.md`，命令见 `docs/commands.md`，计划见 `docs/PLAN.md`。

## 环境

- Minecraft 1.21.11
- Fabric Loader >= 0.19.3
- Fabric API 0.141.7+1.21.11（或 1.21.11 的更新版本）
- Java 21

## 构建与测试

```
gradle build   # 产物：build/libs/seq-enchant-0.1.0.jar
gradle test    # 纯逻辑单元测试
```

`gradle runClient` 需要可用的显示环境；`gradle runServer` 可无头起服务端。

## 快速上手

```
/seqenchant template give 10
/seqenchant template set trigger hit 1.0
/seqenchant template set effect ignite 1.0
/seqenchant template set target V
/seqenchant template set value 4
/give @s diamond_sword
```

剑放主手、模板放副手（按 F 交换），然后：

```
/seqenchant slot add
/seqenchant slot list
```

命中实体即按模板结算：效果量 = 数值 × 效果系数 × 触发系数，费用为经验等级。

## 目录

- `src/main/java/dev/ltdxsy/seqenchant/core/` — 模型（组块、模板、槽）
- `src/main/java/dev/ltdxsy/seqenchant/logic/` — 询问与结算、修复/升级/去除
- `src/main/java/dev/ltdxsy/seqenchant/registry/` — 物品与 NBT 读写
- `src/main/java/dev/ltdxsy/seqenchant/ui/` — 命令、命中钩子、客户端 tooltip
- `docs/` — 规则、命令、计划

## 当前状态

开发中。已支持触发条件 `hit` / `crit` / `kill`，效果组块 `damage` / `ignite` / `knockback` / `heal`；序列附魔槽暂存在物品的 `custom_data` 里，尚未接入附魔台/铁砧。
