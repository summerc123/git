package com.docformat.reader;

import com.docformat.model.DocumentInfo;

public interface DocumentReader {
    DocumentInfo read(String filePath);
    boolean supports(String filePath);
}
