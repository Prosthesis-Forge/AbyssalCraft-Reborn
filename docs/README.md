# 深渊国度 · 内容设计文档

这里写的是深渊国度（AbyssalCraft，模组 ID `abyssalcraft`）要做成什么样：有哪些内容、规则和数值。四个目标版本（1.20.1、1.21.1、26.1.2、26.4.1）的内容相同，版本差异只存在于实现。

## 文档索引

| 文档 | 内容 |
| --- | --- |
| [overview.md](overview.md) | 定位、目标版本、内容规模、推进路线、内容模块划分 |
| [materials.md](materials.md) | 金属、宝石、晶体、暗影材料、铸币与雕版、燃料 |
| [blocks.md](blocks.md) | 石材与木材家族、矿石、自然方块、装饰、机关 |
| [equipment.md](equipment.md) | 工具、武器、护甲、升级套件、附魔 |
| [items.md](items.md) | 食物、解药、书、钥匙、法杖、戒指与其他功能物品 |
| [machines.md](machines.md) | 结晶器、嬗变器、物质化器、雕刻机等机器，锻造与物品传输 |
| [energy.md](energy.md) | 潜能（PE）、神像与护符、力量之地、异变 |
| [rituals.md](rituals.md) | 仪式祭坛与全部仪式 |
| [spells.md](spells.md) | 卷轴、施法与全部法术 |
| [knowledge.md](knowledge.md) | 死灵之书、研究、献祭与全知识 |
| [effects.md](effects.md) | 瘟疫、反物质、药水、阵营免疫、伤害类型 |
| [entities.md](entities.md) | 普通生物、精英、投射物、自然生成 |
| [bosses.md](bosses.md) | 四位首领的召唤、技能与战利品 |
| [dimensions.md](dimensions.md) | 四个维度、黑暗之地、群系、地物、传送门 |
| [structures.md](structures.md) | 结构、分布与战利品箱 |
| [progression.md](progression.md) | 进度树与触发条件 |
| [client.md](client.md) | 界面、按键、天空、粒子、音效、模型与贴图 |
| [config.md](config.md) | 全部配置项与默认值 |
| [integration.md](integration.md) | 必需与可选联动、插件接口、数据包扩展点 |

`validation/` 存放校验脚本使用的数据和美术资产目录，不是设计文档。

## 约定

- **ID**：省略命名空间的 ID 都属于 `abyssalcraft`。
- **数量级**：时间单位是刻（t，20t 为 1 秒）；`硬度/抗性` 写成 `3/6`；`2–4` 表示两端都包含。
- **药水等级**：用罗马数字，I 级对应 amplifier 0。
- **书阶**：死灵之书的等级，0 到 4，见 [knowledge.md](knowledge.md)。
- **PE**：潜能（Potential Energy），见 [energy.md](energy.md)。
- **数据来源**：普通合成、熔炼和机器配方以数据文件为准，文档只写规则和关键配方。仪式、法术、研究、异变的完整清单以文档为准。

## 用语

| 中文 | ID 或英文 | 说明 |
| --- | --- | --- |
| 深渊荒原 | `abyssal_wasteland` | 简称荒原 |
| 恐惧之地 | `dreadlands` | |
| 奥穆索 | `omothol` | |
| 黑暗领域 | `dark_realm` | |
| 黑暗之地 | Darklands | 主世界群系组 |
| 渊素、精炼珊瑚、恐惧素、魂素 | abyssalnite、refined coralium、dreadium、ethaxium | 四种主金属 |
| 暗影碎屑、暗影碎片、暗影宝石 | `shadow_fragment`、`shadow_shard`、`shadow_gem` | 从小到大 |
| 水晶、水晶碎片、水晶碎屑、晶簇 | crystal、crystal shard、crystal fragment、crystal cluster | 元素晶体的四种尺寸，统一用“水晶” |
| 扎哈尔、查伽洛斯、萨克托斯、阿索拉 | J'zahar、Cha'garoth、Sacthoth、Asorah | 四位首领 |
| 旧日阵营 | eldritch | 奥穆索的居民 |

## 维护

- 改动内容时先改对应文档，再改代码。
- 一项内容只在一份文档里定义，其他文档用链接引用。
- 文档只写设计，不写施工记录、测试日志或任务编号。
