# KubeJS 6 · Forge 1.20.1

以下示例在 KubeJS 2001.6.5-build.26 上验证。把配方放入 `kubejs/server_scripts/ncd.js`，用 `/reload` 重载。示例使用独立 ID，会额外添加四条配方。

```js
ServerEvents.recipes(event => {
  const ncd = event.recipes.northeast_china_delight
  ncd.vat(['minecraft:apple'], 600).result_item('minecraft:golden_apple').seal('cloth').id('kubejs:demo_vat')
  ncd.big_pot_cooking('minecraft:mushroom_stew', ['minecraft:brown_mushroom'], 200)
    .input_fluid({tag: 'minecraft:water', amount: 250}).container('minecraft:bowl').experience(1.5).id('kubejs:demo_pot')
  ncd.grill('minecraft:cooked_beef', 'minecraft:beef', 120, ['northeast_china_delight:cumin', 'northeast_china_delight:salt'], true).id('kubejs:demo_grill')
  ncd.pounding('minecraft:beetroot', 4).result_fluid({fluid: 'minecraft:water', amount: 50}).id('kubejs:demo_pound')
})
```

- 大缸的 `ingredients` 为 1–4 项，`ferment_time` 为正整数 tick。可选 `seal` 默认为 `any`，还可用 `stone`、`cloth`、`none` 或 `#命名空间:方块标签`。
- 大铁锅依次传入 `result`、`ingredients`（1–6 项）、`cook_time`。可选 `container` 是盛取成品时消耗的容器，可选 `experience` 为非负浮点数（默认 `0`），在玩家取出成品或破坏铁锅时结算经验球。
- 烧烤依次传入 `result`、`base`、`cook_time`。可省略 `seasonings`（0–64 项）、`ordered`（默认 `false`）、`mount`（`skewer` / `clamp` / `any`，默认 `clamp`）、`allow_seasoning`（默认 `true`）和 `cook_visual`（`crossfade` / `tint`，省略时 `skewer` 默认 `crossfade`，其余默认 `tint`）。两种烹饪时间均为正整数 tick。
- 木臼传入 `ingredient` 和正整数 `hits`。木臼与大缸至少设置 `result_item`、`result_fluid` 之一，可同时设置两者。
- 除烧烤外均可设 `input_fluid`。使用 `fluid` 或 `tag` 二选一，流体标签不写 #。输出流体只用 `fluid`。所有 `amount` 为正整数 mB。

## Forge 事件

将以下代码放入 `kubejs/startup_scripts/ncd.js`，重启游戏或服务端。

```js
ForgeEvents.onEvent(NcdGrillCookEvent, event => console.info('NCD grill ' + event.getRecipeId()))
```

设备完成事件还有 `NcdVatFermentEvent`、`NcdBigPotCookEvent`、`NcdMortarPoundEvent`，共同基类为 `NcdStationEvent`。菜肴效果事件为 `NcdDishEffectApplyEvent`。脚本可直接使用 `NcdTags`、`VatSealRegistry`、`FluidItemResolverRegistry`、`SeasoningFluidRegistry`。全局注册操作放在启动脚本中，避免重复注册。
