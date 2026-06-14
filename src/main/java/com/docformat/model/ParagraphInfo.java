package com.docformat.model;

public class ParagraphInfo {
    private String text;
    private String fontName;
    private double fontSize;
    private boolean bold;
    private boolean italic;
    private boolean underline;
    private Alignment alignment;
    private double lineSpacing;
    private double spacingBefore;
    private double spacingAfter;
    private int firstLineIndent;
    private int headingLevel; // 0=正文, 1~6=标题级别, -1=未识别

    public enum Alignment {
        LEFT, CENTER, RIGHT, BOTH, NONE
    }

    public ParagraphInfo() {
        this.text = "";
        this.fontName = "SimSun";
        this.fontSize = 12.0;
        this.bold = false;
        this.italic = false;
        this.underline = false;
        this.alignment = Alignment.NONE;
        this.lineSpacing = 1.0;
        this.spacingBefore = 0.0;
        this.spacingAfter = 0.0;
        this.firstLineIndent = 0;
        this.headingLevel = -1;
    }

    public ParagraphInfo(String text) {
        this();
        this.text = text;
    }

    public String getText() { return text; }
    public void setText(String text) { this.text = text; }
    public String getFontName() { return fontName; }
    public void setFontName(String fontName) { this.fontName = fontName; }
    public double getFontSize() { return fontSize; }
    public void setFontSize(double fontSize) { this.fontSize = fontSize; }
    public boolean isBold() { return bold; }
    public void setBold(boolean bold) { this.bold = bold; }
    public boolean isItalic() { return italic; }
    public void setItalic(boolean italic) { this.italic = italic; }
    public boolean isUnderline() { return underline; }
    public void setUnderline(boolean underline) { this.underline = underline; }
    public Alignment getAlignment() { return alignment; }
    public void setAlignment(Alignment alignment) { this.alignment = alignment; }
    public double getLineSpacing() { return lineSpacing; }
    public void setLineSpacing(double lineSpacing) { this.lineSpacing = lineSpacing; }
    public double getSpacingBefore() { return spacingBefore; }
    public void setSpacingBefore(double spacingBefore) { this.spacingBefore = spacingBefore; }
    public double getSpacingAfter() { return spacingAfter; }
    public void setSpacingAfter(double spacingAfter) { this.spacingAfter = spacingAfter; }
    public int getFirstLineIndent() { return firstLineIndent; }
    public void setFirstLineIndent(int firstLineIndent) { this.firstLineIndent = firstLineIndent; }

    public int getHeadingLevel() { return headingLevel; }
    public void setHeadingLevel(int headingLevel) { this.headingLevel = headingLevel; }
    public boolean isHeading() { return headingLevel >= 1 && headingLevel <= 6; }

    public boolean isEmpty() {
        return text == null || text.trim().isEmpty();
    }
}
