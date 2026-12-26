# 联动与扩展

## 依赖

| 模组 | 关系 | 用途 |
| --- | --- | --- |
| GeckoLib | 必需 | 首领、精英与武士护甲的骨骼动画 |
| TerraBlender | 必需 | 把黑暗之地加入主世界 |
| JEI | 可选 | 配方与仪式查询 |
| Hardcore Darkness | 可选 | 按配置使各维度更暗 |

- 可选模组不存在时，相关功能静默关闭，不影响其他内容。
- 死灵之书由本模组自己的界面呈现，不需要其他书籍模组。

## JEI

| 分类 | 内容 |
| --- | --- |
| 结晶、嬗变、物质化、雕刻 | 机器配方 |
| 结晶器燃料、嬗变器燃料 | 燃料与时长 |
| 铁砧锻造 | 见 [machines.md](machines.md#铁砧锻造) |
| 撕裂 | 见 [machines.md](machines.md#撕裂) |
| 创造、注能、转化仪式 | 祭品布局、书阶、维度、PE 与活祭要求 |
| 法术 | 材料、卷轴等级、PE 与书阶 |

写有不同法术的卷轴在物品列表中分开显示，各自查到铭刻方法。

未解锁的配方照常显示材料，名称按知识规则显示为阿克罗文字。

## 数据包

以下内容由数据包定义，可以增加、修改或移除：

| 内容 | 位置 |
| --- | --- |
| 普通合成、熔炼、切石 | 原版配方类型 |
| 结晶、嬗变、物质化、雕刻、铁砧锻造、撕裂 | 本模组的配方类型 |
| 研究与书页的解锁条件 | 进度 |
| 战利品 | 生物、方块、结构箱子，以及加入原版箱子的内容 |
| 群系、地物、矿石、结构与分布 | 世界生成 |
| 伤害类型、附魔、标签 | 对应的数据目录 |

仪式、法术和异变由代码注册，不通过数据包修改。

### 标签

| 标签 | 用途 |
| --- | --- |
| `shoggoth_worship_targets`（方块） | 修格斯与残存者膜拜的方块 |
| `dark_offspring_spawns`、`dark_offspring_double_spawns`（群系） | 黑暗幼崽的生成位置，后者权重加倍 |
| `evil_animal_spawns`（群系） | 邪恶动物的生成位置 |
| `has_coralium_ore_*`（群系） | 珊瑚矿石的三种分布 |
| `has_structure/*`（群系） | 每种结构的生成位置 |
| `shadow_creatures`、`omothol_dwellers`（生物） | 撕裂配方引用的生物，也可以在配方中改用其他标签 |
| `coralium_plague_carriers`、`dread_plague_carriers`（生物） | 传播瘟疫并对其免疫的生物 |
| `prey/<生物 ID>`（生物） | 该生物猎食的对象 |
| `counterparts/<反物质生物 ID>`（生物） | 与该反物质生物接触时双双湮灭的生物 |
| `rivals_of_jzahar`（生物） | 会被扎哈尔驱逐的首领 |
| `engravings`、`coins`、`engraved_coins`（物品） | 雕刻机的雕版，可以熔炼的铸币，刻有图案的铸币 |
| `ghoul_food`（物品） | 能把食尸鬼从猎物身边引开的肉 |
| `acid_proof`（方块、物品） | 修格斯的酸液不能腐蚀的方块和盔甲 |
| `repairs/<材料>`（物品） | 可以在铁砧上修理该种工具和盔甲的物品 |
| `research/<研究 ID>`（物品） | 完成该项研究之前，名称显示为阿克罗文字的物品 |

工具等级、矿物、木材、石材、食物等使用加载器的通用标签，与其他模组的材料互通。

### 进度触发器

| 触发器 | ID | 可用条件 |
| --- | --- | --- |
| 建成祭坛 | `abyssalcraft:altar_built` | — |
| 完成仪式 | `abyssalcraft:ritual_performed` | `ritual` 仪式 ID、`kind` 仪式类型 |
| 打开巢穴 | `abyssalcraft:lair_opened` | — |
| 唤醒首领 | `abyssalcraft:boss_awakened` | `boss` 首领的实体 ID，精英刷新点同样触发 |

条件写在 `event` 里，不写的条件不作要求，例如 `"conditions": { "event": { "kind": "summon" } }`。召唤仪式召来的生物另外触发原版的 `minecraft:summoned_entity`。

## 插件接口

其他模组实现 `IACPlugin`，通过 Java 的服务加载机制注册，可以登记：

- 修格斯的猎物；
- 珊瑚瘟疫与恐惧瘟疫的免疫者；
- 珊瑚瘟疫与恐惧瘟疫的携带者，携带者自动免疫。

规则：

- 每个插件有唯一 ID，并声明接口版本，版本不符的插件不加载。
- 登记只在启动阶段开放。一个插件出错时撤销它的登记并写入日志，不影响其他插件。
- Forge 1.20.1 另外接受同名的模组间通信消息：`shoggothFood`、`addDreadPlagueImmunity`、`addDreadPlagueCarrier`、`addCoraliumPlagueImmunity`、`addCoraliumPlagueCarrier`。

接口中的类型在四个目标版本中保持同样的名称与含义。
