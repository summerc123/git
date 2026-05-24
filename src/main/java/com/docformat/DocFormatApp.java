package com.docformat;

import com.docformat.cleaner.DocumentCleaner;
import com.docformat.formatter.DocumentFormatter;
import com.docformat.model.DocumentInfo;
import com.docformat.reader.ReaderFactory;
import com.docformat.writer.WriterFactory;

import java.io.File;
import java.nio.charset.Charset;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.Scanner;

public class DocFormatApp {

    private static DocumentInfo currentDoc = null;
    private static String currentFilePath = null;
    private static final Scanner scanner = new Scanner(System.in, getConsoleCharset());

    private static String sanitizePath(String path) {
        if (path == null) return null;
        path = path.trim();
        while (path.startsWith("\"") && path.endsWith("\"")) {
            path = path.substring(1, path.length() - 1).trim();
        }
        return path;
    }

    private static Charset getConsoleCharset() {
        java.io.Console console = System.console();
        if (console != null) {
            return console.charset();
        }
        String nativeEncoding = System.getProperty("native.encoding");
        if (nativeEncoding != null) {
            return Charset.forName(nativeEncoding);
        }
        return Charset.defaultCharset();
    }

    public static void main(String[] args) {
        if (args.length > 0) {
            runCliMode(args);
        } else {
            runInteractiveMode();
        }
    }

    private static void runCliMode(String[] args) {
        if (args.length < 1) {
            System.out.println("用法: java -jar docformat.jar <文件路径> [输出路径]");
            return;
        }

        String inputPath = sanitizePath(args[0]);
        String outputPath = args.length > 1 ? sanitizePath(args[1]) : null;

        try {
            currentDoc = ReaderFactory.read(inputPath);
            currentFilePath = inputPath;

            new DocumentCleaner().clean(currentDoc);
            new DocumentFormatter().format(currentDoc);

            if (outputPath == null) {
                String baseName = currentDoc.getFileName();
                int dot = baseName.lastIndexOf('.');
                if (dot > 0) baseName = baseName.substring(0, dot);
                Path parent = Path.of(inputPath).getParent();
                outputPath = (parent != null ? parent.toString() : ".") + File.separator + baseName + "_formatted.docx";
            }

            WriterFactory.write(currentDoc, outputPath);
        } catch (Exception e) {
            System.err.println("处理失败: " + e.getMessage());
        }
    }

    private static void runInteractiveMode() {
        printBanner();
        while (true) {
            printMenu();
            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1" -> loadDocument();
                case "2" -> cleanDocument();
                case "3" -> formatDocument();
                case "4" -> processAll();
                case "5" -> saveDocument();
                case "6" -> showInfo();
                case "7" -> {
                    System.out.println("感谢使用，再见！");
                    return;
                }
                default -> System.out.println("无效选项，请重新输入 (1-7)");
            }
        }
    }

    private static void printBanner() {
        System.out.println("========================================");
        System.out.println("     文档自动排版工具 v1.0");
        System.out.println("     支持格式: .doc / .docx");
        System.out.println("========================================");
    }

    private static void printMenu() {
        System.out.println();
        System.out.println("---------- 主菜单 ----------");
        System.out.println("1. 打开文档");
        System.out.println("2. 清理多余空格/空行");
        System.out.println("3. 应用排版格式");
        System.out.println("4. 一步完成：清理 + 排版");
        System.out.println("5. 保存到新文件");
        System.out.println("6. 显示文档信息");
        System.out.println("7. 退出");
        System.out.print("请选择 (1-7): ");
    }

    private static void loadDocument() {
        System.out.print("请输入文件路径: ");
        String path = sanitizePath(scanner.nextLine());
        if (path == null || path.isEmpty()) {
            System.out.println("路径不能为空");
            return;
        }

        Path filePath = Path.of(path);
        if (!Files.exists(filePath) || !Files.isRegularFile(filePath)) {
            System.out.println("文件不存在 (控制台编码: " + getConsoleCharset() + "): " + path);
            return;
        }

        try {
            currentDoc = ReaderFactory.read(path);
            currentFilePath = path;
            currentDoc.printSummary();
        } catch (Exception e) {
            System.out.println("读取失败: " + e.getMessage());
        }
    }

    private static void cleanDocument() {
        if (currentDoc == null) {
            System.out.println("请先打开文档 (选项 1)");
            return;
        }
        new DocumentCleaner().clean(currentDoc);
        currentDoc.printSummary();
    }

    private static void formatDocument() {
        if (currentDoc == null) {
            System.out.println("请先打开文档 (选项 1)");
            return;
        }
        new DocumentFormatter().format(currentDoc);
        currentDoc.printSummary();
    }

    private static void processAll() {
        if (currentDoc == null) {
            System.out.println("请先打开文档 (选项 1)");
            return;
        }
        System.out.println("执行清理+排版...");
        new DocumentCleaner().clean(currentDoc);
        new DocumentFormatter().format(currentDoc);
        currentDoc.printSummary();

        // 自动保存
        String outPath = generateOutputPath();
        WriterFactory.write(currentDoc, outPath);
    }

    private static void saveDocument() {
        if (currentDoc == null) {
            System.out.println("没有可保存的文档，请先打开文档");
            return;
        }

        String defaultPath = generateOutputPath();
        System.out.print("保存路径 (直接回车使用: " + defaultPath + "): ");
        String input = scanner.nextLine().trim();
        String savePath = input.isEmpty() ? defaultPath : input;

        WriterFactory.write(currentDoc, savePath);
    }

    private static void showInfo() {
        if (currentDoc == null) {
            System.out.println("当前未加载文档");
            return;
        }
        currentDoc.printSummary();
    }

    private static String generateOutputPath() {
        if (currentFilePath == null) return "output.docx";
        String baseName = currentDoc.getFileName();
        int dot = baseName.lastIndexOf('.');
        if (dot > 0) baseName = baseName.substring(0, dot);
        Path parent = Path.of(currentFilePath).getParent();
        String dir = parent != null ? parent.toString() : ".";
        return dir + File.separator + baseName + "_formatted.docx";
    }
}
