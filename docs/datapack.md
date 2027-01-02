# 东北乐事 5.0 配方指南（Forge 1.20.1）

将配方写入 `data/<命名空间>/recipes/<路径>.json`，用 `/reload` 加载。同一资源路径可以覆盖默认配方。四种设备直接读取根对象的字段，KubeJS 可以将同一个对象传给 `event.custom(...)`。旧版设备的 `config` 嵌套结构需要迁移。

- 每个食材位置消耗一件物品。使用 `{"item":"minecraft:wheat"}`、`{"tag":"forge:crops/wheat"}` 或二者组成的任选数组。需要多件时重复填写。
- 时间用正整数游戏刻，20 刻约为 1 秒。物品产物使用标准物品栈，支持 `item`、`count` 和 `nbt`。
- `input_fluid` 可省略，此时配方要求空罐。填写时提供 `fluid` 或 `tag`，再指定正整数 `amount`（mB）。只消耗指定用量。若配方也产出流体，投入量应正好匹配，以便腾空同一个液罐。
- 大缸和木臼可同时产出 `result_item` 与 `result_fluid`，至少填写一项。成品流体必须指定具体的 `fluid` 和 `amount`。
- 大缸和大铁锅容量均为 4000 mB，木臼为 1000 mB。调料瓶为 250 mB，小罐为 50 mB。工作台用一瓶和五个空罐分装，反向合成用五罐和一个玻璃瓶，原容器会返还。

## 大缸

`ingredients` 接受 1 到 4 个无序食材。封口取决于大缸上方的方块。`seal` 支持 `stone`（压缸石）、`cloth`（布盖）、`any`（默认，任意有效盖）、`none`（空气）或形如 `#minecraft:wool_carpets` 的方块标签。普通封口和布盖标签分别为 `northeast_china_delight:vat_seals`、`northeast_china_delight:cloth_seals`。移走所需盖子会中断发酵，发酵完成后要取完固体和液体才能重新投料。

```json
{
  "type": "northeast_china_delight:vat",
  "ingredients": [
    {
      "item": "northeast_china_delight:napa_cabbage"
    },
    {
      "tag": "forge:foods/seasonings/salt"
    }
  ],
  "seal": "stone",
  "ferment_time": 1200,
  "input_fluid": {
    "fluid": "minecraft:water",
    "amount": 1000
  },
  "result_fluid": {
    "fluid": "northeast_china_delight:sour_water",
    "amount": 1000
  },
  "result_item": {
    "item": "northeast_china_delight:sour_cabbage"
  }
}
```

## 大铁锅

独立大灶占地 2×2。右键安装大铁锅，投放固体燃料，投入 1 到 6 份食材并倒入配方要求的液体。若调料瓶或罐列在食材中，先加水再放调料。点燃且盖上木锅盖时开始炖煮。空手右键取下锅盖，按 `container` 每份盛出，省略时空手取出。可选 `experience` 为非负浮点数（默认 `0`），在玩家从成品槽取出或破坏铁锅时掉落经验球。

```json
{
  "type": "northeast_china_delight:big_pot_cooking",
  "ingredients": [
    {
      "tag": "forge:crops/rice"
    },
    {
      "tag": "forge:crops/rice"
    },
    {
      "tag": "forge:crops/rice"
    },
    {
      "tag": "forge:crops/rice"
    }
  ],
  "input_fluid": {
    "fluid": "minecraft:water",
    "amount": 1000
  },
  "cook_time": 300,
  "experience": 1.5,
  "result": {
    "item": "northeast_china_delight:steamed_rice",
    "count": 1
  },
  "container": {
    "item": "northeast_china_delight:large_basin"
  }
}
```

## 烧烤炉

无燃料常热长条烧烤炉，并排摆放自动无缝拼接（`SINGLE / LEFT / MIDDLE / RIGHT`）。沿长轴分为 4 个烤位：直架烤串占 1 位，**烤网夹（`northeast_china_delight:grill_clamp`）**占相邻 2 位并可在取食后留炉复用（空夹潜行右键收回）。

每份食材正反两面独立计时（各占总时长一半），允许随时提前翻面且不丢进度；一面烤满后宽容暂停不烤糊。空手右键或红石上升沿可**整格一键翻面**（已熟烤位优先取食）。空手潜行右键取回未完成食材（已用必选原料不返还）。

配方通过 `mount` 指定摆放方式：`skewer`（仅直架）、`clamp`（仅烤网夹，默认）、`any`（两者皆可）。`cook_visual` 为可选熟度视觉过渡模式：`crossfade`（半透明交叉溶解浮现成品）或 `tint`（单次绘制暖焦顶点着色）；省略时 `skewer` 默认 `crossfade`，`clamp` / `any` 及原版营火兜底默认 `tint`。`allow_seasoning` 默认为 `true`，允许自由撒调料拿 NBT 增益。`ordered` 默认为 `false`，设为 `true` 后必须按 `seasonings` 顺序添加必选原料。可选 `experience` 为非负浮点数（默认 `0`），在玩家取出成品或破坏烤炉时掉落经验球。未匹配自定义配方且放在烤网夹上时，回退使用原版营火配方（耗时缩短为原时长的 2/3，如 600t → 400t）。

```json
{
  "type": "northeast_china_delight:grill",
  "base": {
    "item": "northeast_china_delight:cold_noodle_sheet"
  },
  "mount": "clamp",
  "cook_visual": "tint",
  "seasonings": [
    {
      "tag": "forge:eggs"
    },
    [
      {
        "tag": "forge:foods/seasonings/chili_sauce"
      },
      {
        "item": "farmersdelight:tomato_sauce"
      }
    ],
    {
      "tag": "forge:sugar"
    },
    {
      "tag": "forge:foods/seasonings/vinegar"
    }
  ],
  "ordered": true,
  "allow_seasoning": true,
  "cook_time": 600,
  "experience": 1.0,
  "result": {
    "item": "northeast_china_delight:grilled_cold_noodles",
    "count": 1
  }
}
```

### 烧烤自由调料（`grill_seasonings`）

自由调料定义位于 `data/<命名空间>/grill_seasonings/*.json`，可在烤制时整格右键撒料（每次消耗 1 份，最多叠加 3 种并按字典序规范化存入 `ItemStack` 的 `ncd_seasonings` NBT，通过 `IForgeItemStack#getFoodProperties` 增量合并饱食度、饱和度与药水效果）：

```json
{
  "ingredient": {
    "item": "northeast_china_delight:chili_powder"
  },
  "color": "#C83C28",
  "nutrition": 1,
  "saturation": 0.2,
  "effects": [
    {
      "id": "northeast_china_delight:warmth",
      "duration": 200,
      "amplifier": 0,
      "chance": 1.0
    }
  ],
  "translation_key": "seasoning.northeast_china_delight.chili_powder"
}
```

## 木臼

右键投入一件 `ingredient`，加好所需液体。用木槌右键敲击 `hits` 次，空手取物或用容器舀取液体。

```json
{
  "type": "northeast_china_delight:pounding",
  "ingredient": {
    "tag": "forge:crops/soybean"
  },
  "input_fluid": {
    "tag": "minecraft:water",
    "amount": 1000
  },
  "hits": 4,
  "result_fluid": {
    "fluid": "northeast_china_delight:soy_milk",
    "amount": 250
  }
}
```

## 批量风干

机械动力鼓风机继续使用独立的 `drying` 配方。原料支持物品、标签和任选数组。按每份原料生成 1 到 2 种产物并自动分堆，时长由鼓风机配置决定。可将相同 ID 的配方覆盖为 `{"type":"northeast_china_delight:drying","config":{"disabled":true}}` 来禁用。

```json
{
    "type": "northeast_china_delight:drying",
    "config": {
        "priority": 0,
        "input": {
            "tag": "forge:foods/soy_milk"
        },
        "results": [
            {
                "item": "northeast_china_delight:dried_tofu",
                "count": 2
            },
            {
                "item": "minecraft:bowl",
                "count": 1
            }
        ]
    }
}
```

## 菜肴效果

物品标签位于 `data/northeast_china_delight/tags/items/dishes/`。例如，想让蘑菇煲提供暖身，可在数据包的 `warmth.json` 中加入以下内容，然后执行 `/reload`。

```json
{
  "replace": false,
  "values": ["minecraft:mushroom_stew"]
}
```

| 标签文件名（省略 .json） | 用途 |
| --- | --- |
| `greasy`、`balanced`、`refreshing` | 分别为油腻、均衡、爽口。同一物品建议只选一种，冲突时按左列顺序生效。 |
| `warmth`、`nourishing` | 独立附加暖身、养生，可叠加在口味上。 |
| `duration_10` 至 `duration_80` | 每档增加 10 秒，控制口味和暖身时长。未指定时默认 30 秒，多个档位取最短。 |
| `feast` | 将油腻或均衡的碗装份提升为生命提升 II，附带急迫，时长优先设为 90 秒。 |
| `brief_warmth`、`slowing` | 分别将暖身缩短至 10 秒，或为油腻菜附加缓慢。 |
| `regeneration`、`long_regeneration` | 分别附加 5 秒、10 秒生命恢复。 |

默认分组由 `src/main/datagen/dishes.json` 生成。修改 Java 默认值时查看 `DishEffectSettings`，等级从 0 开始，时长和冷却以游戏刻为单位。冷却默认为 0，允许重复进食刷新效果。Forge 监听器可在 `DishEffectApplyEvent` 中替换、添加或移除 `getEffects()` 的元素。取消事件会跳过整份菜的效果结算，仍然消耗食物并恢复饥饿值。
