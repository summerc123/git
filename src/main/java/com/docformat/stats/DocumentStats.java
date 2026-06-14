package com.docformat.stats;

import com.docformat.model.DocumentInfo;
import com.docformat.model.ParagraphInfo;

public class DocumentStats {

    private int totalChars;
    private int charsNoSpace;
    private int chineseChars;
    private int englishWords;
    private int paragraphs;
    private int nonEmptyParagraphs;

    public DocumentStats(DocumentInfo doc) {
        this.paragraphs = doc.paragraphCount();
        for (ParagraphInfo p : doc.getParagraphs()) {
            String text = p.getText();
            if (text == null) continue;

            totalChars += text.length();

            String trimmed = text.trim();
            if (trimmed.isEmpty()) continue;

            nonEmptyParagraphs++;
            String noSpace = trimmed.replaceAll("[\\s\\t\\n\\r]", "");
            charsNoSpace += noSpace.length();

            for (int i = 0; i < trimmed.length(); i++) {
                char c = trimmed.charAt(i);
                if (Character.isIdeographic(c)) {
                    chineseChars++;
                }
            }

            String[] tokens = trimmed.split("[\\s\\p{P}]+");
            for (String token : tokens) {
                if (!token.isEmpty() && token.matches("[a-zA-Z]+")) {
                    englishWords++;
                }
            }
        }
    }

    public void print() {
        System.out.println("========== 文档统计 ==========");
        System.out.println("段落总数:        " + paragraphs);
        System.out.println("非空段落数:      " + nonEmptyParagraphs);
        System.out.println("总字符数(含空格): " + totalChars);
        System.out.println("总字符数(不含空格): " + charsNoSpace);
        System.out.println("中文字符数:      " + chineseChars);
        System.out.println("英文单词数:      " + englishWords);
        System.out.println("==============================");
    }

    public int getTotalChars() { return totalChars; }
    public int getCharsNoSpace() { return charsNoSpace; }
    public int getChineseChars() { return chineseChars; }
    public int getEnglishWords() { return englishWords; }
    public int getParagraphs() { return paragraphs; }
    public int getNonEmptyParagraphs() { return nonEmptyParagraphs; }
}
