package util;

import java.io.*;
import java.nio.file.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

/**
 * 文件操作工具类
 * 提供CSV和文本文件的读写功能
 *
 * @author 你的名字
 * @version 1.0
 * @since 2024-11-22
 */
public class FileUtil {
    /**
     * 读取CSV文件并解析为字符串数组列表
     * 每行数据转换为一个String[]数组
     * 支持中文逗号和英文逗号的混合使用
     *
     * @param filePath CSV文件路径
     * @return 解析后的数据列表，文件不存在返回空列表
     * @throws IOException 读取文件失败时抛出
     */
    public static List<String[]> readCsvFile(String filePath) throws IOException {
        List<String[]> result = new ArrayList<>();
        Path path = Paths.get(filePath);

        if (!Files.exists(path)) {
            System.err.println("文件不存在：" + filePath);
            return result;
        }

        List<String> lines = Files.readAllLines(path);
        System.out.println("读取文件共 " + lines.size() + " 行");

        for (int i = 0; i < lines.size(); i++) {
            String line = lines.get(i).trim();
            if (!line.isEmpty()) {
                // 先将中文逗号替换为英文逗号，再进行分割
                line = line.replace("，", ",");
                String[] data = line.split(",", -1);  // -1表示保留空值
                for (int j = 0; j < data.length; j++) {
                    data[j] = data[j].trim();
                }
                result.add(data);
                System.out.println("解析第 " + (i + 1) + " 行: " + Arrays.toString(data));
            }
        }
        return result;
    }

    /**
     * 写入文本文件（覆盖模式）
     * @param filePath 目标文件路径
     * @param content 文件内容
     * @throws IOException 写入失败时抛出
     */
    public static void writeTextFile(String filePath, String content) throws IOException {
        if (filePath == null || filePath.trim().isEmpty()) {
            throw new IOException("文件路径不能为空");
        }
        
        if (content == null) {
            content = "";
        }
        
        try {
            Path path = Paths.get(filePath);
            
            // 确保父目录存在
            Path parentDir = path.getParent();
            if (parentDir != null && !Files.exists(parentDir)) {
                Files.createDirectories(parentDir);
                System.out.println("创建目录: " + parentDir);
            }
            
            // 写入文件
            Files.write(path, content.getBytes(StandardCharsets.UTF_8),
                    StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
                    
            System.out.println("成功写入文件: " + path + ", 大小: " + content.length() + " 字节");
        } catch (Exception e) {
            System.err.println("写入文件失败: " + e.getMessage());
            throw new IOException("写入文件失败: " + e.getMessage(), e);
        }
    }

    /**
     * 追加文本到文件末尾
     * @param filePath 目标文件路径
     * @param content 追加内容
     * @throws IOException 写入失败时抛出
     */
    public static void appendTextFile(String filePath, String content) throws IOException {
        Path path = Paths.get(filePath);
        Files.write(path, content.getBytes(StandardCharsets.UTF_8),
                StandardOpenOption.CREATE, StandardOpenOption.APPEND);
    }
    
    /**
     * 追加CSV格式数据到文件末尾
     * @param filePath 目标文件路径
     * @param content CSV格式数据
     * @throws IOException 写入失败时抛出
     */
    public static void appendCsvFile(String filePath, String content) throws IOException {
        appendTextFile(filePath, content + "\n");
    }
}