package com.docformat.model;

import com.docformat.stats.DocumentStats;
import java.util.ArrayList;
import java.util.List;

public class DocumentInfo {
    private List<ParagraphInfo> paragraphs;
    private String fileName;
    private String filePath;

    public DocumentInfo() {
        this.paragraphs = new ArrayList<>();
    }

    public DocumentInfo(String fileName, String filePath) {
        this();
        this.fileName = fileName;
        this.filePath = filePath;
    }

    public List<ParagraphInfo> getParagraphs() { return paragraphs; }
    public void setParagraphs(List<ParagraphInfo> paragraphs) { this.paragraphs = paragraphs; }

    public void addParagraph(ParagraphInfo p) { this.paragraphs.add(p); }

    public String getFileName() { return fileName; }
    public void setFileName(String fileName) { this.fileName = fileName; }
    public String getFilePath() { return filePath; }
    public void setFilePath(String filePath) { this.filePath = filePath; }

    public int paragraphCount() { return paragraphs.size(); }

    public void printStats() {
        new DocumentStats(this).print();
    }

    public void printSummary() {
        System.out.println("文件名: " + fileName);
        System.out.println("路径: " + filePath);
        System.out.println("段落数: " + paragraphs.size());
        System.out.println("--- 前5段预览 ---");
        int show = Math.min(5, paragraphs.size());
        for (int i = 0; i < show; i++) {
            String preview = paragraphs.get(i).getText();
            if (preview.length() > 60) preview = preview.substring(0, 60) + "...";
            System.out.println("  [" + i + "] " + preview);
        }
    }
}
