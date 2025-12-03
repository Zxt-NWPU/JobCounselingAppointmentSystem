package util;

import model.*;
import java.text.SimpleDateFormat;
import java.util.List;
import java.util.stream.Collectors;

/**
 * JSON工具类
 * 将Java对象转换为JSON格式字符串
 *
 * @author 你的名字
 * @version 1.0
 * @since 2024-11-22
 */
public class JsonUtil {
    private static final SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm");

    /**
     * 通用对象转JSON方法
     * @param obj 任意对象
     * @return JSON字符串
     */
    public static String toJson(Object obj) {
        if (obj instanceof Consultant) {
            return consultantToJson((Consultant) obj);
        } else if (obj instanceof Student) {
            return studentToJson((Student) obj);
        } else if (obj instanceof Room) {
            return roomToJson((Room) obj);
        } else if (obj instanceof ConsultRecord) {
            return recordToJson((ConsultRecord) obj);
        }
        return "{}";
    }

    /**
     * 咨询师转JSON
     */
    public static String consultantToJson(Consultant c) {
        // 处理null咨询师对象
        if (c == null) {
            return "{\"error\": \"咨询师对象为null\"}";
        }
        
        try {
            StringBuilder sb = new StringBuilder();
            sb.append("{");
        appendJsonField(sb, "id", c.getId(), true, true);  // int类型，不加引号
        appendJsonField(sb, "name", c.getName(), false, false);
        appendJsonField(sb, "idCard", c.getIdCard(), false, false);
        appendJsonField(sb, "phone", c.getPhone(), false, false);
        appendJsonField(sb, "profile", c.getProfile(), false, false);
        appendJsonField(sb, "type", c.getType(), false, false);
            appendJsonField(sb, "organization", c.getOrganization(), false, false);
            sb.append("}");
            return sb.toString();
        } catch (Exception e) {
            System.err.println("转换咨询师信息为JSON时出错: " + e.getMessage());
            return "{\"error\": \"转换咨询师信息为JSON时出错: " + e.getMessage().replace("\"", "\\\"") + "\"}";
        }
    }

    /**
     * 学生转JSON
     */
    public static String studentToJson(Student s) {
        // 处理null学生对象
        if (s == null) {
            return "{\"error\": \"学生对象为null\"}";
        }
        
        try {
            StringBuilder sb = new StringBuilder();
            sb.append("{");
        appendJsonField(sb, "id", s.getId(), true, true);
        appendJsonField(sb, "studentNo", s.getStudentNo(), false, false);
        appendJsonField(sb, "name", s.getName(), false, false);
        appendJsonField(sb, "gender", s.getGender(), false, false);
        appendJsonField(sb, "college", s.getCollege(), false, false);
        appendJsonField(sb, "phone", s.getPhone(), false, false);
            appendJsonField(sb, "birthday", s.getBirthday(), false, false);
            sb.append("}");
            return sb.toString();
        } catch (Exception e) {
            System.err.println("转换学生信息为JSON时出错: " + e.getMessage());
            return "{\"error\": \"转换学生信息为JSON时出错: " + e.getMessage().replace("\"", "\\\"") + "\"}";
        }
    }

    /**
     * 咨询室转JSON
     */
    public static String roomToJson(Room r) {
        // 处理null咨询室对象
        if (r == null) {
            return "{\"error\": \"咨询室对象为null\"}";
        }
        
        try {
            StringBuilder sb = new StringBuilder();
            sb.append("{");
        appendJsonField(sb, "id", r.getId(), true, true);
        appendJsonField(sb, "roomNo", r.getRoomNo(), false, false);
        appendJsonField(sb, "campus", r.getCampus(), false, false);
        appendJsonField(sb, "building", r.getBuilding(), false, false);
            appendJsonField(sb, "roomNumber", r.getRoomNumber(), false, false);
            sb.append("}");
            return sb.toString();
        } catch (Exception e) {
            System.err.println("转换咨询室信息为JSON时出错: " + e.getMessage());
            return "{\"error\": \"转换咨询室信息为JSON时出错: " + e.getMessage().replace("\"", "\\\"") + "\"}";
        }
    }

    /**
     * 咨询记录转JSON
     */
    public static String recordToJson(ConsultRecord r) {
        // 处理null记录
        if (r == null) {
            return "{\"error\": \"咨询记录为null\"}";
        }
        
        try {
            StringBuilder sb = new StringBuilder();
            sb.append("{");
            appendJsonField(sb, "id", r.getId(), true, true);

        if (r.getStudent() != null) {
            appendJsonField(sb, "student", studentToJson(r.getStudent()), false, true);
        }
        if (r.getConsultant() != null) {
            appendJsonField(sb, "consultant", consultantToJson(r.getConsultant()), false, true);
        }
        if (r.getRoom() != null) {
            appendJsonField(sb, "room", roomToJson(r.getRoom()), false, true);
        }

        appendJsonField(sb, "startTime", r.getStartTime() != null ? dateFormat.format(r.getStartTime()) : "", false, false);
        appendJsonField(sb, "endTime", r.getEndTime() != null ? dateFormat.format(r.getEndTime()) : "", false, false);
            appendJsonField(sb, "problem", r.getProblem() != null ? r.getProblem() : "", false, false);
            appendJsonField(sb, "conclusion", r.getConclusion() != null ? r.getConclusion() : "", false, false);
            sb.append("}");
            return sb.toString();
        } catch (Exception e) {
            System.err.println("转换咨询记录为JSON时出错: " + e.getMessage());
            return "{\"error\": \"转换咨询记录为JSON时出错: " + e.getMessage().replace("\"", "\\\"") + "\"}";
        }
    }

    /**
     * 咨询记录列表转JSON
     */
    public static String recordsToJson(List<ConsultRecord> records) {
        if (records == null || records.isEmpty()) {
            return "[]";
        }
        
        try {
            return records.stream()
                    .filter(record -> record != null)  // 过滤掉null记录
                    .map(JsonUtil::recordToJson)
                    .collect(Collectors.joining(",\n  ", "[\n  ", "\n]"));
        } catch (Exception e) {
            System.err.println("生成JSON时出错: " + e.getMessage());
            e.printStackTrace();
            return "[{\"error\": \"生成JSON时出错: " + e.getMessage().replace("\"", "\\\"") + "\"}]";
        }
    }

    /**
     * 追加JSON字段到StringBuilder
     * @param sb StringBuilder对象
     * @param key 字段名
     * @param value 字段值
     * @param isFirst 是否为第一个字段
     * @param isNumber 是否为数字类型（不加引号）
     */
    private static void appendJsonField(StringBuilder sb, String key, Object value, boolean isFirst, boolean isNumber) {
        if (!isFirst) {
            sb.append(", ");
        }
        sb.append("\"").append(key).append("\": ");

        // 处理null值
        if (value == null) {
            sb.append("null");
            return;
        }

        if (isNumber) {
            sb.append(value);  // 数字类型直接输出
        } else {
            String strValue = value.toString();
            if (strValue.startsWith("{") || strValue.startsWith("[")) {
                sb.append(strValue);  // 嵌套对象或数组
            } else {
                // 字符串需要转义
                String escapedValue = strValue.replace("\\", "\\\\")
                        .replace("\"", "\\\"")
                        .replace("\n", "\\n")
                        .replace("\r", "\\r");
                sb.append("\"").append(escapedValue).append("\"");
            }
        }
    }
}