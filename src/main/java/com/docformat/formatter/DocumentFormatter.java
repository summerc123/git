package com.docformat.formatter;

import com.docformat.model.DocumentInfo;
import com.docformat.model.ParagraphInfo;
import com.docformat.model.ParagraphInfo.Alignment;

public class DocumentFormatter {

    private static final String DEFAULT_FONT = "SimSun";
    private static final double DEFAULT_FONT_SIZE = 12.0;
    private static final double LINE_SPACING = 1.5;
    private static final double PARAGRAPH_SPACING = 6.0; // ~0.5 行 (12pt * 0.5 = 6pt)
    private static final int FIRST_LINE_INDENT = 480; // 2个字符缩进 (约 480 twips = 24pt)

    public DocumentInfo format(DocumentInfo docInfo) {
        boolean firstNonEmpty = true;

        for (ParagraphInfo p : docInfo.getParagraphs()) {
            if (p.isEmpty()) continue;

            String text = p.getText().trim();

            // 判断是否为标题：长度 <= 30 且 不包含句末标点
            boolean isTitle = text.length() <= 30
                    && !text.endsWith("。")
                    && !text.endsWith("；")
                    && !text.endsWith("，");

            // 设置字体
            p.setFontName(DEFAULT_FONT);
            p.setFontSize(DEFAULT_FONT_SIZE);

            // 对齐：标题居中，正文两端对齐
            p.setAlignment(isTitle ? Alignment.CENTER : Alignment.BOTH);

            // 行距 1.5 倍
            p.setLineSpacing(LINE_SPACING);

            // 段落间距
            p.setSpacingBefore(PARAGRAPH_SPACING);
            p.setSpacingAfter(PARAGRAPH_SPACING);

            // 正文首行缩进 2 字符（非标题）
            if (!isTitle) {
                p.setFirstLineIndent(FIRST_LINE_INDENT);
            } else {
                p.setFirstLineIndent(0);
            }

            firstNonEmpty = false;
        }

        System.out.println("格式排版完成：字体=宋体 12pt，正文两端对齐/标题居中，1.5倍行距，首行缩进2字符");
        return docInfo;
    }
}
