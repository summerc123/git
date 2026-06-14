package com.docformat.reader;

import com.docformat.model.DocumentInfo;
import com.docformat.model.ParagraphInfo;
import com.docformat.model.ParagraphInfo.Alignment;
import org.apache.poi.hwpf.HWPFDocument;
import org.apache.poi.hwpf.model.StyleSheet;
import org.apache.poi.hwpf.usermodel.CharacterRun;
import org.apache.poi.hwpf.usermodel.Paragraph;
import org.apache.poi.hwpf.usermodel.Range;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;

public class DocReader implements DocumentReader {

    @Override
    public DocumentInfo read(String filePath) {
        DocumentInfo docInfo = new DocumentInfo(
                Path.of(filePath).getFileName().toString(), filePath);

        try (var fis = Files.newInputStream(Path.of(filePath));
             HWPFDocument document = new HWPFDocument(fis)) {

            Range range = document.getRange();
            int numParagraphs = range.numParagraphs();

            StyleSheet styleSheet = document.getStyleSheet();

            for (int i = 0; i < numParagraphs; i++) {
                Paragraph para = range.getParagraph(i);
                ParagraphInfo pInfo = new ParagraphInfo();
                pInfo.setText(para.text());

                // 标题级别检测 (通过样式名)
                int styleIndex = para.getStyleIndex();
                if (styleSheet != null) {
                    org.apache.poi.hwpf.model.StyleDescription styleDesc = styleSheet.getStyleDescription(styleIndex);
                    if (styleDesc != null) {
                        String styleName = styleDesc.getName();
                        if (styleName != null) {
                            String lower = styleName.toLowerCase(Locale.ENGLISH).trim();
                            if (lower.startsWith("heading")) {
                                String num = lower.replaceAll("[^\\d]", "");
                                if (!num.isEmpty()) {
                                    try {
                                        int level = Integer.parseInt(num);
                                        if (level >= 1 && level <= 6) pInfo.setHeadingLevel(level);
                                    } catch (NumberFormatException ignored) {}
                                }
                            }
                        }
                    }
                }

                // 对齐方式
                pInfo.setAlignment(mapAlignment(para.getJustification()));

                // 读取格式
                if (para.numCharacterRuns() > 0) {
                    CharacterRun run = para.getCharacterRun(0);
                    if (run.getFontName() != null) {
                        pInfo.setFontName(run.getFontName());
                    }
                    pInfo.setFontSize(run.getFontSize() / 2.0); // HWPF 使用 half-points
                    pInfo.setBold(run.isBold());
                    pInfo.setItalic(run.isItalic());
                    pInfo.setUnderline(run.getUnderlineCode() != 0);
                }

                // 段落间距 (HWPF 使用 twips)
                pInfo.setSpacingBefore(para.getSpacingBefore() / 20.0);
                pInfo.setSpacingAfter(para.getSpacingAfter() / 20.0);

                // 首行缩进 (twips to points)
                int firstLine = para.getFirstLineIndent();
                if (firstLine != 0) {
                    pInfo.setFirstLineIndent(firstLine / 20);
                }

                docInfo.addParagraph(pInfo);
            }

            System.out.println("成功读取 .doc 文件，共 " + docInfo.paragraphCount() + " 段");

        } catch (IOException e) {
            System.err.println("读取 .doc 文件失败: " + e.getMessage());
        }

        return docInfo;
    }

    @Override
    public boolean supports(String filePath) {
        return filePath.toLowerCase(Locale.ENGLISH).endsWith(".doc");
    }

    private Alignment mapAlignment(int justification) {
        return switch (justification) {
            case 0, 1 -> Alignment.LEFT;
            case 2 -> Alignment.CENTER;
            case 3 -> Alignment.RIGHT;
            case 4, 7 -> Alignment.BOTH;
            default -> Alignment.NONE;
        };
    }
}
