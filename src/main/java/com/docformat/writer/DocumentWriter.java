package com.docformat.writer;

import com.docformat.model.DocumentInfo;

public interface DocumentWriter {
    void write(DocumentInfo docInfo, String outputPath);
    boolean supports(String filePath);
}
