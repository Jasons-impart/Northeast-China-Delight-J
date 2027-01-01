# 阶段 4 联动与回归记录

适用分支 `refactor/v5-architecture`，Minecraft 1.20.1、Forge 47.1.33。架构阶段沿用项目中的 `mod_version=4.2.1`。本次没有改动 `CHANGELOG.md`。

## 变更及核查表

| 模块 | 变更和行为 | 验证范围 |
| --- | --- | --- |
| 入口 | 原 `compat` 下四组联动和 `OptionalMods` 迁入 `integration`。核心入口和测试更新引用。Create 的风干、动力臂、村庄包及 JEI 风干页通过 `OptionalMods.create()` 启用。 | 发布包无旧兼容包。核心类未直接链接五个可选模组的外部类。 |
| KubeJS | `NortheastKubeJSPlugin` 注册 `vat`、`big_pot_cooking`、`grill`、`pounding`。绑定标签、两套注册表和六个事件类。模板声明可选依赖。构建把 `META-INF/kubejs.plugins.txt` 同一份内容复制到 KubeJS 2001 实际查找的根目录。 | 无 KubeJS 时用资源路径验证类文件。在独立环境中运行[四个配方及启动脚本](kubejs.md)，新增 4 条、失败 0 条，收到烧烤完成事件。 |
| JEI | 五个分类共用 `AbstractModRecipeCategory` 的槽位和 `createRecipeExtras`。大缸、大锅、木臼共用批次布局。烧烤独立显示基础、时间、成品、顺序和可滚动的调料槽，有序调料悬停显示步号。保留风扇动画。 | 单一 `@JeiPlugin`。编译版本 15.20.0.106，发布包 3 处 `addFluidStack` 返回描述符均为 `IIngredientAcceptor`。画面待实测。 |
| Jade | 大缸显示状态、封口、流体与物品。大锅从四格定位控制器并显示火力、食材、流体和炖煮状态。四烤位按 `IGrillRecipe.acceptsPrefix` 判断下一步和顺序，兼容营火配方。保留木耳成长条。更新中英文语言源和生成资源。 | 单一 `@WailaPlugin`。只读客户端方块和实体快照。收到新快照或重载配方时刷新烤位提示缓存。GameTest 检查步骤同步、完成清空和计时期间更新标签不变。 |
| Create | 14 种流体 × 两种容器，玻璃瓶 250 mB、小罐 50 mB。动力臂可投大缸、从任一灶格投锅、向空烤位投入基础食材并取成品。压水井通过 Forge 流体能力供水。村庄包设为非强制、底部优先级。 | 实测 Forge 模拟和执行、Create 堆叠输入注液与倾倒、动力臂和风干。压水井向储罐注入 1000 mB，拒绝注入的分液池保持为空。 |
| ALI | 七个 GLM 直接读取 `IModLootInfoProvider`。六个提供掉落表，一个提供箱子过滤规则。过滤与实际掉落使用同一谓词。职业 ID、五级候选交易及每级显示数来自职业注册和交易表。 | 单一 `@AliEntrypoint`，独立环境日志确认 `AliGlmPlugin` 注册。验证权重、数量、概率范围、熏制替换、过滤规则和五级交易。猪副产物显示基础单次概率，钓鱼合并水域时显示各物品的最大权重占比。 |

## 离线回归

所有运行使用项目内的 Gradle 缓存和临时目录。默认运行复用 `build/audit-init.gradle` 与 `.tmp-codex/p2.gradle`。测试日志留在 `.tmp-codex/`，供本次验收使用。

| 检查 | 结果 | 日志 |
| --- | --- | --- |
| `runData --offline` | 通过 | `p4-runData.log` |
| `build --offline` | 通过，已执行 `reobfJar` 及两处复制 | `p4-build.log` |
| `runGameTestServer --offline` | 97/97 | `p4-runGameTestServer.log` |
| 移除 Create、JEI、Jade，未加载 KubeJS 和 ALI | 91/91，6 项 Create 专属测试未注册 | `p4-minimal-final.log` |
| 默认环境另加 KubeJS、Rhino、Architectury | 97/97 | `p4-kube-final.log` |
| 再加载 ACI 与开发映射版 ALI | 97/97 | `p4-all-final.log` |

ALI 2.4.0 原包的注入目标使用 SRG 名 `m_129861_`，缺少 refmap 声明，直接在本项目的命名开发环境加载时启动失败。额外测试仅在 `.tmp-codex` 的 ALI 副本中声明映射，让开发工具使用已有的 `intermediateToNamed.srg`，没有修改缓存原包或东北乐事发布物。正式客户端仍需用原版 ALI 验证。离线启动中的外部更新检查和认证公钥请求未成功，不影响本地测试完成。

## 发布核验

- `build/libs/northeast_china_delight-4.2.1+1.20.1.jar` 及 `lib/`、`libs/` 同名副本逐字节一致。SHA-256 为 `A18E384CB3D0AE789401EE99964F9335B30156D1ECB839A7A14DB56B140ED396`。
- 按 `keep-assets.txt` 与 `phase1-assets.sha256` 对照，工作区和三份发布 JAR 各 325/325 匹配。两处 KubeJS 元数据一致，入口类存在。
- 发布 JAR 无 Mixin、MixinExtras、refmap、嵌套 JAR、GameTest 或旧兼容包。此检查针对东北乐事自身，外部模组有各自的运行依赖。
- 源码与字节码检查未发现自定义网络包、全服高频遍历、每秒全量 NBT 广播、原始 JSON 网络透传、ALI 反射或独立概率表。设备用原版方块实体更新，内容变化时比较上次快照，燃烧和加工计数不进入更新标签。
- `git diff --check` 与暂存区检查通过。

## 客户端实测清单

下列项目尚未在图形客户端操作。建议用 Forge 1.20.1、农夫乐事和本次发布包建测试世界，按项目添加可选模组。

- [ ] 仅必需模组启动并进世界。放置四种设备，退出重进，确认没有缺类和丢物品。
- [ ] 仅加 JEI 15.20.0.106，确认四个分类可检索且没有风干页。核对流体标签、盛取容器、封口和敲击次数，检查日志无 `NoSuchMethodError`。
- [ ] JEI 检查无调料、有序、无序和超过 16 步的烧烤配方。滚动调料时基础食材和成品保持可见，步号和时间正确。
- [ ] 加入 Jade。分别查看敞口、封口、发酵、完成的大缸，核对流体 mB。对准大灶四格，确认显示同一锅的燃料、食材、炖煮和出锅状态。
- [ ] 四烤位并行放置有序、无序、营火回退和待加料食材。验证错误加料不推进、正确加料更新下一步、完成后清空提示。重载配方并检查木耳生长条。
- [ ] 加入 Create 6.0.8。检查风干页与动画、注液器和分液池的瓶罐回收、压水井向储罐供水和分液池拒绝注水。测试动力臂对四个灶格投料，盖锅后拒收。烧烤炉由玩家点火、加调料，动力臂只能取走成品。
- [ ] 使用同路径用户结构包覆盖副食店，检查内置包可以关闭，用户结构优先。
- [ ] 加入 ALI 2.4.0 和 ACI 1.4.0 原包。检查七类掉落修改、禁用箱子物品、五级副食商交易，核对重新加载后的界面。
- [ ] 按 [KubeJS 示例](kubejs.md) 重启并重载。检查四条配方在 JEI 可见，监听事件触发。双客户端观察同一设备，确认加料、熄火和完成状态一致。
