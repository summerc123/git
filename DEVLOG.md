# AI 辅助开发日志 — 文档自动排版工具

## 项目概述

开发一个基于 Java 的简易文档自动排版工具，支持 Microsoft Word .doc / .docx 格式，具备文件读取、基础格式排版、自动清理多余空格/空行功能，并提供命令行用户界面。

---

## 一、需求演进记录

### 需求 1：基础功能框架（初始需求）

| 项目 | 内容 |
|------|------|
| **用户需求** | 开发 Java 文档自动排版工具：文件读取、基础格式排版、清理多余空格/空行、命令行界面 |
| **AI 理解与反馈** | 分析了项目现状（空的 `Main.java` 桩代码），确认需要引入 Apache POI 依赖 |
| **技术决策** | Maven 构建 + Apache POI 5.4.0 + 分层架构（model/reader/writer/formatter/cleaner） |
| **实现结果** | 完成全部基础功能 |

### 需求 2：确认技术方案细节

| 项目 | 内容 |
|------|------|
| **用户需求** | 确认构建方式、输出格式、排版规则、中文排版支持 |
| **AI 方案** | 提供 A/B/C 三个选项供用户选择，推荐 Maven + 预设规则 |
| **用户选择** | Maven、.doc→.docx 转换、预设规则、中文排版 |
| **实现结果** | 方案通过后实施 |

### 需求 3：中文文件名支持

| 项目 | 内容 |
|------|------|
| **用户需求** | 工具无法识别中文名称文档 |
| **AI 诊断** | `Scanner(System.in)` 默认使用 UTF-8 解码控制台输入，但 Windows 中文控制台使用 GBK 编码，导致中文路径变成乱码 |
| **修复方案** | 1. Scanner 指定控制台编码（`Console.charset()` → `native.encoding`）<br>2. 改用 NIO `Path`/`Files` API<br>3. `toLowerCase()` 加 `Locale.ENGLISH` |
| **实现结果** | 修复完成，编译通过 |

### 需求 4：去除路径引号

| 项目 | 内容 |
|------|------|
| **用户需求** | 粘贴路径时带双引号导致 `InvalidPathException` |
| **AI 诊断** | 用户从资源管理器复制路径粘贴到控制台，路径两端自动带上 `"`，`Path.of()` 不允许引号字符 |
| **修复方案** | 新增 `sanitizePath()` 方法递归去除首尾引号和空白 |
| **实现结果** | 修复完成，打包验证通过 |

### 需求 5：自定义扩展功能（字数统计 + 自定义格式）

| 项目 | 内容 |
|------|------|
| **用户需求** | 添加文档字数统计、自定义各级标题格式（H1~H6）、自定义正文格式参数 |
| **AI 方案** | 新增 `config/` 和 `stats/` 两个包：`FormatProfile` 作为可序列化的排版配置模型、`DocumentStats` 作为统计模块；`ParagraphInfo` 增加 `headingLevel` 字段以支持标题级别；`DocumentFormatter` 改为接受 `FormatProfile` 参数 |
| **持久化策略** | 排版配置以 Properties 格式保存到 JAR 同目录的 `format.profile` 文件，启动时自动加载 |
| **实现结果** | 编译通过，15 个源文件，~800 行代码 |

### 需求 6：菜单样式更新

| 项目 | 内容 |
|------|------|
| **用户需求** | 将原有单级菜单改为两级菜单结构，主菜单更简洁 |
| **AI 方案** | 主菜单 5 项（读取文档、基础排版、进阶操作、保存、退出）；"基础格式排版"子菜单含清理/排版/一步完成；"进阶自定义操作"子菜单含自定义参数/统计/文档信息 |
| **实现结果** | 编译通过，菜单结构清晰可用 |

---

## 二、AI 工具应用思路

### 2.1 全栈代码生成

**思路**：利用 AI 一次性生成完整的分层项目代码，而非逐文件手写。

**实践**：
1. 先给出项目整体架构图（包结构、数据流、类职责）
2. 让用户确认后再批量生成
3. 一次性编写 12 个 Java 源文件 + pom.xml

**效果**：显著提升开发效率，减少上下文切换成本。

### 2.2 API 兼容性适配

**思路**：Apache POI 不同版本的 API 存在差异，人工查阅文档成本高，让 AI 直接适配目标版本。

**实践**：
- 编译报错后，将错误信息直接反馈给 AI
- AI 分析错误根因（方法不存在、返回值类型变更等）
- AI 查询 POI 5.4.0 实际 API（通过 `javap` 反射读取 jar 中的方法签名）
- 针对性修正代码

**典型报错修复**：

| 错误 | 根因 | AI 修复方式 |
|------|------|------------|
| `isUnderlined()` 不存在 | POI 5.x 移除了该方法 | 改用 `getUnderlineCode() != 0` |
| `getLineSpacing()` 返回 `LineSpacingDescriptor` | 5.x 返回值类型变更 | 通过 `javap` 检查字段后使用 `_dyaLine`（后因访问权限改用跳过） |
| `setSpacingBetweenLineRule()` 不存在 | 5.x 已移除 | 删除该调用 |
| `setFontName()` 不存在 | 5.x 改用 `setFontFamily()` | 替换为 `setFontFamily()` |

### 2.3 字符编码问题诊断

**思路**：跨平台编码问题是 Java 传统痛点，AI 能快速定位编码链路的断裂点。

**实践**：
1. 用户反馈"无法识别中文名称文档"
2. AI 分析数据流：控制台输入 → Scanner → File.exists()
3. 定位到 `Scanner(System.in)` 默认 charset 与 Windows 控制台 codepage 不匹配
4. 提出三级回退的编码检测方案
5. 同时将所有文件 I/O 替换为 NIO API 增强 Unicode 兼容性

### 2.4 防御性编程改进

**思路**：根据用户操作习惯（从资源管理器复制路径），AI 主动预判边缘情况。

**实践**：
- 用户粘贴路径带引号 → AI 新增 `sanitizePath()` 方法
- `toLowerCase()` 的 locale 敏感问题 → 统一添加 `Locale.ENGLISH`

### 2.5 配置驱动的架构扩展

**思路**：将硬编码排版参数抽象为可序列化的配置模型，使功能扩展不影响已有模块边界。

**实践**：
1. 创建 `FormatProfile` POJO，将正文参数 + 6 级标题格式统一为可序列化的属性集合
2. 创建 `FormatProfileManager` 负责 `format.profile` 文件的加载/保存
3. `DocumentFormatter` 保留无参方法（兼容旧调用），新增 `format(doc, profile)` 重载
4. 读取器（DocxReader/DocReader）通过 Word 样式名自动识别`Heading1`~`Heading6`，写入 `headingLevel` 字段
5. 字数统计作为独立模块 `DocumentStats`，与排版逻辑解耦

**效果**：新增功能只需调整配置属性或新增独立模块，核心流水线（read→clean→format→write）无需改动。

---

## 三、AI 工具选择原因

### 3.1 工具选型：opencode (deepseek-v4-flash)

| 考量维度 | 说明 |
|---------|------|
| **模型能力** | deepseek-v4-flash 具备强代码生成、理解和调试能力，适合复杂 Java 项目 |
| **工具集成** | opencode 提供读写文件、终端执行、搜索等完整工具链，无需切换上下文 |
| **实时反馈** | 编译错误、运行时异常可直接在对话中反馈，AI 即时诊断修复 |
| **成本控制** | Flash 模型响应速度快，适合多轮迭代开发场景 |

### 3.2 替代方案对比

| 工具 | 优势 | 劣势 | 选择原因 |
|------|------|------|---------|
| **opencode (deepseek-v4-flash)** | 完整工具链、快速迭代、代码理解强 | - | 综合最优 |
| GitHub Copilot | 编辑器内联补全强 | 无法执行命令、无法读写文件系统 | 缺少端到端能力 |
| ChatGPT Web | 通用对话强 | 需要手动复制代码、无法直接操作项目 | 效率低 |
| Claude Web | 长上下文优秀 | 同上 | 同上 |

### 3.3 工作流优势

opencode 的 Agent 模式（Task 工具）允许：
- 并行探索代码库
- 批量文件操作
- 终端命令执行与结果解析
- 多轮迭代调试

这些能力使其成为全栈开发辅助的理想选择，而不仅仅是代码补全工具。

---

## 四、最终成果

### 4.1 项目结构

```
E:\DocumentManager\
├── pom.xml                                   # Maven 配置
├── DEVLOG.md                                 # 本开发日志
├── src/main/java/com/docformat/
│   ├── DocFormatApp.java                     # CLI 入口（两级菜单）
│   ├── model/
│   │   ├── ParagraphInfo.java                # 段落模型（含 headingLevel）
│   │   └── DocumentInfo.java                 # 文档模型
│   ├── reader/
│   │   ├── DocumentReader.java               # 读取接口
│   │   ├── DocxReader.java                   # .docx 读取（识别标题级别）
│   │   ├── DocReader.java                    # .doc 读取（识别标题级别）
│   │   └── ReaderFactory.java                # 读取工厂
│   ├── cleaner/
│   │   └── DocumentCleaner.java              # 清理模块
│   ├── formatter/
│   │   └── DocumentFormatter.java            # 排版模块（配置驱动）
│   ├── config/
│   │   ├── FormatProfile.java                # 排版配置模型 + 序列化
│   │   └── FormatProfileManager.java         # 配置文件读写
│   ├── stats/
│   │   └── DocumentStats.java                # 字数统计模块
│   └── writer/
│       ├── DocumentWriter.java               # 写入接口
│       ├── DocxWriter.java                   # .docx 写入
│       └── WriterFactory.java                # 写入工厂
└── target/
    ├── document-formatter-1.0.jar
    └── document-formatter-1.0-jar-with-dependencies.jar  # 可执行 JAR
```

### 4.2 功能清单

| 功能 | 状态 |
|------|------|
| .docx 文件读取 (XWPF) | ✓ |
| .doc 文件读取 (HWPF) | ✓ |
| 自动清理多余空格 | ✓ |
| 自动清理多余空行（去首尾、合并连续空行） | ✓ |
| 预设中文排版（宋体 12pt、1.5 倍行距、首行缩进 2 字符） | ✓ |
| 标题自动居中 / 正文两端对齐 | ✓ |
| H1~H6 标题格式自定义 | ✓ |
| 正文参数自定义（字体/字号/行距/缩进/段间距） | ✓ |
| 排版配置持久化 (format.profile) | ✓ |
| 段前段后间距 | ✓ |
| 字数统计（总字符/中文/英文单词/段落） | ✓ |
| 两级菜单结构 | ✓ |
| 命令行一键处理模式 | ✓ |
| .doc 自动转为 .docx 保存 | ✓ |
| 中文路径支持 | ✓ |
| 去除粘贴路径引号 | ✓ |

### 4.3 技术指标

| 指标 | 值 |
|------|-----|
| JDK 版本 | 25 |
| Apache POI 版本 | 5.4.0 |
| 总源文件数 | 15 |
| 总代码行数 | ~800 行 |
| 编译状态 | BUILD SUCCESS |
| JAR 文件大小 (with-deps) | ~21 MB |

---

## 五、经验总结

### 5.1 AI 辅助开发最佳实践

1. **先架构后实现**：在写代码前先让 AI 输出完整的架构方案，用户确认后再生成，减少返工
2. **错误信息即提示词**：编译/运行错误的堆栈直接作为 AI 输入，诊断效率最高
3. **迭代验证**：每次修改后立即编译验证，及时发现 API 兼容问题
4. **防御性编程意识**：AI 应主动预判常见用户操作问题（编码、引号、路径等）

### 5.2 改进空间

- 添加单元测试覆盖核心逻辑
- 支持批量处理多个文档
- 添加更多排版预设方案（论文格式、公文格式等）
- 添加日志框架（SLF4J）替代 System.out

---

*日志生成日期：2026-05-24*
*最后更新：2026-06-14*
*AI 工具：opencode (deepseek-v4-flash)*
