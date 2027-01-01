# 自然生成配置说明

在 `config/northeast_china_delight-common.toml` 中，农田与箱子分别有一个开关和一个允许列表：

| 配置项 | 默认值 / 含义 |
| --- | --- |
| `worldgen.village_farm_crops_enabled` | `true`，允许本模组作物在村庄农田生成 |
| `worldgen.village_farm_allowed_crops` | 全部 16 种农田作物的播种物品 ID |
| `chest_loot.enabled` | `true`，允许本模组物品在箱子战利品生成 |
| `chest_loot.allowed_items` | 全部 139 种现有箱子候选的物品 ID |

列表由游戏自动写入完整默认值，可直接删除不希望生成的条目；填写完整注册 ID，例如 `northeast_china_delight:soybean`、`northeast_china_delight:corn_seeds`，不要填写中文名。设为 `[]` 表示不允许生成任何本模组候选，开关设为 `false` 则直接关闭对应生成。

两项配置彼此独立；默认保持原有气候分配及概率。农田只影响新生成的村庄，不影响玩家种植和野外植物；箱子包含村庄、其他结构及东北小院，只限制本模组物品，不影响原版/其他模组物品、钓鱼和实体/方块掉落。修改后重启游戏或服务端；已有作物、已经生成的战利品和玩家库存不会被删除。

允许列表只筛选已有候选，不会自动增加新的作物分配或战利品条目；需要新增候选时仍应编辑数据包。多人游戏以服务端配置为准。

## 脸盆架镜面（仅客户端）

动态倒影默认关闭。要开启，在客户端 JVM 参数中加入 `-Dncd.mirrors=true` 并重启游戏。流畅画质或检测到 Oculus、Iris、OptiFine 时不绘制倒影。关闭倒影不影响洗脸和装水。
