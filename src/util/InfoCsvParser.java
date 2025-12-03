
package util;

import model.*;
import exception.InvalidInputException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * Info.csv文件解析器
 * 用于区分并解析CSV文件中的学生信息、咨询信息和咨询师信息
 *
 * @author 系统生成
 * @version 1.0
 * @since 2024-11-22
 */
public class InfoCsvParser {
    private SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm");
    private SimpleDateFormat birthdayFormat = new SimpleDateFormat("yyyy-MM-dd");

    /**
     * 解析Info.csv文件，区分并返回不同类型的数据
     * @param filePath CSV文件路径
     * @return 解析结果对象，包含学生、咨询师和咨询记录列表
     * @throws Exception 解析失败时抛出异常
     */
    public ParseResult parseInfoCsv(String filePath) throws Exception {
        ParseResult result = new ParseResult();
        List<String[]> data = FileUtil.readCsvFile(filePath);

        for (String[] row : data) {
            if (row.length == 0 || row[0].trim().isEmpty()) {
                continue; // 跳过空行
            }

            String type = row[0].trim();

            try {
                switch (type) {
                    case "大学":
                        OwnConsultant ownConsultant = parseOwnConsultant(row);
                        result.addOwnConsultant(ownConsultant);
                        break;
                    case "企业":
                        CompanyConsultant companyConsultant = parseCompanyConsultant(row);
                        result.addCompanyConsultant(companyConsultant);
                        break;
                    case "学生":
                        Student student = parseStudent(row);
                        result.addStudent(student);
                        break;
                    case "咨询记录":
                        ConsultRecord consultRecord = parseConsultRecord(row);
                        result.addConsultRecord(consultRecord);
                        break;
                    default:
                        // 处理没有明确类型标识的数据
                        if (row.length >= 6 && isIdCard(row[0])) {
                            // 可能是咨询师数据，根据第一个字段判断
                            if (row[0].length() == 18) {
                                // 默认为企业咨询师
                                CompanyConsultant consultant = parseCompanyConsultant(row);
                                result.addCompanyConsultant(consultant);
                            }
                        } else if (row.length >= 6 && isStudentNo(row[0])) {
                            // 可能是学生数据
                            Student student1 = parseStudent(row);
                            result.addStudent(student1);
                        }
                        break;
                }
            } catch (Exception e) {
                System.err.println("解析行数据失败: " + String.join(",", row) + ", 错误: " + e.getMessage());
            }
        }

        return result;
    }

    /**
     * 解析大学咨询师数据
     * 格式: 大学,身份证号,姓名,电话,学校,简介
     */
    private OwnConsultant parseOwnConsultant(String[] row) {
        OwnConsultant consultant = new OwnConsultant();
        consultant.setIdCard(row[1].trim());
        consultant.setName(row[2].trim());
        consultant.setPhone(row[3].trim());
        consultant.setUniversity(row[4].trim());
        consultant.setProfile(row.length > 5 ? row[5].trim() : "");
        return consultant;
    }

    /**
     * 解析企业咨询师数据
     * 格式: 企业,身份证号,姓名,电话,公司,简介
     */
    private CompanyConsultant parseCompanyConsultant(String[] row) {
        CompanyConsultant consultant = new CompanyConsultant();
        consultant.setIdCard(row[1].trim());
        consultant.setName(row[2].trim());
        consultant.setPhone(row[3].trim());
        consultant.setCompany(row[4].trim());
        consultant.setProfile(row.length > 5 ? row[5].trim() : "");
        return consultant;
    }

    /**
     * 解析学生数据
     * 格式1: 学生,学号,姓名,性别,学院,电话,生日
     * 格式2: 学号,姓名,性别,学院,电话,生日
     */
    private Student parseStudent(String[] row) {
        // 确定数据格式
        int startIndex = row[0].equals("学生") ? 1 : 0;

        // 使用带参数的构造函数，确保自动生成ID
        Student student = new Student(
            row[startIndex].trim(),
            row[startIndex + 1].trim(),
            row[startIndex + 2].trim(),
            row[startIndex + 3].trim(),
            row[startIndex + 4].trim(),
            row[startIndex + 5].trim()
        );

        return student;
    }

    /**
     * 解析咨询记录数据
     * 格式: 咨询记录,ID,学生姓名,咨询师姓名,咨询室,开始时间,结束时间,问题摘要,结论摘要
     */
    private ConsultRecord parseConsultRecord(String[] row) {
        ConsultRecord record = new ConsultRecord();

        // 设置ID
        try {
            record.setId(Integer.parseInt(row[1].trim()));
        } catch (NumberFormatException e) {
            System.err.println("解析咨询记录ID失败: " + row[1]);
        }

        // 设置学生（仅姓名，实际对象需要在数据加载后关联）
        Student student = new Student();
        student.setName(row[2].trim());
        record.setStudent(student);

        // 设置咨询师（仅姓名，实际对象需要在数据加载后关联）
        Consultant consultant = new CompanyConsultant(); // 临时使用
        consultant.setName(row[3].trim());
        record.setConsultant(consultant);

        // 设置咨询室
        Room room = new Room();
        room.setRoomNo(row[4].trim());
        record.setRoom(room);

        // 设置开始时间
        try {
            if (row.length > 5 && !row[5].trim().isEmpty()) {
                Date startTime = dateFormat.parse(row[5].trim());
                record.setStartTime(startTime);
            }
        } catch (ParseException e) {
            System.err.println("解析咨询开始时间失败: " + row[5]);
        }

        // 设置结束时间
        try {
            if (row.length > 6 && !row[6].trim().isEmpty()) {
                Date endTime = dateFormat.parse(row[6].trim());
                record.setEndTime(endTime);
            }
        } catch (ParseException e) {
            System.err.println("解析咨询结束时间失败: " + row[6]);
        }

        // 设置问题摘要
        try {
            if (row.length > 7 && !row[7].trim().isEmpty()) {
                record.setProblem(row[7].trim());
            }
        } catch (Exception e) {
            System.err.println("解析问题摘要失败: " + (row.length > 7 ? row[7] : "null"));
        }

        // 设置结论摘要
        try {
            if (row.length > 8 && !row[8].trim().isEmpty()) {
                record.setConclusion(row[8].trim());
            }
        } catch (Exception e) {
            System.err.println("解析结论摘要失败: " + (row.length > 8 ? row[8] : "null"));
        }

        return record;
    }

    /**
     * 判断字符串是否为身份证号
     */
    private boolean isIdCard(String str) {
        return str != null && str.matches(
                "^[1-9]\\d{5}(18|19|20)\\d{2}(0[1-9]|1[0-2])(0[1-9]|[12]\\d|3[01])\\d{3}[0-9Xx]$"
        );
    }

    /**
     * 判断字符串是否为学号
     */
    private boolean isStudentNo(String str) {
        return str != null && str.matches("\\d{8,12}");
    }

    /**
     * 解析结果封装类
     */
    public static class ParseResult {
        private List<OwnConsultant> ownConsultants = new ArrayList<>();
        private List<CompanyConsultant> companyConsultants = new ArrayList<>();
        private List<Student> students = new ArrayList<>();
        private List<ConsultRecord> consultRecords = new ArrayList<>();

        public List<OwnConsultant> getOwnConsultants() {
            return ownConsultants;
        }

        public void addOwnConsultant(OwnConsultant consultant) {
            ownConsultants.add(consultant);
        }

        public List<CompanyConsultant> getCompanyConsultants() {
            return companyConsultants;
        }

        public void addCompanyConsultant(CompanyConsultant consultant) {
            companyConsultants.add(consultant);
        }

        public List<Student> getStudents() {
            return students;
        }

        public void addStudent(Student student) {
            students.add(student);
        }

        public List<ConsultRecord> getConsultRecords() {
            return consultRecords;
        }

        public void addConsultRecord(ConsultRecord record) {
            consultRecords.add(record);
        }

        /**
         * 获取所有咨询师（大学咨询师和企业咨询师）
         */
        public List<Consultant> getAllConsultants() {
            List<Consultant> all = new ArrayList<>();
            all.addAll(ownConsultants);
            all.addAll(companyConsultants);
            return all;
        }
    }
}
