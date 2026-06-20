# Logging Configuration

oxy-monitor 的日志配置对齐 Go zap 的输出风格，分为控制台和文件两种输出。

## 输出格式

### 控制台（Console）

```
2026-06-20T18:37:03 info Starting OxyMonitorApplication using Java 25.0.2...
2026-06-20T18:37:06 warn Exception encountered during context initialization...
2026-06-20T18:37:06 error Application failed to start
```

- 时间：`yyyy-MM-dd'T'HH:mm:ss`，无毫秒，无时区
- 级别：小写（`info` / `warn` / `error` / `debug`），带 ANSI 颜色
- 消息：与级别同色
- 分隔符：单空格

### 文件（File）

`logs/oxy-monitor.log`，JSON 格式，每行一条：

```json
{"ts":"2026-06-20T18:37:03.123+0800","level":"info","msg":"Starting OxyMonitorApplication..."}
```

- 轮转：单文件 10MB，保留 30 天，总上限 1GB
- 时间：ISO 8601，带毫秒和时区
- 级别：小写

## 颜色映射

| 级别 | ANSI 颜色 | 色值 |
|------|-----------|------|
| ERROR | 红色 | `\u001b[31m` |
| WARN  | 黄色 | `\u001b[33m` |
| INFO  | 蓝色 | `\u001b[34m` |
| DEBUG | 品红 | `\u001b[35m` |
| TRACE | 无色 | — |

## 文件清单

### 配置文件

| 文件 | 作用 |
|------|------|
| `server/src/main/resources/logback-spring.xml` | Logback 主配置，定义 console/file appender 和 pattern |

### Java 类（自定义 converter）

| 文件 | conversion word | 作用 |
|------|-----------------|------|
| `server/src/main/java/cn/feynbin/oxymonitor/logging/LowercaseLevelConverter.java` | `%lv` | 输出小写级别文本（`info`） |
| `server/src/main/java/cn/feynbin/oxymonitor/logging/ColorPrefixConverter.java` | `%clr` | 输出 ANSI 颜色前缀（`\u001b[34m`） |
| `server/src/main/java/cn/feynbin/oxymonitor/logging/ColorResetConverter.java` | `%clrend` | 输出 ANSI 重置码（`\u001b[0m`） |
| `server/src/main/java/cn/feynbin/oxymonitor/logging/LowercaseLevelJsonProvider.java` | — | JSON 输出时级别字段小写 |

### 依赖

`build.gradle.kts` 中的日志相关依赖：

```kotlin
implementation("net.logstash.logback:logstash-logback-encoder:7.4")
```

用于文件 appender 的 JSON 编码。控制台输出不需要额外依赖，Logback 是 Spring Boot logging starter 自带的。

## pattern 解析

```xml
<pattern>%d{yyyy-MM-dd'T'HH:mm:ss} %clr%lv%clrend %clr%m%clrend%n</pattern>
```

| 片段 | 输出 | 说明 |
|------|------|------|
| `%d{yyyy-MM-dd'T'HH:mm:ss}` | `2026-06-20T18:37:03` | 时间，无颜色 |
| `%clr` | `\u001b[34m` | 颜色前缀（info 为蓝色） |
| `%lv` | `info` | 小写级别 |
| `%clrend` | `\u001b[0m` | 颜色重置 |
| ` ` | 空格 | 分隔符 |
| `%clr` | `\u001b[34m` | 颜色前缀（消息同色） |
| `%m` | `Starting OxyMonitorApplication...` | 日志消息 |
| `%clrend` | `\u001b[0m` | 颜色重置 |
| `%n` | 换行 | — |

## 为什么不用 Spring Boot 的 base.xml

Spring Boot 内置的 `base.xml` 提供了完整日志配置（含 `%clr` converter、console/file appender），但默认 pattern 包含 PID、线程名、logger 名、`---` 分隔符等字段，与目标的三段式极简格式（时间 + 级别 + 消息）不符。因此自定义 pattern，不复用 base.xml。

## 为什么用 prefix/suffix 而不是 composite converter

Logback 的 `CompositeConverter`（如 Spring Boot 内置的 `%clr(...)`）在解析 `%clr(%m)%n` 时会把 `%n` 吞进 composite 的子模式，导致换行符被当作字面文本输出（单行不换行）。

拆成两个独立的 `ClassicConverter`（`%clr` 只输出颜色前缀，`%clrend` 只输出重置码）绕过了这个 bug，`%n` 在 pattern 末尾不被任何 converter 包裹，正常换行。

## 级别覆盖

`application.yaml` 中可按包名覆盖日志级别：

```yaml
logging:
  level:
    cn.feynbin.oxymonitor: INFO      # 项目代码
    org.springframework.r2dbc: DEBUG # R2DBC 驱动
```

root 级别在 `logback-spring.xml` 中设为 `INFO`。
