# 组块词条表（v0）

四型组块：触发条件、效果、目标、数值。模板四个框各装 1 个对应型组块。
组块已是物品：`seq-enchant:trigger_block` / `effect_block` / `target_block` / `value_block`（内容存在物品的 `custom_data.seq_block`，物品名按内容显示，用 `/seqenchant block give ...` 获得）。
缩放/系数为占位值（2026-12-27），后续可调。

## 装入模板框（铁砧）

- 铁砧：左槽放模板，右槽放组块物品 → 输出装入该组块的新模板（消耗 1 级经验，原模板与组块各消耗 1 个）。
- 模板对应框已有组块时**不能装入**（不出结果）。
- 命令 `/seqenchant template set ...` 仍可直接改主手模板。

## 用铁砧给武器附魔

- 铁砧：左槽放武器/物品（数量为 1、非模板/组块），右槽放模板 → 输出带该模板的同一物品（模板追加到序列附魔槽末尾；消耗 1 级经验，模板消耗 1 个）。
- 可重复叠多个模板（槽是列表，无上限）。

## 一、触发条件组块

### 事件型（无点号 id）
| id | 含义 | 建议系数 |
|---|---|---|
| hit | 每次命中 | 1.0 |
| crit | 暴击 | 0.5 |
| kill | 击杀 | 0.4 |
| hurt | 玩家受击（受击分支） | 0.6 |
| sneak_attack | 潜行时命中 | 0.3 |
| sprint_hit | 疾跑命中 | 0.5 |
| falling | 下落中命中 | 0.5 |

### 状态型（id 为 `<A|V>.<状态>`）
| 状态 | 含义 |
|---|---|
| poisoned | 中毒 |
| burning | 着火 |
| in_water | 在水/雨中 |
| low_hp | 生命 < 上限 30% |
| full_hp | 满血 |
| dead | 已死亡 |
| frozen | 被冰冻 |
| sneaking | 潜行中 |
| on_ground | 在地面 |

例：`A.poisoned`、`V.burning`、`A.in_water`、`V.low_hp`。

## 二、目标组块

| id | 名称 | 说明 |
|---|---|---|
| A | ATTACKER | 施术者 |
| V | VICTIM | 受害者 |
| P | HIT_POINT | 命中点（暂未用于效果） |
| B | HIT_BLOCK | 击中的方块：仅击中方块事件有值，命中实体时为空（模板不执行） |
| I | ITEM | 物品（暂未用于效果） |

## 三、数值组块

### 常量
数字（如 `4`、`0.5`）。

### 状态变量（`<A|V>.<状态>`，带质量，默认质量 10）
效果量用值 = 状态原始值 × baseScale × (质量 / 10)。

| 变量 | 含义 | baseScale |
|---|---|---|
| hp | 当前生命 | 0.1 |
| max_hp | 生命上限 | 0.1 |
| missing_hp | 生命上限 − 当前生命 | 0.1 |
| exp_level | 经验等级（A） | 1.0 |
| attack_damage | 本次已造成伤害 | 1.0 |
| fall_distance | 本次下落距离 | 1.0 |
| status_count | 身上状态效果种数 | 1.0 |

例：`V.max_hp` 质量 10 → 上限 20 的目标给数值 2.0；质量 20 → 4.0。

## 四、效果组块

| id | 数值含义 | 说明 |
|---|---|---|
| damage | 伤害点 | 对目标扣血 |
| ignite | 秒 | 点燃 |
| knockback | 击退强度 | 从施术者方向击退 |
| heal | 生命点 | 治疗目标 |
| leech | 比例 | 回复「本次已造成伤害 × 比例」的自身生命 |
| lightning | 道数 | 召唤 N 道闪电劈中目标 |
| use_offhand | — | 用施术者副手物品对目标使用（见下方说明） |
| give_item_mainhand | — | 强制把施术者副手物品塞进目标主手；原有主手物品尝试放入目标背包（玩家），放不下/无背包则掉落；生物只有 canPickUpLoot 的（僵尸/骷髅等）才放，放不了就不放 |
| give_item_offhand | — | 同上，但塞进目标副手 |
| durability_armor | 耐久点 | 目标四件盔甲各扣 N 点耐久 |
| durability_mainhand | 耐久点 | 目标主手物品扣 N 点耐久 |
| durability_offhand | 耐久点 | 目标副手物品扣 N 点耐久 |

尚未实现（备选）：apply_effect（状态效果 id）、explosion、launch、dash、pull、teleport、freeze、particle、sound。

### use_offhand 对副手物品的处理
- 食物：目标瞬间食用并获得对应效果（目标若是玩家，同时加饥饿与饱食）。
- 牛奶桶：目标瞬间喝奶，清除全部状态效果（桶变空桶）。
- 普通药水：目标瞬间获得该药水的效果。
- 末影珍珠：让末影珍珠落在目标脚底（目标玩家/生物都一样），原版逻辑会把施术者传送到落点；副手减 1。
- 溅射 / 滞留药水：在目标脚下生成对应投掷物炸开。
- 盔甲：给目标穿上（同部位已有盔甲则掉落换新）；目标若是玩家：若其身上盔甲带绑定诅咒则不会穿上，否则穿上并把旧盔甲尝试塞进背包，塞不下就掉落。
- 方块：直接在目标腿的方块位置放置（忽略实体碰撞；腿位不可替换则放头部一格）。
- 水桶 / 岩浆桶：直接在目标腿的位置放流体（目标腿位可替换且无流体时），桶变空桶。
- 空桶：先尝试挤奶（走原版实体交互），失败则尝试舀起目标腿部的源水/源岩浆（该处变空气，桶变对应桶）。
- 其他：走原版实体交互（喂食、挤奶、命名牌、拴绳、剪刀等），未接受再回退 `useOnEntity`。

## 数值与效果的算式

设数值组块总值 V（常量：V = 给定数字；状态变量：V = 状态值 × baseScale × 质量 / 10）。
效果量 A = V × 效果组块系数；所需费用 N = A × 触发条件系数。
其中 use_offhand / give_item_mainhand / give_item_offhand 的 A 再乘「64 / 副手物品最大堆叠数」（64 = 所有物品的最大堆叠数，配置在 ValueConfig.maxStackBase）：64 堆叠的物品 ×1，16 堆叠 ×4，不可堆叠（最大 1）×64。
各效果里 A 的用法：

| 效果 | 算式 |
|---|---|
| damage | 伤害 = A 点 |
| ignite | 点燃时长 = A 秒（tick = round(A × 20)） |
| knockback | 击退强度 = A |
| heal | 治疗 = A 点生命 |
| leech | 回复自身生命 = 本次已造成伤害 × A |
| lightning | 闪电道数 = round(A) |
| durability_armor / durability_mainhand / durability_offhand | 每件扣耐久 = round(A) 点 |
| use_offhand | 不受 A 影响 |
