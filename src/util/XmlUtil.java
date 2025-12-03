package util;

import model.*;
import java.text.SimpleDateFormat;
import java.util.List;

/**
 * XML工具类
 * 将咨询记录转换为XML格式
 *
 * @author 你的名字
 * @version 1.0
 * @since 2024-11-22
 */
public class XmlUtil {
    private static final SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm");

    /**
     * 咨询记录列表转XML
     * @param records 咨询记录列表
     * @return 完整的XML字符串
     */
    public static String recordsToXml(List<ConsultRecord> records) {
        StringBuilder sb = new StringBuilder();
        sb.append("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n");
        sb.append("<ConsultRecords>\n");

        for (ConsultRecord record : records) {
            sb.append("  <Record>\n");
            appendXmlElement(sb, "ID", Integer.toString(record.getId()), 4);  // int转String

            if (record.getStudent() != null) {
                sb.append("    <Student>\n");
                appendXmlElement(sb, "Name", record.getStudent().getName(), 6);
                appendXmlElement(sb, "StudentNo", record.getStudent().getStudentNo(), 6);
                sb.append("    </Student>\n");
            }

            if (record.getConsultant() != null) {
                sb.append("    <Consultant>\n");
                appendXmlElement(sb, "Name", record.getConsultant().getName(), 6);
                appendXmlElement(sb, "Type", record.getConsultant().getType(), 6);
                appendXmlElement(sb, "Organization", record.getConsultant().getOrganization(), 6);
                sb.append("    </Consultant>\n");
            }

            if (record.getRoom() != null) {
                sb.append("    <Room>\n");
                appendXmlElement(sb, "RoomNo", record.getRoom().getRoomNo(), 6);
                appendXmlElement(sb, "Campus", record.getRoom().getCampus(), 6);
                sb.append("    </Room>\n");
            }

            appendXmlElement(sb, "StartTime", record.getFormattedStartTime(), 4);
            appendXmlElement(sb, "EndTime", record.getFormattedEndTime(), 4);
            appendXmlElement(sb, "Problem", escapeXml(record.getProblem()), 4);
            appendXmlElement(sb, "Conclusion", escapeXml(record.getConclusion()), 4);

            sb.append("  </Record>\n");
        }

        sb.append("</ConsultRecords>");
        return sb.toString();
    }

    /**
     * 追加XML元素
     */
    private static void appendXmlElement(StringBuilder sb, String tag, String value, int indent) {
        String indentStr = " ".repeat(indent);
        sb.append(indentStr).append("<").append(tag).append(">");
        sb.append(escapeXml(value));
        sb.append("</").append(tag).append(">\n");
    }

    /**
     * XML特殊字符转义
     */
    private static String escapeXml(String value) {
        if (value == null) return "";
        return value.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&apos;");
    }
}