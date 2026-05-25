# 文档自动排版工具 DocumentAutoFormatter

基于 Java 的简易 Word 文档自动排版工具，支持 .doc / .docx 格式，提供交互式 CLI 和命令行一键处理两种模式。

## 功能特性

- **文件读取**：支持 .docx（XWPF）和 .doc（HWPF）格式
- **自动清理**：合并多余空格、去除首尾空行、压缩连续空行为单个
- **预设排版**：一键应用中文排版标准规则
  - 字体：宋体（SimSun）12pt
  - 对齐：正文两端对齐 / 标题居中
  - 首行缩进：2 字符
  - 行距：1.5 倍
  - 段间距：0.5 行
- **输出**：统一保存为 .docx（.doc 文件读取后自动转换）
- **中文路径**：完美支持中文文件名和路径

## 环境要求

- JDK 17+
- Maven 3.6+（仅构建时需要）

## 构建

```bash
mvn clean package -DskipTests
```

构建后生成：
- `target/document-formatter-1.0.jar` — 仅项目代码
- `target/document-formatter-1.0-jar-with-dependencies.jar` — **可执行包**（含依赖，推荐使用）

## 使用方法

### 交互模式

```bash
java -jar target/document-formatter-1.0-jar-with-dependencies.jar
```

菜单操作：
```
1. 打开文档
2. 清理多余空格/空行
3. 应用排版格式
4. 一步完成：清理 + 排版（自动保存）
5. 保存到新文件
6. 显示文档信息
7. 退出
```

### 命令行模式（一键处理）

```bash
java -jar target/document-formatter-1.0-jar-with-dependencies.jar 输入文件.docx [输出文件.docx]
```

省略输出路径时，自动在原目录生成 `原文件名_formatted.docx`。

## 项目结构

```
src/main/java/com/docformat/
├── DocFormatApp.java          # CLI 入口
├── model/                     # 数据模型
│   ├── ParagraphInfo.java
│   └── DocumentInfo.java
├── reader/                    # 文件读取
│   ├── DocumentReader.java    # 读取接口
│   ├── DocxReader.java        # .docx 读取
│   ├── DocReader.java         # .doc 读取
│   └── ReaderFactory.java
├── cleaner/
│   └── DocumentCleaner.java   # 清理模块
├── formatter/
│   └── DocumentFormatter.java # 排版模块
└── writer/
    ├── DocumentWriter.java    # 写入接口
    ├── DocxWriter.java        # .docx 写入
    └── WriterFactory.java
```

## 技术栈

- **语言**：Java 25
- **构建**：Maven
- **核心依赖**：Apache POI 5.4.0（poi / poi-ooxml / poi-scratchpad）
