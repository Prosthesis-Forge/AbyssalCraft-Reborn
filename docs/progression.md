# 进程

本模组的进度是一棵独立的进度树，根进度为“死灵之书”。研究另有一套进度，用来解锁书中的条目，见 [knowledge.md](knowledge.md#研究)。

## 主线

```mermaid
flowchart LR
  A[制作死灵之书] --> B[黑暗之地采集素材]
  B --> C[门钥匙]
  C --> D[深渊荒原]
  D --> E[召唤并击败阿索拉]
  E --> F[恐惧之地蕴能门钥匙]
  F --> G[恐惧之地]
  G --> H[封印钥匙、击败查伽洛斯]
  H --> I[奥穆索铸门钥匙]
  I --> J[奥穆索]
  J --> K[击败扎哈尔]
  K --> L[黑暗领域、深渊之书]
```

每一步需要的材料都能在到达那一步之前取得，任何一个阶段都不依赖运气或其他模组。

## 进度树

类型为“挑战”的进度完成时在聊天栏公告，其余为普通进度。所有进度都没有额外奖励。

### 起点与材料

| 进度 | ID | 前置 | 条件 |
| --- | --- | --- | --- |
| 死灵之书 | `root` | — | 取得死灵之书 |
| 比钻石更好 | `mine_abyssalnite` | `root` | 取得渊素矿石 |
| 海洋的宝石 | `mine_coralium` | `mine_abyssalnite` | 取得珊瑚宝石 |
| 纯粹黑暗的宝石 | `shadow_gems` | `mine_coralium` | 取得暗影宝石 |
| 绿色的东西 | `mine_abyssal_coralium` | `shadow_gems` | 取得深渊珊瑚矿石或其产物 |
| 似曾相识的矿石 | `mine_abyssal_ores` | `mine_abyssal_coralium` | 取得任一深渊矿石 |
| 恐惧之地的矿物 | `mine_dreadlands_ores` | `mine_abyssal_ores` | 取得任一恐惧之地矿石 |
| 没有瘟疫的金属 | `dreadium` | `mine_dreadlands_ores` | 取得恐惧素锭 |
| 灵魂的材质 | `ethaxium` | `dreadium` | 挑战：取得魂素锭 |

### 死灵之书与仪式

| 进度 | ID | 前置 | 条件 |
| --- | --- | --- | --- |
| 荒原的知识 | `necronomicon_abyssal_wasteland` | `root` | 取得深渊荒原死灵之书 |
| 腐化者的知识 | `necronomicon_dreadlands` | 上一项 | 取得恐惧之地死灵之书 |
| 未知的知识 | `necronomicon_omothol` | 上一项 | 取得奥穆索死灵之书 |
| 不该知道的一切 | `abyssalnomicon` | 上一项 | 挑战：取得深渊之书 |
| 黑暗技艺 | `ritual_altar` | `root` | 挑战：用死灵之书建成仪式祭坛 |
| 书的怒火 | `ritual_summon` | `ritual_altar` | 完成一次召唤仪式 |
| 不需要工作台 | `ritual_create` | `ritual_altar` | 完成一次创造仪式 |
| 魔法繁殖 | `ritual_breed` | `ritual_altar` | 完成一次繁殖仪式 |
| 修格斯横行 | `shoggoth_infestation` | `ritual_breed` | 繁殖仪式引来修格斯 |
| 秘术炼金 | `ritual_potion` | `ritual_altar` | 完成一次药水仪式 |
| 临时信标 | `ritual_potion_aoe` | `ritual_altar` | 完成一次范围药水仪式 |
| 力量融合 | `ritual_infusion` | `ritual_altar` | 完成一次注能仪式 |

### 维度与首领

| 进度 | ID | 前置 | 条件 |
| --- | --- | --- | --- |
| 欢迎来到荒原 | `enter_abyssal_wasteland` | `root` | 挑战：进入深渊荒原 |
| 亡者再亡 | `kill_dragon_minion` | `enter_abyssal_wasteland` | 击杀龙族仆从 |
| 陨落者归来 | `summon_asorah` | `enter_abyssal_wasteland` | 召唤阿索拉 |
| 还剩两个 | `kill_asorah` | `summon_asorah` | 挑战：击败阿索拉 |
| 欢迎来到恐惧之地 | `enter_dreadlands` | `kill_asorah` | 挑战：进入恐惧之地 |
| 痛击瘟疫 | `kill_dreadguard` | `enter_dreadlands` | 击杀恐惧守卫 |
| 恐惧野兽的巢穴 | `enter_chagaroth_lair` | `enter_dreadlands` | 打开巢穴的封印锁，或使用恐惧祭坛 |
| 恐惧野兽的末路 | `kill_chagaroth` | `enter_chagaroth_lair` | 挑战：击败查伽洛斯 |
| 欢迎来到终点 | `enter_omothol` | `kill_chagaroth` | 挑战：进入奥穆索 |
| 坑底 | `enter_dark_realm` | `enter_omothol` | 进入黑暗领域 |
| 真是难缠 | `kill_gatekeeper_minion` | `enter_omothol` | 击杀守门人仆从 |
| 野生的扎哈尔 | `locate_jzahar` | `enter_omothol` | 触发扎哈尔的刷新点 |
| 弑神 | `kill_jzahar` | `locate_jzahar` | 挑战：击败扎哈尔 |
| 影中之影 | `kill_sacthoth` | `ritual_summon` | 挑战：击败萨克托斯 |

### 钥匙、机器与头颅

| 进度 | ID | 前置 | 条件 |
| --- | --- | --- | --- |
| 亡者之钥 | `gateway_key` | `root` | 取得门钥匙 |
| 奇怪的石头 | `infused_powerstone` | `gateway_key` | 取得恐惧之地注能石 |
| 恐惧之钥 | `dreadlands_gateway_key` | `gateway_key` | 取得恐惧之地蕴能门钥匙 |
| 古老之钥 | `omothol_gateway_key` | `dreadlands_gateway_key` | 取得奥穆索铸门钥匙 |
| 违背物理 | `transmutator` | `root` | 制作嬗变器 |
| 万物皆可结晶 | `crystallizer` | `transmutator` | 制作结晶器 |
| 自制材料 | `materializer` | `crystallizer` | 制作物质化器 |
| 晶体收藏 | `crystal_bag` | `materializer` | 制作任一晶体袋 |
| 无限伪币 | `engraver` | `root` | 制作雕刻机 |
| 猎杀食尸鬼 | `kill_depths_ghoul` | `root` | 击杀深渊食尸鬼 |
| 狩猎开始 | `depths_ghoul_head` | `kill_depths_ghoul` | 取得深渊食尸鬼头颅 |
| 永远的朋友 | `pete_head` | `depths_ghoul_head` | 取得皮特头颅 |
| 暴躁的头 | `wilson_head` | `pete_head` | 取得威尔逊先生头颅 |
| 医生的头 | `orange_head` | `wilson_head` | 取得奥兰治医生头颅 |

## 触发规则

- 取得类进度以物品进入背包为准，合成、交易、拾取都算。
- 击杀类进度授予造成击杀的玩家。
- 仪式类进度授予举行仪式的玩家。
- 祭坛、仪式、巢穴与首领使用本模组的进度触发器，数据包也可以使用，见 [integration.md](integration.md#进度触发器)。
