package com.docformat.config;

import com.docformat.model.ParagraphInfo.Alignment;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

public class FormatProfile {

    private String bodyFont = "SimSun";
    private double bodyFontSize = 12.0;
    private double bodyLineSpacing = 1.5;
    private int bodyFirstLineIndent = 480;
    private double bodySpacingBefore = 6.0;
    private double bodySpacingAfter = 6.0;

    private HeadingFormat[] headingFormats;

    public FormatProfile() {
        headingFormats = new HeadingFormat[6];
        headingFormats[0] = new HeadingFormat("SimHei", 22, true, Alignment.CENTER, 1.5, 24, 12);
        headingFormats[1] = new HeadingFormat("SimHei", 18, true, Alignment.LEFT, 1.5, 18, 9);
        headingFormats[2] = new HeadingFormat("SimHei", 15, true, Alignment.LEFT, 1.5, 12, 6);
        headingFormats[3] = new HeadingFormat("SimSun", 13, true, Alignment.LEFT, 1.5, 6, 6);
        headingFormats[4] = new HeadingFormat("SimSun", 12, true, Alignment.LEFT, 1.5, 6, 6);
        headingFormats[5] = new HeadingFormat("SimSun", 12, true, Alignment.LEFT, 1.5, 6, 6);
    }

    public static class HeadingFormat {
        private String fontName;
        private double fontSize;
        private boolean bold;
        private Alignment alignment;
        private double lineSpacing;
        private double spacingBefore;
        private double spacingAfter;

        public HeadingFormat() {
            this("SimHei", 22, true, Alignment.CENTER, 1.5, 24, 12);
        }

        public HeadingFormat(String fontName, double fontSize, boolean bold,
                             Alignment alignment, double lineSpacing,
                             double spacingBefore, double spacingAfter) {
            this.fontName = fontName;
            this.fontSize = fontSize;
            this.bold = bold;
            this.alignment = alignment;
            this.lineSpacing = lineSpacing;
            this.spacingBefore = spacingBefore;
            this.spacingAfter = spacingAfter;
        }

        public String getFontName() { return fontName; }
        public void setFontName(String fontName) { this.fontName = fontName; }
        public double getFontSize() { return fontSize; }
        public void setFontSize(double fontSize) { this.fontSize = fontSize; }
        public boolean isBold() { return bold; }
        public void setBold(boolean bold) { this.bold = bold; }
        public Alignment getAlignment() { return alignment; }
        public void setAlignment(Alignment alignment) { this.alignment = alignment; }
        public double getLineSpacing() { return lineSpacing; }
        public void setLineSpacing(double lineSpacing) { this.lineSpacing = lineSpacing; }
        public double getSpacingBefore() { return spacingBefore; }
        public void setSpacingBefore(double spacingBefore) { this.spacingBefore = spacingBefore; }
        public double getSpacingAfter() { return spacingAfter; }
        public void setSpacingAfter(double spacingAfter) { this.spacingAfter = spacingAfter; }
    }

    public String getBodyFont() { return bodyFont; }
    public void setBodyFont(String bodyFont) { this.bodyFont = bodyFont; }
    public double getBodyFontSize() { return bodyFontSize; }
    public void setBodyFontSize(double bodyFontSize) { this.bodyFontSize = bodyFontSize; }
    public double getBodyLineSpacing() { return bodyLineSpacing; }
    public void setBodyLineSpacing(double bodyLineSpacing) { this.bodyLineSpacing = bodyLineSpacing; }
    public int getBodyFirstLineIndent() { return bodyFirstLineIndent; }
    public void setBodyFirstLineIndent(int bodyFirstLineIndent) { this.bodyFirstLineIndent = bodyFirstLineIndent; }
    public double getBodySpacingBefore() { return bodySpacingBefore; }
    public void setBodySpacingBefore(double bodySpacingBefore) { this.bodySpacingBefore = bodySpacingBefore; }
    public double getBodySpacingAfter() { return bodySpacingAfter; }
    public void setBodySpacingAfter(double bodySpacingAfter) { this.bodySpacingAfter = bodySpacingAfter; }

    public HeadingFormat getHeadingFormat(int level) {
        if (level < 1 || level > 6) return null;
        return headingFormats[level - 1];
    }

    public void setHeadingFormat(int level, HeadingFormat fmt) {
        if (level >= 1 && level <= 6) headingFormats[level - 1] = fmt;
    }

    public void saveToFile(Path filePath) throws IOException {
        Properties props = new Properties();
        props.setProperty("body.font", bodyFont);
        props.setProperty("body.fontSize", String.valueOf(bodyFontSize));
        props.setProperty("body.lineSpacing", String.valueOf(bodyLineSpacing));
        props.setProperty("body.firstLineIndent", String.valueOf(bodyFirstLineIndent));
        props.setProperty("body.spacingBefore", String.valueOf(bodySpacingBefore));
        props.setProperty("body.spacingAfter", String.valueOf(bodySpacingAfter));

        for (int i = 0; i < 6; i++) {
            String prefix = "heading." + (i + 1) + ".";
            HeadingFormat hf = headingFormats[i];
            props.setProperty(prefix + "font", hf.fontName);
            props.setProperty(prefix + "fontSize", String.valueOf(hf.fontSize));
            props.setProperty(prefix + "bold", String.valueOf(hf.bold));
            props.setProperty(prefix + "alignment", hf.alignment.name());
            props.setProperty(prefix + "lineSpacing", String.valueOf(hf.lineSpacing));
            props.setProperty(prefix + "spacingBefore", String.valueOf(hf.spacingBefore));
            props.setProperty(prefix + "spacingAfter", String.valueOf(hf.spacingAfter));
        }

        try (OutputStream os = Files.newOutputStream(filePath)) {
            props.store(os, "DocumentAutoFormatter Format Profile");
        }
    }

    public static FormatProfile loadFromFile(Path filePath) throws IOException {
        FormatProfile profile = new FormatProfile();
        if (!Files.exists(filePath)) return profile;

        Properties props = new Properties();
        try (InputStream is = Files.newInputStream(filePath)) {
            props.load(is);
        }

        profile.bodyFont = props.getProperty("body.font", profile.bodyFont);
        profile.bodyFontSize = Double.parseDouble(props.getProperty("body.fontSize", String.valueOf(profile.bodyFontSize)));
        profile.bodyLineSpacing = Double.parseDouble(props.getProperty("body.lineSpacing", String.valueOf(profile.bodyLineSpacing)));
        profile.bodyFirstLineIndent = Integer.parseInt(props.getProperty("body.firstLineIndent", String.valueOf(profile.bodyFirstLineIndent)));
        profile.bodySpacingBefore = Double.parseDouble(props.getProperty("body.spacingBefore", String.valueOf(profile.bodySpacingBefore)));
        profile.bodySpacingAfter = Double.parseDouble(props.getProperty("body.spacingAfter", String.valueOf(profile.bodySpacingAfter)));

        for (int i = 0; i < 6; i++) {
            String prefix = "heading." + (i + 1) + ".";
            HeadingFormat hf = profile.headingFormats[i];
            hf.fontName = props.getProperty(prefix + "font", hf.fontName);
            hf.fontSize = Double.parseDouble(props.getProperty(prefix + "fontSize", String.valueOf(hf.fontSize)));
            hf.bold = Boolean.parseBoolean(props.getProperty(prefix + "bold", String.valueOf(hf.bold)));
            hf.alignment = Alignment.valueOf(props.getProperty(prefix + "alignment", hf.alignment.name()));
            hf.lineSpacing = Double.parseDouble(props.getProperty(prefix + "lineSpacing", String.valueOf(hf.lineSpacing)));
            hf.spacingBefore = Double.parseDouble(props.getProperty(prefix + "spacingBefore", String.valueOf(hf.spacingBefore)));
            hf.spacingAfter = Double.parseDouble(props.getProperty(prefix + "spacingAfter", String.valueOf(hf.spacingAfter)));
        }

        return profile;
    }

    public void print() {
        System.out.println("--- 正文格式 ---");
        System.out.println("  字体: " + bodyFont);
        System.out.println("  字号: " + bodyFontSize + "pt");
        System.out.println("  行距: " + bodyLineSpacing + " 倍");
        System.out.println("  首行缩进: " + (bodyFirstLineIndent / 240) + " 字符");
        System.out.println("  段前间距: " + bodySpacingBefore + "pt");
        System.out.println("  段后间距: " + bodySpacingAfter + "pt");
        System.out.println("--- 标题格式 ---");
        String[] levelNames = {"一", "二", "三", "四", "五", "六"};
        for (int i = 0; i < 6; i++) {
            HeadingFormat hf = headingFormats[i];
            System.out.println("  H" + (i + 1) + "(" + levelNames[i] + "级): " + hf.fontName + " " + (int)hf.fontSize + "pt "
                    + (hf.bold ? "加粗 " : "") + hf.alignment.name());
        }
    }
}
