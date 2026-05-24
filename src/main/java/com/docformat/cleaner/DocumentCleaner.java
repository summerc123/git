package com.docformat.cleaner;

import com.docformat.model.DocumentInfo;
import com.docformat.model.ParagraphInfo;

import java.util.Iterator;
import java.util.List;

public class DocumentCleaner {

    public DocumentInfo clean(DocumentInfo docInfo) {
        List<ParagraphInfo> paragraphs = docInfo.getParagraphs();

        // 第一步：清理每个段落的文本
        for (ParagraphInfo p : paragraphs) {
            String text = p.getText();
            if (text != null) {
                text = text.trim();
                // 合并连续空格为单个空格
                text = text.replaceAll("[ \t]+", " ");
                p.setText(text);
            }
        }

        // 第二步：移除文档开头的连续空段落
        removeLeadingEmptyParagraphs(paragraphs);

        // 第三步：移除文档结尾的连续空段落
        removeTrailingEmptyParagraphs(paragraphs);

        // 第四步：合并连续的多个空段落为单个空段落
        collapseConsecutiveEmptyParagraphs(paragraphs);

        System.out.println("清理完成：合并空格、去除首尾空行、压缩连续空行");
        return docInfo;
    }

    private void removeLeadingEmptyParagraphs(List<ParagraphInfo> paragraphs) {
        Iterator<ParagraphInfo> it = paragraphs.iterator();
        while (it.hasNext()) {
            if (it.next().isEmpty()) {
                it.remove();
            } else {
                break;
            }
        }
    }

    private void removeTrailingEmptyParagraphs(List<ParagraphInfo> paragraphs) {
        for (int i = paragraphs.size() - 1; i >= 0; i--) {
            if (paragraphs.get(i).isEmpty()) {
                paragraphs.remove(i);
            } else {
                break;
            }
        }
    }

    private void collapseConsecutiveEmptyParagraphs(List<ParagraphInfo> paragraphs) {
        boolean previousWasEmpty = false;
        Iterator<ParagraphInfo> it = paragraphs.iterator();
        while (it.hasNext()) {
            if (it.next().isEmpty()) {
                if (previousWasEmpty) {
                    it.remove();
                } else {
                    previousWasEmpty = true;
                }
            } else {
                previousWasEmpty = false;
            }
        }
    }
}
