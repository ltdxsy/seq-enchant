# /seqenchant 命令（最小入口）

主手 = 模板或武器；副手 = 待加入槽的模板。
模板与序列附魔槽存在物品的 `minecraft:custom_data` 组件里（键 `seq_template` / `seq_slot`）。

## 命令

- `/seqenchant template give [quality]` — 给一个空模板（默认质量 10）
- `/seqenchant template set trigger <id> <coeff>` — 触发条件组块：事件型如 hit 1.0、crit 0.5；状态型如 A.poisoned、V.in_water
- `/seqenchant template set effect <id> <coeff>` — 效果组块（damage/ignite/knockback/heal/leech/lightning/use_offhand/give_item_mainhand/give_item_offhand/durability_armor/durability_mainhand/durability_offhand）
- `/seqenchant template set target <A|V|P|B|I>` — 目标组块（也接受全名 ATTACKER / VICTIM / HIT_POINT / HIT_BLOCK / ITEM）
- `/seqenchant template set value <value> [quality]` — 数值组块：数字常量，或状态变量（如 V.max_hp、A.exp_level），变量可带质量（默认 10）
- `/seqenchant template clear <trigger|effect|target|value>`
- `/seqenchant block give trigger <id> <coeff>` — 给一个触发条件组块物品
- `/seqenchant block give effect <id> <coeff>` — 给一个效果组块物品
- `/seqenchant block give target <A|V|P|B|I>` — 给一个目标组块物品
- `/seqenchant block give value <value> [quality]` — 给一个数值组块物品（常量或 <A|V>.<状态> 变量）
- `/seqenchant block info` — 看主手组块物品的内容
- `/seqenchant template info` — 看主手模板的四框、质量、状态、效果量
- `/seqenchant template repair` — 修复损坏模板：消耗材料档位表中的材料，质量 -5%
- `/seqenchant template upgrade <totalValue> <requiredValue> [roll]` — 质量升级（成功率 1 − 1/(n+1)）
- `/seqenchant slot add` — 把副手模板加入主手物品的序列附魔槽
- `/seqenchant slot list` — 看主手物品槽内各模板
- `/seqenchant slot remove <index>` — 去除模板，按质量与状态消耗经验等级
- `/seqenchant slot move <from> <to>` — 调整模板顺序
- `/seqenchant sim hit <trigger> [M] [attackDamage]` — 模拟一次命中询问（M 默认取玩家经验等级；attackDamage 默认 0）

## 走一遍完整回路

```
/seqenchant template give 10
/seqenchant template set trigger hit 1.0
/seqenchant template set effect ignite 1.0
/seqenchant template set target V
/seqenchant template set value 4
/seqenchant template info
/give @s diamond_sword
```

把剑拿在主手、模板放在副手（按 F 交换），然后：

```
/seqenchant slot add
/seqenchant slot list
/seqenchant sim hit hit 100
```

看损坏与停询：把数值改成 12（Q=10，12 ∈ (10, 15] → 损坏），重新 add 后模拟两次：

```
/seqenchant template set value 12
/seqenchant slot add
/seqenchant sim hit hit 100
/seqenchant sim hit hit 100
```

看去除：

```
/seqenchant slot remove 0
```

## 实战触发（2026-12-27 追加）

- 玩家命中实体后（AFTER_DAMAGE），按「先盔甲后手持」顺序询问带槽物品：M = 玩家经验等级，结算后扣经验等级并写回模板状态；玩家受击时走 hurt 分支。
- 触发条件：事件型 hit / crit / kill / hurt / sneak_attack / sprint_hit / falling；状态型 `<A|V>.<状态>`（poisoned/burning/in_water/low_hp/full_hp/dead/frozen/sneaking/on_ground）。
- 效果组块：damage / ignite / knockback / heal / leech / lightning / use_offhand / durability_armor / durability_mainhand / durability_offhand；目标块 A/V 生效，P/B/I 暂不执行。
- 数值组块：常量或状态变量（hp/max_hp/missing_hp/exp_level/attack_damage/fall_distance/status_count，带质量缩放）。
- 物品有槽时显示附魔光泽；客户端 tooltip 显示槽内模板（四框 + 质量 + 状态）。

## 已知限制

- 序列附魔槽存在物品的 custom_data 里，还不是真正的附魔（无附魔台/铁砧整合）。
- 触发条件 id 不校验存在性（未知 id 视为不触发）；效果只做了 4 个；P/I 目标暂不执行；damage 效果可能被受击无敌帧挡掉。
- 修复/升级消耗材料与价值表为占位。
