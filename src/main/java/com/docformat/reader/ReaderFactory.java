package com.docformat.reader;

import com.docformat.model.DocumentInfo;

import java.util.ArrayList;
import java.util.List;

public class ReaderFactory {
    private static final List<DocumentReader> readers = new ArrayList<>();

    static {
        readers.add(new DocxReader());
        readers.add(new DocReader());
    }

    public static DocumentReader getReader(String filePath) {
        for (DocumentReader reader : readers) {
            if (reader.supports(filePath)) {
                return reader;
            }
        }
        return null;
    }

    public static DocumentInfo read(String filePath) {
        DocumentReader reader = getReader(filePath);
        if (reader == null) {
            throw new IllegalArgumentException("不支持的文件格式: " + filePath);
        }
        return reader.read(filePath);
    }
}
