# 知识

## 死灵之书

| 书 | ID | 阶 | PE 容量 | 配方 |
| --- | --- | --- | --- | --- |
| 死灵之书 | `necronomicon` | 0 | 5000 | 书、6 腐肉、2 铁锭 |
| 深渊荒原死灵之书 | `abyssal_wasteland_necronomicon` | 1 | 10000 | 死灵之书、3 深渊荒原之皮 |
| 恐惧之地死灵之书 | `dreadlands_necronomicon` | 2 | 20000 | 上一阶、3 恐惧之地之皮 |
| 奥穆索死灵之书 | `omothol_necronomicon` | 3 | 40000 | 上一阶、3 奥穆索之皮 |
| 深渊法典 | `abyssalnomicon` | 4 | 100000 | 上一阶、4 魂素锭、守门人精华、3 邪术鳞片 |

- 使用打开对应阶级的书。升级时保留 PE。
- 潜行对方块使用，依次尝试：成形祭坛、举行仪式、成形力量之地。
- 对 PE 容器使用时放入容器充能或放能。
- 书阶决定能举行的仪式、能铭刻的法术、能使用的祭坛石材，以及能在哪些维度中使用。

## 内容

书由 Patchouli 呈现。五本书内容累积，高阶书包含低阶书的全部条目。

| 分类 | 内容 |
| --- | --- |
| 信息 | 神话背景、神祇、PE、维度与生物 |
| 材料 | 材料与物品 |
| 合成 | 合成、晶化、嬗变、物质化与雕刻 |
| 仪式 | 每个仪式的书阶、维度、PE、活祭、中心物与基座布局 |
| 法术 | 每个法术的卷轴、目标、PE 与试剂 |
| 结构 | 多方块结构与自然结构 |
| 力量之地 | 三种力量之地的逐层预览 |
| 进程 | 引导与下一步目标 |
| 研究 | 42 项研究，分为群系、维度、实体、经历、死灵之书五个子类 |

- 每个条目都有正文，不留空页。标题在同一种语言内不重复。
- 未解锁的条目显示为阿克洛文字，并给出解锁条件的提示。有一页永远无法破译。
- 在书中点击一件物品，会翻到讲它如何制作的合成页或仪式页。法术页带有打开法术书的按钮。
- 书的首页有搜索框，输入文字会按标题列出已解锁的条目。
- 部分页面可以“研读”，研读本身也是一种解锁条件。

书籍内容以版本无关的条目数据保存，由数据生成产出 Patchouli 文件。没有 Patchouli 的版本用同一份数据接入其他书籍实现。

## 研究

研究完成后永久有效，玩家死亡不丢失。完成状态与进度 `abyssalcraft:research/<id>` 双向同步。

| 条件 | 触发 |
| --- | --- |
| 群系 | 进入群系，每 200t 检查一次 |
| 维度 | 进入维度 |
| 击败实体 | 击败指定实体、任一实体或全部实体 |
| 获得物品 | 背包中出现本模组物品 |
| 打开书 | 打开指定阶级的死灵之书 |
| 研读页面 | 研读指定页面 |
| 经历 | 感染瘟疫、举行仪式等行为 |
| 进度 | 完成指定进度 |

| 子类 | 研究 |
| --- | --- |
| 群系 | 黑暗之地 `darklands`、珊瑚侵染沼泽 `coralium_infused_swamp`、珊瑚群系 `coralium_biomes` |
| 维度 | 深渊荒原 `abyssal_wasteland`、恐惧之地 `dreadlands`、奥穆索 `omothol`、黑暗领域 `dark_realm`、下界 `nether` |
| 实体：深渊 | `abyssal_zombie`、`depths_ghoul`、`skeleton_goliath`、`spectral_dragon`、`coralium_infested_squid` |
| 实体：恐惧 | `dread_mob`、`elite_dread_mob`、`dread_spawn`、`dreadling`、`dreadguard`、`spawn_of_chagaroth`、`fist_of_chagaroth`、`dreaded_ghoul`、`demon_animal` |
| 实体：奥穆索 | `omothol_ghoul`、`minion_of_the_gatekeeper` |
| 实体：暗影 | `shadow_mobs`、`shadow_creature`、`shadow_monster`、`shadow_beast`、`shadow_ghoul`、`sacthoth` |
| 实体：其他 | `anti_mob`、`evil_animal`、`shoggoth`、`shub_offspring`、`ghoul`、`kill_all_bosses` |
| 经历 | 珊瑚瘟疫 `coralium_plague`、恐惧瘟疫 `dread_plague` |
| 死灵之书 | `abyssal_wasteland_necro`、`dreadlands_necro`、`omothol_necro`、`abyssalnomicon` |

`kill_all_bosses` 需要击败阿索拉、查伽洛斯、扎哈尔和萨克托斯，只能亲自完成，全知状态不能代替。

## 全知

- **全知经卷** `scriptures_of_omniscience`：使用后知晓一切，创造模式以外消耗。只在创造模式物品栏中提供。
- **命令** `/acunlockallknowledge`：权限等级 2，切换全知状态，对应的研究进度随之授予或撤销。

## 同步

服务端保存知识数据。单项解锁发送增量，进入世界和切换维度后延迟 `knowledge_sync_delay` 发送完整数据，打开书时是否额外校验由 `sync_data_on_book_opening` 决定。
