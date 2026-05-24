package com.docformat.writer;

import com.docformat.model.DocumentInfo;

public class WriterFactory {
    private static final DocxWriter docxWriter = new DocxWriter();

    public static void write(DocumentInfo docInfo, String outputPath) {
        // .doc 输入统一输出为 .docx
        String originalName = docInfo.getFileName();
        if (originalName != null && originalName.toLowerCase().endsWith(".doc")
                && !outputPath.toLowerCase().endsWith(".docx")) {
            System.out.println("注意：.doc 格式将转换为 .docx 保存");
            outputPath = outputPath.replaceAll("(?i)\\.doc$", ".docx");
        }

        if (!outputPath.toLowerCase().endsWith(".docx")) {
            outputPath = outputPath + ".docx";
        }

        docxWriter.write(docInfo, outputPath);
    }
}
