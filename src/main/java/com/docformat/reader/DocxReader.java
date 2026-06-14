package com.docformat.reader;

import com.docformat.model.DocumentInfo;
import com.docformat.model.ParagraphInfo;
import com.docformat.model.ParagraphInfo.Alignment;
import org.apache.poi.xwpf.usermodel.*;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;

public class DocxReader implements DocumentReader {

    @Override
    public DocumentInfo read(String filePath) {
        DocumentInfo docInfo = new DocumentInfo(
                Path.of(filePath).getFileName().toString(), filePath);

        try (var fis = Files.newInputStream(Path.of(filePath));
             XWPFDocument document = new XWPFDocument(fis)) {

            for (XWPFParagraph para : document.getParagraphs()) {
                ParagraphInfo pInfo = new ParagraphInfo();
                pInfo.setText(para.getText());

                // 标题级别
                String styleId = para.getStyleID();
                if (styleId != null) {
                    if (styleId.matches("(?i)Heading\\s*\\d+")) {
                        String num = styleId.replaceAll("(?i)[^\\d]", "");
                        try {
                            int level = Integer.parseInt(num);
                            if (level >= 1 && level <= 6) pInfo.setHeadingLevel(level);
                        } catch (NumberFormatException ignored) {}
                    }
                }

                // 对齐方式
                if (para.getAlignment() != null) {
                    pInfo.setAlignment(mapAlignment(para.getAlignment()));
                }

                // 读取第一个run的格式作为段落默认格式
                if (!para.getRuns().isEmpty()) {
                    XWPFRun run = para.getRuns().get(0);
                    if (run.getFontName() != null) {
                        pInfo.setFontName(run.getFontName());
                    }
                    pInfo.setFontSize(run.getFontSize());
                    pInfo.setBold(run.isBold());
                    pInfo.setItalic(run.isItalic());
                    pInfo.setUnderline(run.getUnderline() != UnderlinePatterns.NONE);
                }

                // 段落间距
                pInfo.setSpacingBefore(para.getSpacingBefore());
                pInfo.setSpacingAfter(para.getSpacingAfter());
                pInfo.setLineSpacing(para.getSpacingBetween());

                // 首行缩进
                int firstLine = para.getIndentationFirstLine();
                if (firstLine > 0) {
                    pInfo.setFirstLineIndent(firstLine);
                }

                docInfo.addParagraph(pInfo);
            }

            System.out.println("成功读取 .docx 文件，共 " + docInfo.paragraphCount() + " 段");

        } catch (IOException e) {
            System.err.println("读取 .docx 文件失败: " + e.getMessage());
        }

        return docInfo;
    }

    @Override
    public boolean supports(String filePath) {
        return filePath.toLowerCase(Locale.ENGLISH).endsWith(".docx");
    }

    private Alignment mapAlignment(ParagraphAlignment xwpfAlign) {
        return switch (xwpfAlign) {
            case LEFT -> Alignment.LEFT;
            case CENTER -> Alignment.CENTER;
            case RIGHT -> Alignment.RIGHT;
            case BOTH -> Alignment.BOTH;
            default -> Alignment.NONE;
        };
    }
}
