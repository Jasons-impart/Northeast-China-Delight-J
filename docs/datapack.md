# 数据包配方指南

> 路径与标签差异提示：
> - **Minecraft 1.21.1（NeoForge）**：配方目录为 `data/<命名空间>/recipe/`，通用标签命名空间为 `c:`。
> - **Minecraft 1.20.1（Forge）**：配方目录为 `data/<命名空间>/recipes/`，通用标签命名空间为 `forge:`。

## 大缸配方数据包

大缸配方 ID 取资源路径，例如 `northeast_china_delight:vat/bean_sprouts`。把文件放在数据包内同一路径即可覆盖：1.21.1 为 `data/northeast_china_delight/recipe/vat/bean_sprouts.json`，1.20.1 为 `data/northeast_china_delight/recipes/vat/bean_sprouts.json`。若要禁用，只需覆盖为：

```json
{"type":"northeast_china_delight:vat","config":{"disabled":true}}
```

修改现有配方时复制模组自带的 JSON 再编辑 `config`；本模组默认有 14 条大缸配方。1.20.1 数据包中的通用标签使用 `forge:`，1.21.1 使用 `c:`。

下面以豆芽为例展示完整格式（工序动词直接写文字，其他规则与默认配方一致）：

```json
{
  "type": "northeast_china_delight:vat",
  "config": {
    "kind": "BEAN_SPROUTS",
    "verb": "发芽",
    "priority": 20,
    "seal": "CLOTH",
    "seconds": 30,
    "liquid": {
      "water_min": 1,
      "water_max": 1,
      "water_after": "CLEAR"
    },
    "slots": [
      {
        "ingredient": {"matcher": "soybean"},
        "fate": "CONVERT",
        "bounds": {"type": "between", "min": 1, "max": 2},
        "result": "northeast_china_delight:bean_sprouts"
      }
    ],
    "biome_seconds": {"COLD": 1.5, "HOT": 0.75}
  }
}
```

`config` 中的主要字段：

| 字段 | 含义 |
| --- | --- |
| `kind` | 历史遗留的枚举，只能填已有的名字（`BEAN_SPROUTS`、`PICKLE`、`KVASS` 等），填别的会加载失败。它现在只是个标记，不决定产物；新配方借用任意一个即可。副作用是旧存档里只记了 kind 的缸，会被同 kind 里优先级最高的配方认领 |
| `verb` | 可选工序动词，用于右键进度、Jade 和 JEI；未填写时按 `kind` 使用默认动词。只是一个词，真正显示的整句由下面的句式字段决定 |
| `priority` | 可选匹配优先级，默认 `0`，越大越优先 |
| `seal` | 封口要求：`NONE`、`PRESS`、`CLOTH` 或 `CARPET`；示例的 `CLOTH` 使用 `farmersdelight:canvas_rug` |
| `seconds` | 基础加工时长，单位为秒 |
| `liquid` | 清水要求、产物液体与装瓶。`water_min`、`water_max` 是 `0–3` 层水位，每层 `1000 mB`；`water_after=CLEAR` 表示完成后清掉原来的清水。`product` 写流体 ID（如 `create:tea`），`product_mb` 是总量，上限 `3000 mB`；`product_per_layer=true` 时按水位层数倍增。旧数据包里不带冒号的枚举名（`PASTE`、`SOY_SAUCE` 等）仍可解析 |
| `slots` | 1–12 个投料条目；`ingredient` 支持 `item`、`tag`、内置 `matcher` 或任选数组；示例的 `bounds` 允许 1–2 份大豆，`CONVERT` 将每份原料转为 `result` 指定的豆芽 |
| `biome_seconds` | 可选群系时长倍率；示例在冷群系乘 `1.5`，热群系乘 `0.75`，未指定的气候类型乘 `1` |
| `display_models` | 可选的展示模型列表，决定缸里的东西画成哪个方块模型，见下文 |

`verb` 还支持 `{"text":"催芽"}` 或 `{"translate":"example.process.sprouting"}`；翻译键需在客户端语言资源中定义，直接写文字则不需要额外资源。默认的显示句式是中文语序（「腌制中 50%」），别的语言会拼不对，所以每处显示都可以换整句的翻译键，不写就用默认的：

| 字段 | 显示位置 | 占位符 |
| --- | --- | --- |
| `progress` | Jade 进度条，进行中 | 动词、百分比 |
| `done` | Jade 进度条，完成 | 动词 |
| `time` | JEI 的时长 | 动词、时长 |
| `hint.long` / `hint.short` | 游戏内动作条，剩余超过 / 不到一分钟 | 动词、百分比、分、秒 / 动词、百分比、秒 |

装瓶写在 `liquid.serving_container` 和 `liquid.serving_item`，两个必须成对出现：拿着前者右键，每份扣 `250 mB`，得到后者。例如 `"serving_container": "minecraft:bucket"` 配 `"serving_item": "minecraft:lava_bucket"`。都不写时按流体给默认装法：大酱用碗，酱油、醋、白醋、鱼露、虾酱、格瓦斯、酸引水用玻璃瓶，其余流体没有默认容器，只能用泵抽走。

固体处理：`KEEP` 和 `CONVERT` 的成品完成后留在缸里，空手逐份取出；`ABSORB` 和 `CONSUME` 在发酵完成时就消耗掉，`ABSORB` 可以写 `refund` 返还一个容器（辣椒酱还一个碗），没有 `refund` 的直接消失。复杂数量规则请以对应的内置配方为基础修改，不要仅修改 `kind` 来决定产物。

完成后先移除封口物。固液混合配方可分别取货，取走固体不会清掉剩余液体。JEI 会显示取货方式及对应容器，容器不算加工原料。

缸里的东西按 `display_models` 画成实体模型，例如 `[{"ingredient": {"item": "northeast_china_delight:napa_cabbage"}, "model": "northeast_china_delight:block/vat/napa_cabbage"}]`。按顺序取第一个匹配的条目；`ingredient` 写法与投料条目相同（物品、标签、`matcher` 或任选数组），原料和产物都可以写，加工完成后缸里显示的是产物。模型属于客户端资源，放在资源包的 `assets/<命名空间>/models/block/` 下会被自动加载；按方块像素的原尺寸建模，以 `(8, 0, 8)` 为底面中心，一件大约占 6×4.5 像素（缸里半层的一个位置），面上写 `"tintindex": 0` 会被辣酱等调料染色。没有写对应条目、条目引用的物品不存在或模型没有加载时，仍按物品贴图拼成小盒子显示。本模组自带的展示模型在 `northeast_china_delight:block/vat/` 下，可直接引用。

新增配方使用不同文件名或命名空间即可获得新 ID，例如 `data/example/recipe/vat/bean_sprouts.json`（1.20.1 使用 `recipes/`）。配方应作为世界数据包加载，而不是客户端资源包；执行 `/reload` 后重新加载规则并刷新 JEI 页面。

## 烤架配方数据包

烤架使用 `northeast_china_delight:grill` 配方类型，默认四条配方 ID 为 `northeast_china_delight:grill/grilled_chicken_frame`、`grill/grilled_corn`、`grill/grilled_oil_edge`、`grill/grilled_cold_noodles`（后三条同样使用本模组命名空间）。覆盖烤冷面时，1.21.1 文件路径为 `data/northeast_china_delight/recipe/grill/grilled_cold_noodles.json`，1.20.1 为 `data/northeast_china_delight/recipes/grill/grilled_cold_noodles.json`。禁用示例：

```json
{"type":"northeast_china_delight:grill","config":{"disabled":true}}
```

新增配方使用新的文件名或命名空间，例如 1.21.1 的 `data/example/recipe/grill/sweet_carrot.json`：

```json
{
  "type": "northeast_china_delight:grill",
  "config": {
    "priority": 0,
    "input": {"item": "minecraft:carrot"},
    "seasonings": [{"item": "minecraft:sugar"}],
    "result": {"item": "minecraft:golden_carrot", "count": 1},
    "seconds": 20
  }
}
```

`input` 和每个调料条目均支持物品、标签及任选数组；`seasonings` 可省略，最多四份，重复条目代表需要多份。瓶装调料仍需用刷子，每份消耗 10 mB。相同食材按 `priority` 从高到低、再按配方 ID 排序。配方属于服务端数据，应作为世界数据包加载，而不是客户端资源包；执行 `/reload` 后实际烤制和 JEI 都使用更新后的配方，标签候选仍在同一格滚动展示。

调料条目还可以写 `visual`、`color`、`opacity` 三个字段，控制这一份调料抹在食材上的样子。普通物品或标签条目直接写在原对象里；任选数组需要再用 `ingredient` 包一层：

```json
"seasonings": [
  {"tag": "c:foods/seasonings/chili_sauce", "visual": "brush", "color": "#B5321C", "opacity": 0.78},
  {
    "ingredient": [
      {"item": "minecraft:sugar"},
      {"item": "minecraft:honey_bottle"}
    ],
    "visual": "sprinkle",
    "color": "#E8A93A",
    "opacity": 0.55
  }
]
```

| 字段 | 用法 |
| --- | --- |
| `visual` | 可选，取 `sprinkle`（撒料）、`brush`（刷酱）、`egg`（打蛋）、`none`（不显示）或 `auto`（默认）。 |
| `color` | 可选，写成 `"#RRGGBB"`；打蛋不读取颜色。 |
| `opacity` | 可选，必须大于 `0` 且不超过 `1`；越大越稠、越不透明，对撒料、刷酱和打蛋都生效。 |

三个字段都不写时使用 `auto`：调料瓶和 `northeast_china_delight:grill_sauces` 标签里的厚酱显示为刷酱，鸡蛋（1.21.1 为 `c:eggs`，1.20.1 为 `forge:eggs`）显示为打蛋，其余显示为撒料。颜色默认取瓶中液体或酱色，普通撒料用白色；不透明度默认是调料瓶 `0.4`、厚酱和其他刷酱 `0.78`、打蛋 `0.96`、撒料 `1.0`。无论调料添加顺序如何，渲染时都按打蛋在底、刷酱居中、撒料在顶的顺序叠放。

每份架上食材都会保存所绑定的配方 ID；规则重载后重新计时并保留仍适用的调料。已绑定配方被禁用、删除或改成不匹配的食材时停止加工，不会自动切换到另一条配方，原料仍可空手取回。无 ID 的旧烤架存档首次读取时按食材匹配并绑定。

## 批量风干配方数据包

批量风干使用 `northeast_china_delight:drying` 类型，干豆腐配方 ID 为 `northeast_china_delight:drying/dried_tofu`。1.21.1 的路径是 `data/northeast_china_delight/recipe/drying/dried_tofu.json`，1.20.1 使用 `recipes/drying/`。默认规则如下，1.20.1 将 `c:` 标签改为 `forge:`：

```json
{
  "type": "northeast_china_delight:drying",
  "config": {
    "priority": 0,
    "input": {"tag": "c:foods/soy_milk"},
    "results": [
      {"item": "northeast_china_delight:dried_tofu", "count": 2},
      {"item": "minecraft:bowl", "count": 1}
    ]
  }
}
```

支持新 ID 新增、同 ID 覆盖及 `{"type":"northeast_china_delight:drying","config":{"disabled":true}}` 禁用。原料支持物品、标签和任选数组；产物为 1–2 项，按每份原料扩展数量并自动分堆。加工时长仍由机械动力的鼓风机配置决定，不增加独立的配方时长。执行 `/reload` 后新规则用于实际风干，并刷新 1.21.1 与 1.20.1 的 JEI 页面。

## 木臼舂捣配方数据包

木臼使用 `northeast_china_delight:pounding` 配方类型，默认七条配方 ID 为 `northeast_china_delight:pounding/peanut_butter`、`pounding/soybean_oil`、`pounding/corn_oil`、`pounding/red_bean_paste`、`pounding/rice_cake`、`pounding/wet_starch_dough`、`pounding/peanut_cake`。覆盖花生糕时，1.21.1 文件路径为 `data/northeast_china_delight/recipe/pounding/peanut_cake.json`，1.20.1 为 `data/northeast_china_delight/recipes/pounding/peanut_cake.json`。禁用示例：

```json
{"type":"northeast_china_delight:pounding","config":{"disabled":true}}
```

下面以花生糕为例展示完整格式（1.20.1 的数据包里去掉 `minecraft:mace`，通用标签改用 `forge:`）：

```json
{
  "type": "northeast_china_delight:pounding",
  "config": {
    "priority": 0,
    "inputs": [
      {
        "ingredient": {"item": "northeast_china_delight:roasted_peanuts"},
        "count": 1,
        "model": "northeast_china_delight:block/wooden_mortar_peanut_0"
      },
      {
        "ingredient": {"item": "minecraft:honey_bottle"},
        "count": 1,
        "liquid": {"fluid": "create:honey", "texture": "northeast_china_delight:block/honey_still"}
      }
    ],
    "tool": [{"item": "northeast_china_delight:wooden_mallet"}, {"item": "minecraft:mace"}],
    "pound_times": 4,
    "charge_threshold": 0.9,
    "stage_model_mode": "overlay",
    "stage_models": [
      "northeast_china_delight:block/wooden_mortar_peanut_0",
      "northeast_china_delight:block/wooden_mortar_peanut_cake_1",
      "northeast_china_delight:block/wooden_mortar_peanut_cake_2",
      "northeast_china_delight:block/wooden_mortar_peanut_cake_3"
    ],
    "finished_model": "northeast_china_delight:block/wooden_mortar_peanut_cake",
    "transition": "sequential",
    "result": {"item": "northeast_china_delight:peanut_cake", "count": 2}
  }
}
```

`config` 中的主要字段：

| 字段 | 含义 |
| --- | --- |
| `priority` | 可选，默认 `0`。臼里的料同时凑齐几条配方时先选大的，一样大再按配方 ID 排 |
| `inputs` | 投料，每项一种料：`ingredient` 支持物品、标签和任选数组，`count` 是要几份（默认 `1`）；写 `{"water": true}` 代替 `ingredient` 表示一份水（水桶、水盆或一瓶水）；可选的 `return_container`、`model`、`liquid` 见下文。旧的单项写法 `input` 加 `return_container` 仍可用 |
| `tool` | 敲击用的工具，写法同原料；不写默认是木棍。默认配方用木槌，1.21.1 还认重锤 |
| `pound_times` | 敲几下出成品，默认 `2` |
| `charge_threshold` | 挥击蓄力要到多少才算一下，`0`–`1`，默认 `0.9`（攻速 1 的玩家约 0.9 秒蓄满） |
| `stage_models` | 放齐料以后、敲完之前各一步的模型，最多 4 个；第一个是刚放齐的样子，之后每敲一下按 `transition` 换 |
| `stage_model_mode` | `full`（默认，阶段模型是整只木臼）或 `overlay`（阶段模型只有臼里的东西，底下另画一只空木臼） |
| `finished_model` | 可选，成品的样子；不写沿用最后一个阶段模型 |
| `transition` | `sequential` 一步步往下换，`random`（默认）每敲一下随机换一个，`conditional` 预留、目前不换 |
| `result` / `results` / `random_results` | 产物，见下文 |
| `result_container` | 可选，取成品时手里得拿着的容器，每取一次扣一个（如舂植物油要拿玻璃瓶） |
| `result_mb` | 可选，成品按毫升装：产物必须是唯一一项、数量 1 的本模组瓶装调料，并且要写 `result_container`；拿空瓶装出一瓶这么多毫升的，拿没装满的同种瓶子就往里续，`1`–`250` |
| `finished_liquid` | 可选，舂出来是液体时，成品画成一层液面，写法同 `inputs.liquid`；写了它又没写 `finished_model` 时只画液面 |

产物三种写法：`result` 只写一项（`{"item": …, "count": N}`）；`results` 是数组，每项可以写 `count`，或者用 `min_count`、`max_count` 给随机数量，`chance`（`0`–`1`，默认必出）各自掷概率，`byproduct: true` 只是在 JEI 里标成副产物；`random_results` 是随机池，每个池写 `entries`（每项带 `weight`），可选 `id` 和 `chance`（整个池出不出），一个池只出其中一项。成品在最后一下敲完时就掷好，之后重载数据包也不会变。

放料和敲击：拿着料右键往臼里放，只要臼里已有的料加上手里这样东西还有某条配方装得下就能放；几条配方要的份数不同时一次放一个，只有一条用得上时一次放够。放进去以后，配方写的 `return_container` 或这样东西自己剩的容器还给玩家（水桶还空桶、水盆还空大脸盆、一瓶水和蜂蜜瓶还玻璃瓶）。先放哪样都行：臼里的料正好凑齐某条配方时显示它放齐的样子，开舂之前还能接着放、改凑别的配方；第一下敲击时才按臼里全部的料定下是哪条配方，敲过以后不能再放。开舂之前空手右键把臼里的料全退回来；倒进去时还过空容器的（水桶、水盆、蜂蜜瓶这类），要背包里有同样多的空容器才退，退的时候一并收回。手持 `tool` 左键敲击，蓄力够了才算一下，每下扣 1 点耐久，拿着工具敲正在加工的木臼不会把它挖掉。敲满 `pound_times` 下后空手右键取成品（写了 `result_container` 就拿着它）。木槌搁在臼上时不能放料，先空手右键取回木槌。

模型和液面：模型属于客户端资源，放在资源包的 `assets/<命名空间>/models/block/` 下会被自动加载。`inputs.model` 是料还没放齐时、这一样放进去以后画的模型（只在 `overlay` 下画），几样都放了就叠在一起画。`inputs.liquid` 标明这样东西是倒进臼里的液体：从放进去到第一下敲击之前，臼里画一层液面，不用另做模型。液体可以直接写流体 ID，例如 `"liquid": "minecraft:water"`，按这种流体自己的静止贴图和颜色画，水按群系水色、半透明；也可以写成对象 `{"fluid": …, "texture": …, "color": …}`，`texture` 是贴图 ID，`color` 写 `"#RRGGBB"` 或 `"#AARRGGBB"`（不写不染色），两样都写时流体存在就用流体，不存在（没装那个模组）就用贴图。`{"water": true}` 不写 `liquid` 也当水画。本模组自带的内容物模型在 `northeast_china_delight:block/wooden_mortar_*` 下，可直接引用。

新增配方使用不同文件名或命名空间即可获得新 ID。配方应作为世界数据包加载，执行 `/reload` 后新规则生效、JEI 页面跟着刷新。正在加工的木臼按开舂时定下的配方 ID 继续；那条配方被删掉或禁用后就敲不动了，空手右键取回臼里的料。

## 大锅烹饪配方数据包

大锅（2×2 大灶上的铁锅）使用 `northeast_china_delight:big_pot_cooking` 配方类型，默认十条配方 ID 为 `northeast_china_delight:big_pot_cooking/` 下的 `harvest_stew`、`slaughter_feast`、`sauerkraut_seafood_stew`、`sauerkraut_bone_stew`、`ground_pot_chicken`、`ground_pot_ribs`、`pork_vermicelli_stew`、`chicken_mushroom_stew`、`demoli_fish_stew`、`steamed_rice`。覆盖得莫利炖鱼时，1.21.1 文件路径为 `data/northeast_china_delight/recipe/big_pot_cooking/demoli_fish_stew.json`，1.20.1 为 `data/northeast_china_delight/recipes/big_pot_cooking/demoli_fish_stew.json`。禁用示例：

```json
{"type":"northeast_china_delight:big_pot_cooking","config":{"disabled":true}}
```

下面以得莫利炖鱼为例展示完整格式（1.20.1 的数据包里通用标签改用 `forge:`）：

```json
{
  "type": "northeast_china_delight:big_pot_cooking",
  "config": {
    "liquid": {"fluid": "minecraft:water", "amount": {"min": 1000, "max": 2000}},
    "ingredients": [
      {"tag": "c:foods/raw_fish"},
      {"tag": "c:foods/tofu"},
      {"tag": "c:foods/vermicelli"},
      {"tag": "c:crops/napa_cabbage"},
      {"tag": "c:mushrooms"},
      {"tag": "c:foods/raw_pork"}
    ],
    "seasonings": [
      {"tag": "c:foods/seasonings/soy_sauce"},
      {"tag": "c:foods/soy_paste"},
      {"tag": "c:foods/seasonings/cooking_oil"}
    ],
    "container": {"item": "northeast_china_delight:large_basin"},
    "result": {"item": "northeast_china_delight:demoli_fish_stew", "count": 1},
    "cooking_time": 600,
    "lid_speedup": 40,
    "experience": 1.0
  }
}
```

`config` 中的字段：

| 字段 | 含义 |
| --- | --- |
| `liquid` | 可选，锅里要的液体：`fluid` 写流体 ID，或 `"#标签"`；`amount` 是毫升：写数字表示正好这么多，默认 `1000`；写对象表示一个范围，`min` 大于等于、`max` 小于等于、`more_than` 大于、`less_than` 小于，至少写一个，例如 `{"min": 1000, "max": 2000}`。不写 `liquid` 表示锅里不能有液体。目前只能用水桶、水盆往锅里倒水，写别的液体的配方做不出来 |
| `ingredients` | 食材，最多 6 格；每格是原料写法（物品、标签或任选数组），可加 `count`（`1`–`64`，默认 `1`）。同样的东西写成一格加 `count`，不要写成两格 |
| `seasonings` | 调料，最多 3 格，写法同食材；和 `ingredients` 至少要有一样 |
| `container` | 可选，盛菜的容器，每盛一份用掉一个；不写就空手盛 |
| `result` | 煮出来的菜，`count` 是一锅能盛几份 |
| `cooking_time` | 可选，烹饪时间，单位刻，默认 `200`；本模组的配方都写 `600`（30 秒） |
| `lid_speedup` | 可选，盖着锅盖时时间缩短的百分比，`0`–`100`，默认 `40`（时间 × 60%） |
| `experience` | 可选，每盛一份给的经验，默认 `0` |

锅里的做法：在点着的大灶上揭开锅盖操作。水桶、水盆一次倒 1000 mB 水，锅最多装 4000 mB；空桶、空大脸盆一次舀走 1000 mB。写在任意一条配方 `seasonings` 里的东西都算调料，其余算食材；锅里得先有水才能放料。食材最多放「用食材最多的那条配方」那么多个，调料同理。潜行空手右键拿出最后放进去的一个食材；调料拿不出来，把水舀干时调料跟着没。瓶装调料放一次扣一剂，碗装的调料放进去还碗。锅里的料正好凑成一条配方（一样不多一样不少、份数对上、液体的量在范围里）、灶点着、盖上锅盖才开煮；开煮以后锅里的东西就锁住了，不能放料、拿料、倒水、舀水，揭着盖按 `cooking_time` 走，盖着按 `lid_speedup` 缩短。煮好时锅里的液体清空，拿 `container` 右键盛一份，盛满 `result.count` 份为止，每份给 `experience`。锅里有水有食材、但凑不上任何一条配方时，盖上锅盖照样开煮，煮成一锅谜之炖菜。

模型：锅里煮好的那一锅画 `block/big_pot/dish/<成品物品 ID 的路径>`（命名空间同成品物品），放在资源包的 `assets/<命名空间>/models/block/big_pot/dish/` 下会被自动加载，没有就把成品平放在锅里。生食材在锅里用什么模型、各种调料把水染成什么颜色写在代码里：数据包加的食材画成平放的物品，不在那张表里的调料不染色。

新增配方使用不同文件名或命名空间即可获得新 ID。配方应作为世界数据包加载，执行 `/reload` 后新规则生效、JEI 页面跟着刷新。
