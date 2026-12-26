# ChestSort — LMili 适配版

- 原仓：https://github.com/mfnalex/ChestSort （克隆时 HEAD `bc3aa73`，2026-01-03，版本 14.2.0）
- 协议：GPL-3.0，保留原仓 `LICENSE` 与署名（authors: mfnalex, JEFF Media GbR）
- 适配基准：MiliMCL/LMili-Plugin-Template 的 universal 调度抽象
  （PlatformDetector / SchedulerAdapter，LMili 统一调度、禁止自建线程）
- ChestSort 上游已有 Folia 适配（`utils/SchedulerUtils` 中央调度，
  反射调用 region/global scheduler），本次保留 Folia 路径，
  在其前面加 LMili 分支，Bukkit 回退改走适配层。

## 改动清单（改 4 个文件，新增 9 个文件）

新增适配层 `src/main/java/de/jeff_media/chestsort/lmili/scheduler/`：

- `Platform` / `Cancellable` / `SchedulerAdapter` / `PlatformDetector` /
  `BukkitSchedulerAdapter` / `FoliaSchedulerAdapter` / `LMiliSchedulerAdapter`
  自模板复制并改包名；检测顺序 LMili → Folia → Paper → Bukkit。
  ChestSort 仍以 Java 8 为目标，`PlatformDetector` 的 switch 表达式
  改为 if/else，其余适配代码保持 Java 8 兼容。
- 模板外新增：`SchedulerAdapter.runAsyncRepeating`（异步重复任务）及三平台
  实现；`Schedulers` 缓存持有者。

调度调用改走适配层（`utils/SchedulerUtils` 五个入口）：

- LMili：`runTask` 走 `runAt`/`runGlobal`；`runTaskLater` 统一调度延迟后
  跳位置所属线程；`runTaskTimer` 走 `runRepeating`（带位置时每轮跳
  `runAt`）；`runTaskAsynchronously` 走 `runAsync`；
  `runTaskTimerAsynchronously` 走 `runAsyncRepeating`。
- Folia：原反射 region/global scheduler 路径原样保留
  （含异步定时的 global 延迟自循环）。
- Bukkit 回退：原 `getScheduler().runTask*` / `FoliaRunnable.runTaskTimer*`
  全部改走适配层。
- `folia/FoliaRunnable`：新增 `Cancellable` 句柄字段，`cancel()` 同时取消
  Folia `ScheduledTask` 与适配层句柄（顺带修复上游 Bukkit 定时任务
  经 `cancel()` 取消不掉的问题）。

构建与描述文件：

- `pom.xml`：新增 `io.github.xucy10:lmili-api:26.2-R0.3`（provided）；
  `folia-api` 依赖移到 `spigot-api` 之前——适配层调用 Entity/Server 上的
  Folia 调度方法，spigot-api 1.16 未声明这些方法，重复的 Bukkit 类在
  编译期必须先解析到 folia-api。
- `src/main/resources/plugin.yml`：已有 `folia-supported: true`，
  新增 `mili-supported: true`。
- 新增 `src/main/resources/lmili.json`：id `mfnalex.chestsort`，通用插件
  声明 `"mainClass":"de.jeff_media.chestsort.ChestSortPlugin"`，
  trust `LOCAL`，dependencies `[]`，version `14.2.0`。

## 已知限制（未改，如实记录）

- 更新检查器上游已在 Folia 上禁用（`usingFolia` 在 LMili 上同为 true，
  故 LMili 上也不启用），未改。
- shaded 的 jefflib / updatechecker / bstats 等库可能自带线程，未审查未改。
- pom 依赖顺序调整后全量 Maven 构建未验证（见下），其余源码改以
  folia-api 1.21.4 编译是否存在移除 API 的问题需构建时确认。

## 验证结果

- 项目构建（Maven）未完成：本机无 mvn，下载 Maven 3.9.16 后
  `mvn -DskipTests package` 在代理下解析依赖超时（570 秒未出
  Scanning 之外输出）；未重试。构建命令（有网时）：`mvn -DskipTests package`。
- javac 验证通过（Java 8 目标，`-source 8 -target 8`）：适配层 8 个文件 +
  `SchedulerUtils` + `FoliaRunnable`（`ChestSortPlugin` 用最小 stub），
  classpath 分别用 paper-api 26.2.build.135-stable 与 folia-api
  1.21.4-R0.1-SNAPSHOT + lmili-api 26.3-R0.2（本地 jar），均通过。
- 全量源码 javac 未完成：jefflib 14.2.3 的 jar 在其仓库的猜测路径下
  均 404，未能凑齐 compile 依赖。
- 未做 LMili 实机运行验证。
