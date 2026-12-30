# Northeast China Delight (1.21.1)

东北乐事（`northeast_china_delight`）是农夫乐事（Farmer's Delight）的附属模组，本分支为 Minecraft 1.21.1（NeoForge 21.1）独立分支。

## Essentials

- Java 21；NeoForge `21.1.250`（兼容 `[21.1.0,21.2)`）；ModDevGradle `2.0.147`；Parchment `2024.11.17`。
- 入口：`src/main/java/com/gunmu/northeast_china_delight/NortheastChinaDelight.java`。
- 版本唯一来源：`gradle.properties` 的 `mod_version`。
- 构建：`./gradlew build`；数据生成：`./gradlew runData`；离线环境统一加 `--offline`。
- 运行客户端/服务端/GameTest：`./gradlew runClient` / `./gradlew runServer` / `./gradlew runGameTestServer`。
- 产物：`build/libs/northeast_china_delight-<mod_version>+1.21.1.jar`（构建后自动复制到 `lib/` 与 `libs/`）。

## Where to work

- 核心内容：`src/main/java/com/gunmu/northeast_china_delight/` 下的 `block/`、`item/`、`crafting/`、`fluid/`、`effect/`、`entity/`、`villager/`、`worldgen/`、`loot/`、`advancement/`、`particle/`、`event/`、`util/`
- 客户端、兼容、Mixin、测试：同级 `client/`、`compat/`、`mixin/`、`gametest/`
- 资源与手写数据：`src/main/resources/`（1.21.1 原生单数目录与 `c:` 标签）；生成资源：`src/generated/resources/`；元数据模板：`src/main/templates/`
- 配置模板与文档：`config-templates/northeast_china_delight-common.toml`、`CHANGELOG.md`、`docs/datapack.md`、`docs/config.md`

稳定约束留在此文件；数据包配方格式与自然生成配置说明分别见 `docs/datapack.md` 与 `docs/config.md`，避免重复记录。

## Hard rules

- 新增 Mixin 必须同步登记到 `src/main/resources/northeast_china_delight.mixins.json`（保持 `JAVA_21`）。
- `src/main/templates/META-INF/neoforge.mods.toml` 从 `gradle.properties` 展开占位符；`src/generated/resources/` 是主资源集的一部分，不能当作可忽略构建产物。
- 数据包与资源遵循 1.21.1 NeoForge 约定：单数目录（`recipe/`、`loot_table/`、`advancement/`、`structure/`、`tags/item/` 等）与 `c:` 通用标签。
- 通用配置的说明、默认值和允许名单以 `config-templates/northeast_china_delight-common.toml` 为准；修改时同步 `NortheastChinaConfig.java` 与模板。
- `CHANGELOG.md` 更新记录以用户原文为准，不自拟版本分组、细节条目或技术过程。
- 绝对不要向 C 盘写入任何文件。

## Git and maintenance

- `1.21.1` 与 `1.20.1` 均为受保护分支（禁止删除、禁止强推、要求线性历史，必须走 PR 且仅允许 `squash` / `rebase` 合并）：从最新 `origin/1.21.1` 新建英文或拼音分支，走 PR 合并，禁止直接推送。
- 本分支仅维护 1.21.1（NeoForge）版本；1.20.1（Forge）见 `1.20.1` 分支，`main` 保留拆分前历史。改到共享内容时需分别从对应受保护分支切新分支适配并走 PR 合并。
- 提交信息用中文，并在正文说明改动、原因、影响与验证；提交前检查 diff 并运行与改动匹配的验证。
- 为避免上下文膨胀，此文件保持为入口与硬约束；数据包与配置细节写入 `docs/`。

## Dependency note

`build.gradle` 同时使用远程 Maven（阿里云、Modrinth、BlameJared、NeoForge）与 `libs/` 下的 3 个本地编译依赖（Ponder、Flywheel、Registrate，供 Create catnip GUI 编译期使用）；网络受阻时远程依赖可能解析失败。农夫乐事为必选前置；机械动力（Create `6.0.10`）、JEI、Jade、ALI、果园乐事（仅开发环境 `localRuntime`）为可选联动。
