package com.docformat.formatter;

import com.docformat.config.FormatProfile;
import com.docformat.config.FormatProfile.HeadingFormat;
import com.docformat.model.DocumentInfo;
import com.docformat.model.ParagraphInfo;
import com.docformat.model.ParagraphInfo.Alignment;

public class DocumentFormatter {

    public DocumentInfo format(DocumentInfo docInfo) {
        return format(docInfo, new FormatProfile());
    }

    public DocumentInfo format(DocumentInfo docInfo, FormatProfile profile) {
        for (ParagraphInfo p : docInfo.getParagraphs()) {
            if (p.isEmpty()) continue;

            if (p.isHeading()) {
                applyHeadingFormat(p, profile.getHeadingFormat(p.getHeadingLevel()));
            } else if (p.getHeadingLevel() == -1) {
                String text = p.getText().trim();
                boolean looksLikeTitle = text.length() <= 30
                        && !text.endsWith("。")
                        && !text.endsWith("；")
                        && !text.endsWith("，");
                if (looksLikeTitle) {
                    HeadingFormat hf = profile.getHeadingFormat(1);
                    HeadingFormat adapted = new HeadingFormat(
                            hf.getFontName(), hf.getFontSize(), hf.isBold(),
                            Alignment.CENTER, hf.getLineSpacing(),
                            hf.getSpacingBefore(), hf.getSpacingAfter()
                    );
                    applyHeadingFormat(p, adapted);
                } else {
                    applyBodyFormat(p, profile);
                }
            } else {
                applyBodyFormat(p, profile);
            }
        }

        System.out.println("格式排版完成（使用自定义配置）");
        return docInfo;
    }

    private void applyBodyFormat(ParagraphInfo p, FormatProfile profile) {
        p.setFontName(profile.getBodyFont());
        p.setFontSize(profile.getBodyFontSize());
        p.setAlignment(Alignment.BOTH);
        p.setLineSpacing(profile.getBodyLineSpacing());
        p.setSpacingBefore(profile.getBodySpacingBefore());
        p.setSpacingAfter(profile.getBodySpacingAfter());
        p.setFirstLineIndent(profile.getBodyFirstLineIndent());
    }

    private void applyHeadingFormat(ParagraphInfo p, HeadingFormat hf) {
        p.setFontName(hf.getFontName());
        p.setFontSize(hf.getFontSize());
        p.setBold(hf.isBold());
        p.setAlignment(hf.getAlignment());
        p.setLineSpacing(hf.getLineSpacing());
        p.setSpacingBefore(hf.getSpacingBefore());
        p.setSpacingAfter(hf.getSpacingAfter());
        p.setFirstLineIndent(0);
    }
}
