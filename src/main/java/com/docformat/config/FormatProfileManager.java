package com.docformat.config;

import java.io.IOException;
import java.nio.file.Path;

public class FormatProfileManager {

    private static final String PROFILE_FILE = "format.profile";

    public static FormatProfile load(Path baseDir) {
        Path filePath = baseDir.resolve(PROFILE_FILE);
        try {
            return FormatProfile.loadFromFile(filePath);
        } catch (IOException e) {
            System.out.println("未找到配置文件，使用默认排版参数");
            return new FormatProfile();
        }
    }

    public static void save(Path baseDir, FormatProfile profile) {
        Path filePath = baseDir.resolve(PROFILE_FILE);
        try {
            profile.saveToFile(filePath);
            System.out.println("排版参数已保存到: " + filePath);
        } catch (IOException e) {
            System.err.println("保存配置文件失败: " + e.getMessage());
        }
    }
}
