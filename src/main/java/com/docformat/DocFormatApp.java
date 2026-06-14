package com.docformat;

import com.docformat.cleaner.DocumentCleaner;
import com.docformat.config.FormatProfile;
import com.docformat.config.FormatProfile.HeadingFormat;
import com.docformat.config.FormatProfileManager;
import com.docformat.formatter.DocumentFormatter;
import com.docformat.model.DocumentInfo;
import com.docformat.model.ParagraphInfo.Alignment;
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
    private static FormatProfile profile;

    private static Path getProfileDir() {
        String jarDir = System.getProperty("user.dir");
        return Path.of(jarDir);
    }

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
        profile = FormatProfileManager.load(getProfileDir());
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
            new DocumentFormatter().format(currentDoc, profile);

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
            System.out.println();
            printMenu();
            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1" -> loadDocument();
                case "2" -> formatSubMenu();
                case "3" -> advancedSubMenu();
                case "4" -> saveDocument();
                case "5" -> {
                    FormatProfileManager.save(getProfileDir(), profile);
                    System.out.println("感谢使用，再见！");
                    return;
                }
                default -> System.out.println("无效选项，请重新输入 (1-5)");
            }
        }
    }

    private static void printBanner() {
        System.out.println("=================================");
        System.out.println("欢迎使用文档自动排版工具");
        System.out.println("=================================");
    }

    private static void printMenu() {
        System.out.println("请选择操作：");
        System.out.println("1.\t读取文档文件");
        System.out.println("2.\t基础格式排版（默认格式、冗余清理）");
        System.out.println("3.\t进阶自定义操作");
        System.out.println("4.\t保存排版后文档");
        System.out.println("5.\t退出系统");
        System.out.print("请输入数字 (1-5): ");
    }

    private static void formatSubMenu() {
        if (currentDoc == null) {
            System.out.println("请先读取文档文件 (主菜单 1)");
            return;
        }
        while (true) {
            System.out.println();
            System.out.println("--- 基础格式排版 ---");
            System.out.println("1.\t清理多余空格/空行");
            System.out.println("2.\t应用默认排版格式");
            System.out.println("3.\t一步完成：清理 + 排版");
            System.out.println("0.\t返回上级");
            System.out.print("请输入数字 (0-3): ");
            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1" -> cleanDocument();
                case "2" -> formatDocument();
                case "3" -> processAll();
                case "0" -> { return; }
                default -> System.out.println("无效选项");
            }
        }
    }

    private static void advancedSubMenu() {
        if (currentDoc == null) {
            System.out.println("请先读取文档文件 (主菜单 1)");
            return;
        }
        while (true) {
            System.out.println();
            System.out.println("--- 进阶自定义操作 ---");
            System.out.println("1.\t自定义排版参数");
            System.out.println("2.\t字数统计");
            System.out.println("3.\t显示文档信息");
            System.out.println("0.\t返回上级");
            System.out.print("请输入数字 (0-3): ");
            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1" -> customizeProfile();
                case "2" -> showStats();
                case "3" -> showInfo();
                case "0" -> { return; }
                default -> System.out.println("无效选项");
            }
        }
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
        new DocumentFormatter().format(currentDoc, profile);
        currentDoc.printSummary();
    }

    private static void processAll() {
        if (currentDoc == null) {
            System.out.println("请先打开文档 (选项 1)");
            return;
        }
        System.out.println("执行清理+排版...");
        new DocumentCleaner().clean(currentDoc);
        new DocumentFormatter().format(currentDoc, profile);
        currentDoc.printSummary();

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

    private static void showStats() {
        if (currentDoc == null) {
            System.out.println("请先打开文档 (选项 1)");
            return;
        }
        currentDoc.printStats();
    }

    private static void customizeProfile() {
        while (true) {
            System.out.println();
            System.out.println("--- 自定义排版参数 ---");
            System.out.println("1.\t正文格式");
            System.out.println("2.\t标题格式 (H1-H6)");
            System.out.println("3.\t预览当前配置");
            System.out.println("4.\t恢复默认");
            System.out.println("0.\t返回上级");
            System.out.print("请输入数字 (0-4): ");
            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1" -> customizeBody();
                case "2" -> customizeHeading();
                case "3" -> profile.print();
                case "4" -> {
                    profile = new FormatProfile();
                    System.out.println("已恢复默认排版参数");
                }
                case "0" -> { return; }
                default -> System.out.println("无效选项");
            }
        }
    }

    private static void customizeBody() {
        System.out.println("--- 正文格式设置 ---");
        System.out.println("直接回车保持原值不变");

        System.out.print("字体 (当前: " + profile.getBodyFont() + "): ");
        String input = scanner.nextLine().trim();
        if (!input.isEmpty()) profile.setBodyFont(input);

        System.out.print("字号 (当前: " + profile.getBodyFontSize() + "pt): ");
        input = scanner.nextLine().trim();
        if (!input.isEmpty()) {
            try { profile.setBodyFontSize(Double.parseDouble(input)); }
            catch (NumberFormatException e) { System.out.println("无效数值，保持原值"); }
        }

        System.out.print("行距倍数 (当前: " + profile.getBodyLineSpacing() + "): ");
        input = scanner.nextLine().trim();
        if (!input.isEmpty()) {
            try { profile.setBodyLineSpacing(Double.parseDouble(input)); }
            catch (NumberFormatException e) { System.out.println("无效数值，保持原值"); }
        }

        System.out.print("首行缩进字符数 (当前: " + (profile.getBodyFirstLineIndent() / 240) + "): ");
        input = scanner.nextLine().trim();
        if (!input.isEmpty()) {
            try { profile.setBodyFirstLineIndent(Integer.parseInt(input) * 240); }
            catch (NumberFormatException e) { System.out.println("无效数值，保持原值"); }
        }

        System.out.print("段前间距 (当前: " + profile.getBodySpacingBefore() + "pt): ");
        input = scanner.nextLine().trim();
        if (!input.isEmpty()) {
            try { profile.setBodySpacingBefore(Double.parseDouble(input)); }
            catch (NumberFormatException e) { System.out.println("无效数值，保持原值"); }
        }

        System.out.print("段后间距 (当前: " + profile.getBodySpacingAfter() + "pt): ");
        input = scanner.nextLine().trim();
        if (!input.isEmpty()) {
            try { profile.setBodySpacingAfter(Double.parseDouble(input)); }
            catch (NumberFormatException e) { System.out.println("无效数值，保持原值"); }
        }

        System.out.println("正文格式已更新");
    }

    private static void customizeHeading() {
        System.out.print("请选择标题级别 (1-6): ");
        String input = scanner.nextLine().trim();
        int level;
        try {
            level = Integer.parseInt(input);
            if (level < 1 || level > 6) {
                System.out.println("无效级别");
                return;
            }
        } catch (NumberFormatException e) {
            System.out.println("无效输入");
            return;
        }

        HeadingFormat hf = profile.getHeadingFormat(level);
        String[] levelNames = {"一", "二", "三", "四", "五", "六"};
        System.out.println("--- H" + level + "(" + levelNames[level-1] + "级) 标题格式 ---");

        System.out.print("字体 (当前: " + hf.getFontName() + "): ");
        input = scanner.nextLine().trim();
        if (!input.isEmpty()) hf.setFontName(input);

        System.out.print("字号 (当前: " + (int)hf.getFontSize() + "pt): ");
        input = scanner.nextLine().trim();
        if (!input.isEmpty()) {
            try { hf.setFontSize(Double.parseDouble(input)); }
            catch (NumberFormatException e) { System.out.println("无效数值"); }
        }

        System.out.print("加粗 (true/false, 当前: " + hf.isBold() + "): ");
        input = scanner.nextLine().trim();
        if (!input.isEmpty()) hf.setBold(Boolean.parseBoolean(input));

        System.out.print("对齐 (LEFT/CENTER/RIGHT/BOTH, 当前: " + hf.getAlignment() + "): ");
        input = scanner.nextLine().trim().toUpperCase(Locale.ENGLISH);
        if (!input.isEmpty()) {
            try { hf.setAlignment(Alignment.valueOf(input)); }
            catch (IllegalArgumentException e) { System.out.println("无效对齐方式"); }
        }

        System.out.print("行距倍数 (当前: " + hf.getLineSpacing() + "): ");
        input = scanner.nextLine().trim();
        if (!input.isEmpty()) {
            try { hf.setLineSpacing(Double.parseDouble(input)); }
            catch (NumberFormatException e) { System.out.println("无效数值"); }
        }

        System.out.print("段前间距 (当前: " + hf.getSpacingBefore() + "pt): ");
        input = scanner.nextLine().trim();
        if (!input.isEmpty()) {
            try { hf.setSpacingBefore(Double.parseDouble(input)); }
            catch (NumberFormatException e) { System.out.println("无效数值"); }
        }

        System.out.print("段后间距 (当前: " + hf.getSpacingAfter() + "pt): ");
        input = scanner.nextLine().trim();
        if (!input.isEmpty()) {
            try { hf.setSpacingAfter(Double.parseDouble(input)); }
            catch (NumberFormatException e) { System.out.println("无效数值"); }
        }

        System.out.println("H" + level + " 标题格式已更新");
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
