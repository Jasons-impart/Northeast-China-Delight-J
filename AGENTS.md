# Northeast China Delight (1.20.1)

东北乐事（`northeast_china_delight`）是农夫乐事（Farmer's Delight）的附属模组，本分支为 Minecraft 1.20.1（Forge 47.1）独立分支。

## Essentials

- Java 17（编译工具链；Gradle 9.2 启动器需 JDK 21）；Forge `47.1.33`（兼容 `[47.1.0,48)`）；ModDevGradle LegacyForge `2.0.147`；Parchment `2023.09.03`。
- 入口：`src/main/java/com/gunmu/northeast_china_delight/NortheastChinaDelight.java`。
- 版本唯一来源：`gradle.properties` 的 `mod_version`。
- 构建：`./gradlew build`；数据生成：`./gradlew runData`；离线环境统一加 `--offline`。
- 运行客户端/服务端/GameTest：`./gradlew runClient` / `./gradlew runServer` / `./gradlew runGameTestServer`。
- 产物：`build/libs/northeast_china_delight-<mod_version>+1.20.1.jar`（发布包为 `reobfJar` 重映射产物，构建后自动复制到 `lib/` 与 `libs/`）。

## Where to work

- 核心内容：`src/main/java/com/gunmu/northeast_china_delight/` 下的 `block/`、`item/`、`crafting/`、`fluid/`、`effect/`、`entity/`、`villager/`、`worldgen/`、`loot/`、`advancement/`、`particle/`、`event/`、`util/`
- 客户端、兼容、Mixin、测试：同级 `client/`、`compat/`、`mixin/`、`gametest/`
- 资源与手写数据：`src/main/resources/`（1.20.1 原生复数目录与 `forge:` 标签）；生成资源：`src/generated/resources/`；元数据模板：`src/main/templates/`
- 配置模板与文档：`config-templates/northeast_china_delight-common.toml`、`CHANGELOG.md`、`docs/datapack.md`、`docs/config.md`

稳定约束留在此文件；数据包配方格式与自然生成配置说明分别见 `docs/datapack.md` 与 `docs/config.md`，避免重复记录。

## Hard rules

- 新增 Mixin 必须同步登记到 `src/main/resources/northeast_china_delight.mixins.json`（保持 `JAVA_17` 与 `northeast_china_delight.refmap.json`）。
- `src/main/templates/META-INF/mods.toml` 与 `pack.mcmeta` 从 `gradle.properties` 展开占位符；`src/generated/resources/` 是主资源集的一部分，不能当作可忽略构建产物。
- 数据包与资源遵循 1.20.1 Forge 约定：复数目录（`recipes/`、`loot_tables/`、`advancements/`、`structures/`、`tags/items/` 等）与 `forge:` 通用标签。
- 通用配置的说明、默认值和允许名单以 `config-templates/northeast_china_delight-common.toml` 为准；修改时同步 `NortheastChinaConfig.java` 与模板。
- `CHANGELOG.md` 更新记录以用户原文为准，不自拟版本分组、细节条目或技术过程。
- 绝对不要向 C 盘写入任何文件。

## Git and maintenance

- `1.20.1` 与 `1.21.1` 均为受保护分支（禁止删除、禁止强推、要求线性历史，必须走 PR 且仅允许 `squash` / `rebase` 合并）：从最新 `origin/1.20.1` 新建英文或拼音分支，走 PR 合并，禁止直接推送。
- 本分支仅维护 1.20.1（Forge）版本；1.21.1（NeoForge）见 `1.21.1` 分支，`main` 保留拆分前历史。改到共享内容时需分别从对应受保护分支切新分支适配并走 PR 合并。
- 提交信息用中文，并在正文说明改动、原因、影响与验证；提交前检查 diff 并运行与改动匹配的验证。
- 为避免上下文膨胀，此文件保持为入口与硬约束；数据包与配置细节写入 `docs/`。

## Dependency note

`build.gradle` 全部依赖通过远程 Maven 解析（阿里云、Modrinth、BlameJared、CreateMod、Ithundxr），不使用 `libs/` 本地编译 jar；网络受阻或无缓存时解析可能失败。农夫乐事为必选前置；机械动力（Create `6.0.8`）、JEI、Jade、ALI 为可选联动，MixinExtras `0.4.1` 通过 `jarJar` 打包。JEI 编译期固定 `15.20.0.106`，避免新版协变返回签名导致旧客户端 `NoSuchMethodError`。
