# 配置

分为客户端配置和通用配置两个文件。服务器的通用配置决定玩法，客户端配置只影响显示。默认值就是设计意图中的正常体验。

标注“重启”的选项修改后需要重新启动游戏，生成类选项只影响新区块。

## 客户端

| 键 | 默认 | 作用 |
| --- | --- | --- |
| `particle_block` | 开 | 方块粒子 |
| `particle_entity` | 开 | 实体粒子 |
| `dark_realm_smoke_particles` | 开 | 黑暗领域中非暗影生物冒黑烟 |
| `shaders` | 开 | 四个维度的天空、传送门、黑洞、地面上的攻击预警和部分生物的皮肤由着色器绘制；关闭后改用贴图，适合较慢的显卡 |
| `depths_helmet_overlay_opacity` | 1.0（0.5–1.0） | 深渊头盔遮罩的不透明度 |

## 通用 `general`

| 键 | 默认 | 作用 |
| --- | --- | --- |
| `should_spread` | 开 | 液态珊瑚在深渊荒原以外也同化液体、转化方块 |
| `should_infect` | 关 | 珊瑚瘟疫在深渊荒原以外传染 |
| `destroy_ocean` | 关 | 液态珊瑚沿海洋扩散，对性能影响很大 |
| `hardcore_mode` | 关 | 困难模式强化 |
| `damage_ampl` | 1.0（1–10） | 困难模式强化中穿甲伤害的倍率 |
| `anti_item_disintegration` | 开 | 液态反物质销毁掉落物 |
| `purge_mob_spawns` | 关 | 本模组维度只生成本模组生物 |
| `mimic_fire` | 开 | 恶魔动物使用不蔓延的拟态火 |
| `armor_potion_effects` | 开 | 护甲套装赋予或清除药水效果 |
| `night_vision_everywhere` | 开 | 镀层珊瑚头盔在所有维度提供夜视 |
| `darkness` | 开 | 黑暗之地的失明效果 |
| `no_potion_clouds` | 关 | 瘟疫致死时不产生药水云 |
| `portal_spawns_near_player` | 开 | 传送门只在玩家附近放出生物 |
| `vanilla_handling` | 开 | 钥匙与仪式支持下界和末地（重启） |
| `show_boss_dialogs` | 开 | 首领台词 |
| `sync_data_on_book_opening` | 开 | 打开死灵之书时同步知识 |
| `knowledge_sync_delay` | 60（20–400） | 切换维度后同步知识的延迟 |
| `loot_table_content` | 开 | 向原版战利品箱加入物品 |

## 维度 `dimensions`

| 键 | 默认 | 作用 |
| --- | --- | --- |
| `keep_loaded1` 至 `keep_loaded4` | 关 | 依次让深渊荒原、恐惧之地、奥穆索、黑暗领域保持加载 |
| `portal_cooldown` | 200（10–300） | 玩家传送后的冷却 |
| `start_dimension` | `minecraft:overworld` | 通往深渊荒原的起点维度 |

## 生物 `mobs`

| 键 | 默认 | 作用 |
| --- | --- | --- |
| `evil_animal_spawn_weight` | 15（0–100） | 邪恶动物权重 |
| `demon_animal_spawn_weight` | 15（0–100） | 恶魔动物在下界的权重 |
| `dark_offspring_spawn_weight` | 5（0–50） | 黑暗幼崽权重 |
| `evil_animal_new_moon_spawning` | 开 | 邪恶动物只在新月之夜生成 |
| `demon_animals_spawn_on_death` | 开 | 邪恶动物死亡时变成恶魔动物 |
| `demon_animal_fire` | 关 | 恶魔动物着火并点燃地面 |
| `depths_ghoul_biome_dict_spawn` | 开 | 深渊食尸鬼按群系标签生成 |
| `abyssal_zombie_biome_dict_spawn` | 开 | 深渊僵尸按群系标签生成 |
| `anti_players_pickup_loot` | 开 | 反物质玩家拾取装备 |
| `dread_spawn_spawn_limit` | 20（0–50） | 恐惧孳生体上限，查伽洛斯使用一半 |
| `greater_dread_spawn_spawn_limit` | 10（0–50） | 大型恐惧孳生体上限，查伽洛斯使用一半 |
| `jzahar_healing_pace`、`chagaroth_healing_pace`、`sacthoth_healing_pace` | 200（20–1200） | 首领恢复间隔 |
| `jzahar_healing_amount`、`chagaroth_healing_amount`、`sacthoth_healing_amount` | 1（0–100） | 首领每次恢复量，0 为不恢复 |

## 食尸鬼 `ghoul`

| 键 | 默认 | 作用 |
| --- | --- | --- |
| `ghouls_burn` | 关 | 食尸鬼与深渊食尸鬼在阳光下燃烧 |
| `tombstone_max_spawn` | 5（1–10） | 墓碑停止生成的附近食尸鬼数量 |
| `tombstone_cooldown` | 200（40–1200） | 墓碑生成间隔 |
| `tombstone_ghoul_distance` | 15（5–48） | 墓碑统计附近食尸鬼的范围 |

## 修格斯 `shoggoth`

| 键 | 默认 | 作用 |
| --- | --- | --- |
| `shoggoth_ooze` | 开 | 移动时留下软泥 |
| `ooze_expire` | 开 | 软泥在光照下消退 |
| `consume_items` | 关 | 吞食掉落物 |
| `shields_block_acid` | 开 | 盾牌抵挡酸液 |
| `acid_resistance_hardness` | 3.0（2.1–51） | 不被酸液腐蚀的最低硬度 |
| `acid_spit_frequency` | 120（0–300） | 酸液间隔，0 为关闭 |
| `monolith_building_cooldown` | 1500（0–2400） | 建造巨石柱的间隔，0 为关闭 |
| `shoggoth_glowing_eyes` | 开 | 眼睛发光 |
| `biomass_player_distance` | 16（5–48） | 生物质的触发范围 |
| `biomass_max_spawn` | 6（1–10） | 生物质停止生成的附近修格斯数量 |
| `biomass_cooldown` | 400（40–1200） | 生物质生成间隔 |
| `biomass_shoggoth_distance` | 32（5–48） | 生物质统计附近修格斯的范围 |

## 仪式 `rituals`

| 键 | 默认 | 作用 |
| --- | --- | --- |
| `corruption_ritual_range`、`cleansing_ritual_range`、`purging_ritual_range`、`curing_ritual_range`、`infesting_ritual_range` | 32（3–100） | 腐化、净化、清除、治愈、侵染仪式的影响范围，单位为区块 |
| `enchantment_max_level` | 10（1–100） | 批量附魔仪式合并后的等级上限 |
| `enchant_books` | 开 | 批量附魔仪式可以附魔书 |
| `enchant_merged_books` | 开 | 允许使用铁砧合并过的附魔书 |

## 法术 `spells`

每个法术一个开关，默认全部开启，键名为法术 ID 加 `_spell`：`entropy`、`life_drain`、`mining`、`grasp_of_cthulhu`、`invisibility`、`detachment`、`steal_vigor`、`sirens_song`、`undeath_to_dust`、`ooze_removal`、`teleport_hostile`、`floating`、`teleport_home`、`compass`。

## 世界生成 `worldgen`

| 键 | 默认 | 作用 |
| --- | --- | --- |
| `darklands_region_weight` | 1（1–20） | 黑暗之地在主世界的权重（重启） |
| `use_amplified_world_type` | 关 | 深渊荒原、恐惧之地和黑暗领域使用放大地形 |
| `generate_darklands_structures`、`generate_shoggoth_lairs`、`generate_graveyards`、`generate_abyssal_wasteland_ruins`、`generate_omothol_structures` | 开 | 各类结构的开关。扎哈尔神殿和查伽洛斯巢穴属于主线，不能关闭 |
| `generate_abyssal_wasteland_pillars`、`generate_dreadlands_stalagmite`、`generate_antimatter_lake`、`generate_coralium_lake` | 开 | 地物开关 |
| `generate_statues_in_lairs` | 开 | 修格斯巢穴中出现可工作的神像 |
| `generate_<矿石>_ore` | 开 | 每种矿石一个开关，矿石名去掉 `_ore` 后缀，例如 `generate_abyssal_tin_ore` |
| `shoggoth_lair_spawn_rate` | 35（0–1000） | 沼泽中巢穴的平均区块数，0 为关闭 |
| `shoggoth_lair_spawn_rate_rivers` | 30（0–1000） | 河流中巢穴的平均区块数，0 为关闭 |
| `shoggoth_lair_generation_distance` | 100（40–1000） | 巢穴最小间隔，单位为格 |
| `dark_shrine_spawn_rate` | 10（0–100） | 主世界黑暗神龛的频率，越大越少，0 为关闭 |
| `dark_ritual_grounds_spawn_rate` | 10（0–100） | 主世界仪式场的频率，越大越少，0 为关闭 |
| `graveyard_generation_distance` | 150（40–1000） | 主世界墓地最小间隔，单位为格 |
| `graveyard_generation_chance` | 50（0–1000） | 主世界墓地的频率，越大越少，0 为关闭 |

## 极端设置 `silly_settings`

| 键 | 默认 | 作用 |
| --- | --- | --- |
| `break_logic` | 关 | 液态珊瑚无视流动规律 |
| `nuclear_antimatter_explosions` | 关 | 反物质湮灭变成大爆炸 |
| `antimatter_explosion_size` | 80（40–200） | 上述爆炸的强度 |
| `odb_explosion_size` | 160（80–800） | 湮灭死亡炸弹的强度 |
| `jzahar_breaks_fourth_wall` | 开 | 扎哈尔与创造模式玩家对话 |

## 减负设置 `wet_noodle`

默认全部关闭，开启后去掉对应的危险内容。

| 键 | 去掉的内容 |
| --- | --- |
| `no_dreadlands_spread` | 恐惧瘟疫把地形变成恐惧之地。查伽洛斯不受影响 |
| `no_acid_breaking_blocks` | 酸液破坏方块 |
| `no_spectral_dragons` | 龙族仆从自然生成 |
| `no_projectile_damage_immunity` | 修格斯免疫投射物 |
| `no_disruptions` | 异变 |
| `no_black_holes` | 扎哈尔的黑洞 |
| `no_odb_explosions` | 湮灭死亡炸弹及其核心爆炸 |

## 其他

| 键 | 默认 | 作用 |
| --- | --- | --- |
| `modules.spirit_items` | 开 | 灵魂物品传输。关闭后物品仍在，传输停止 |
| `mod_compat.hcdarkness_aw`、`_dl`、`_omt`、`_dr` | 开 | 安装 Hardcore Darkness 时，对应维度更暗 |

## 列表 `complex`

| 键 | 默认 | 格式与作用 |
| --- | --- | --- |
| `start_dimension_colors` | 255, 255, 255 | 起点维度来自其他模组时，返回该维度的传送门颜色 |
| `coralium_ore_generation` | 12, 8, 40 | 珊瑚矿石的次数、矿脉大小、最大高度 |
| `dimension_book_type_mappings` | 空 | `维度;书阶;名称`，设定其他维度的仪式书阶 |
| `demon_animal_transformations` | 空 | `实体;类型;概率`，其他动物死亡时变成恶魔动物 |
| `interdimensional_cage_blacklist` | 空 | 不能装入跨维度笼的实体 |
| `item_transport_blacklist` | 空 | 不参与灵魂传输的方块实体 |
| `mob_item_pickup_blacklist` | 腐肉、骨头、反物质食尸鬼肉、珊瑚疫染腐肉、反物质疫染腐肉 | 本模组生物不拾取的物品 |
| `coralium_plague_immunity`、`dread_plague_immunity` | 空 | 免疫瘟疫的实体 |
| `coralium_plague_carriers`、`dread_plague_carriers` | 空 | 传播瘟疫的实体 |
| `black_hole_dimension_blacklist` | 空 | 黑洞不会送往的维度 |
| `ore_generation_dimension_blacklist` | 空 | 不生成矿石的维度 |
| `structure_generation_dimension_blacklist` | 空 | 不生成结构的维度 |
