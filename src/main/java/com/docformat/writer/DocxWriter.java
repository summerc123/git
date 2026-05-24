package com.docformat.writer;

import com.docformat.model.DocumentInfo;
import com.docformat.model.ParagraphInfo;
import com.docformat.model.ParagraphInfo.Alignment;
import org.apache.poi.xwpf.usermodel.*;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;

public class DocxWriter implements DocumentWriter {

    @Override
    public void write(DocumentInfo docInfo, String outputPath) {
        try (XWPFDocument document = new XWPFDocument()) {

            for (ParagraphInfo pInfo : docInfo.getParagraphs()) {
                XWPFParagraph para = document.createParagraph();

                // 设置对齐
                para.setAlignment(mapAlignment(pInfo.getAlignment()));

                // 设置段落间距 (points -> twips 或 points -> lines 百分比)
                if (pInfo.getSpacingBefore() > 0) {
                    para.setSpacingBefore((int) Math.round(pInfo.getSpacingBefore() * 20));
                } else {
                    para.setSpacingBefore(0);
                }

                if (pInfo.getSpacingAfter() > 0) {
                    para.setSpacingAfter((int) Math.round(pInfo.getSpacingAfter() * 20));
                } else {
                    para.setSpacingAfter(0);
                }

                // 行距 (1.5倍 = 360 = 1.5 * 240)
                if (pInfo.getLineSpacing() > 0) {
                    int spacing = (int) Math.round(pInfo.getLineSpacing() * 240);
                    para.setSpacingBetween(spacing);
                }

                // 首行缩进 (twips)
                if (pInfo.getFirstLineIndent() > 0) {
                    para.setIndentationFirstLine(pInfo.getFirstLineIndent());
                }

                // 如果是空段落，直接创建空 run 以便段落结构存在
                if (pInfo.isEmpty()) {
                    para.createRun();
                    continue;
                }

                XWPFRun run = para.createRun();
                run.setText(pInfo.getText());

                String font = pInfo.getFontName() != null ? pInfo.getFontName() : "SimSun";
                run.setFontFamily(font);

                // 字号 (pt -> 半号: 12pt = 24 half-points)
                if (pInfo.getFontSize() > 0) {
                    run.setFontSize((int) Math.round(pInfo.getFontSize()));
                }

                // 样式
                run.setBold(pInfo.isBold());
                run.setItalic(pInfo.isItalic());
                if (pInfo.isUnderline()) {
                    run.setUnderline(UnderlinePatterns.SINGLE);
                }
            }

            try (OutputStream fos = Files.newOutputStream(Path.of(outputPath))) {
                document.write(fos);
            }

            System.out.println("成功保存到: " + outputPath);

        } catch (IOException e) {
            System.err.println("写入文件失败: " + e.getMessage());
        }
    }

    @Override
    public boolean supports(String filePath) {
        return filePath.toLowerCase().endsWith(".docx");
    }

    private ParagraphAlignment mapAlignment(Alignment alignment) {
        return switch (alignment) {
            case LEFT -> ParagraphAlignment.LEFT;
            case CENTER -> ParagraphAlignment.CENTER;
            case RIGHT -> ParagraphAlignment.RIGHT;
            case BOTH -> ParagraphAlignment.BOTH;
            case NONE -> ParagraphAlignment.LEFT;
        };
    }
}
