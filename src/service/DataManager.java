package service;

import model.*;
import exception.InvalidInputException;
import util.FileUtil;
import util.IdGenerator;

import java.io.IOException;
import java.util.*;
import java.util.stream.Collectors;
import java.nio.file.Files;
import java.nio.file.Paths;

/**
 * 数据管理器 - 单例模式
 *
 * <h3>重要规则（ID自动生成版）</h3>
 * <ul>
 *   <li>所有实体必须使用无参构造器创建</li>
 *   <li>CSV文件中不包含ID列</li>
 *   <li>ID在对象创建时自动分配，不可手动设置</li>
 *   <li>无需恢复ID计数器状态</li>
 * </ul>
 */
public class DataManager {
    /** CSV文件统一路径（常量） - 使用相对于项目根目录的路径 */
    public static final String CSV_PATH = "src/Info.csv";

    private static DataManager instance;

    private List<Consultant> consultants = new ArrayList<>();
    private List<Room> rooms = new ArrayList<>();
    private List<Student> students = new ArrayList<>();
    private List<ConsultRecord> records = new ArrayList<>();

    private DataManager() {}

    public static synchronized DataManager getInstance() {
        if (instance == null) {
            instance = new DataManager();
        }
        return instance;
    }

    /**
     * 清空所有数据列表
     * 用于在删除操作后重置内存中的数据状态
     */
    public void clearAllData() {
        consultants.clear();
        rooms.clear();
        students.clear();
        records.clear();
        System.out.println("数据管理器：所有数据列表已清空");
    }

    /**
     * 加载初始数据（使用InfoCsvParser解析）
     * 支持解析学生信息、咨询信息和咨询师信息
     */
    public void loadInitialData() {
        System.out.println("\n========== 开始加载初始数据 ==========");

        try {
            // 使用InfoCsvParser解析CSV文件
            util.InfoCsvParser parser = new util.InfoCsvParser();
            util.InfoCsvParser.ParseResult result = parser.parseInfoCsv(CSV_PATH);

            // 加载咨询师数据
            consultants.addAll(result.getOwnConsultants());
            consultants.addAll(result.getCompanyConsultants());

            System.out.println("✓ 咨询师加载完成，共 " + consultants.size() + " 人");
            System.out.println("  - 大学咨询师: " + result.getOwnConsultants().size() + " 人");
            System.out.println("  - 企业咨询师: " + result.getCompanyConsultants().size() + " 人");

            // 加载学生数据
            students.addAll(result.getStudents());
            System.out.println("✓ 学生加载完成，共 " + students.size() + " 人");

            // 加载咨询记录数据
            records.addAll(result.getConsultRecords());
            System.out.println("✓ 咨询记录加载完成，共 " + records.size() + " 条");

            // 计算当前数据中的最大ID值
            int maxConsultantId = consultants.stream().mapToInt(Consultant::getId).max().orElse(0);
            int maxStudentId = students.stream().mapToInt(Student::getId).max().orElse(0);
            int maxRoomId = rooms.stream().mapToInt(Room::getId).max().orElse(0);
            int maxRecordId = records.stream().mapToInt(ConsultRecord::getId).max().orElse(0);

            System.out.println("当前最大ID值 - 咨询师:" + maxConsultantId + ", 学生:" + maxStudentId + 
                              ", 咨询室:" + maxRoomId + ", 记录:" + maxRecordId);

            // 重置ID计数器，确保新添加的数据ID从最大值+1开始
            IdGenerator.getInstance().restoreIds(maxConsultantId, maxStudentId, maxRoomId, maxRecordId);

            System.out.println("当前ID状态: " + IdGenerator.getInstance().getIdStatus());

        } catch (Exception e) {
            System.err.println("加载数据失败: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // ==================== 查询方法（无需修改） ====================

    public List<Consultant> getAllConsultants() {
        return new ArrayList<>(consultants);
    }

    public Consultant findConsultantByName(String name) {
        return consultants.stream().filter(c -> c.getName().equalsIgnoreCase(name)).findFirst().orElse(null);
    }

    public List<Room> getAllRooms() {
        return new ArrayList<>(rooms);
    }

    public void addRoom(Room room) throws InvalidInputException {
        room.validate();
        rooms.add(room);
    }

    public Room findRoomByNo(String roomNo) {
        return rooms.stream().filter(r -> r.getRoomNo().equalsIgnoreCase(roomNo)).findFirst().orElse(null);
    }

    // ==================== 学生管理（ID自动生成） ====================

    public List<Student> getAllStudents() {
        return new ArrayList<>(students);
    }

    public void addStudent(Student student) throws InvalidInputException {
        student.validate();

        // 检查学号重复（不是检查ID重复）
        if (students.stream().anyMatch(s -> s.getStudentNo().equals(student.getStudentNo()))) {
            throw new InvalidInputException("学号已存在: " + student.getStudentNo());
        }

        students.add(student);  // 学生ID已在构造函数中自动生成

        // 将学生信息写入Info.csv文件
        try {
            String studentInfo = String.format("学生,%s,%s,%s,%s,%s,%s",
                    student.getStudentNo(),
                    student.getName(),
                    student.getGender(),
                    student.getCollege(),
                    student.getPhone(),
                    student.getBirthday());

            FileUtil.appendCsvFile(CSV_PATH, studentInfo);
            System.out.println("学生信息已写入Info.csv文件");
        } catch (Exception e) {
            System.err.println("写入学生信息到Info.csv失败: " + e.getMessage());
        }

        System.out.println("添加学生: " + student);
    }

    public Student findStudentByName(String name) {
        return students.stream().filter(s -> s.getName().equalsIgnoreCase(name)).findFirst().orElse(null);
    }

    /**
     * 模糊查找学生（新增方法）
     * 支持根据学号或姓名关键词进行模糊匹配
     * @param keyword 搜索关键词
     * @return 匹配的学生列表
     */
    public List<Student> searchStudents(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return new ArrayList<>();
        }
        String lowerKeyword = keyword.toLowerCase().trim();
        return students.stream()
                .filter(s -> s.getName().toLowerCase().contains(lowerKeyword)
                        || s.getStudentNo().toLowerCase().contains(lowerKeyword)
                        || s.getCollege().toLowerCase().contains(lowerKeyword))
                .collect(Collectors.toList());
    }

    /**
     * 模糊查找咨询师（新增方法）
     * 支持根据姓名、单位或类型关键词进行模糊匹配
     * @param keyword 搜索关键词
     * @return 匹配的咨询师列表
     */
    public List<Consultant> searchConsultants(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return new ArrayList<>();
        }
        String lowerKeyword = keyword.toLowerCase().trim();
        return consultants.stream()
                .filter(c -> c.getName().toLowerCase().contains(lowerKeyword)
                        || c.getOrganization().toLowerCase().contains(lowerKeyword)
                        || c.getType().toLowerCase().contains(lowerKeyword))
                .collect(Collectors.toList());
    }

    // ==================== 咨询记录管理（ID自动生成） ====================

    public List<ConsultRecord> getAllRecords() {
        return new ArrayList<>(records);
    }

    public void addRecord(ConsultRecord record) throws InvalidInputException {
        record.validateForBooking();

        // 检查预约时间冲突
        checkTimeConflict(record);

        records.add(record);  // 记录ID已在构造函数中自动生成

        // 将咨询记录信息写入Info.csv文件
        try {
            String recordInfo = String.format("咨询记录,%d,%s,%s,%s,%s,%s,%s,%s",
                    record.getId(),
                    record.getStudent() != null ? record.getStudent().getName() : "",
                    record.getConsultant() != null ? record.getConsultant().getName() : "",
                    record.getRoom() != null ? record.getRoom().getRoomNo() : "",
                    record.getFormattedStartTime(),
                    record.getFormattedEndTime(),
                    record.getProblem() != null ? record.getProblem().replace(",", "_") : "",
                    record.getConclusion() != null ? record.getConclusion().replace(",", "_") : "");

            FileUtil.appendCsvFile(CSV_PATH, recordInfo);
            System.out.println("咨询记录已写入Info.csv文件");
        } catch (Exception e) {
            System.err.println("写入咨询记录到Info.csv失败: " + e.getMessage());
        }

        System.out.println("添加咨询记录: " + record);
    }

    /**
     * 检查预约时间冲突
     * @param newRecord 新的咨询记录
     * @throws InvalidInputException 如果存在时间冲突
     */
    private void checkTimeConflict(ConsultRecord newRecord) throws InvalidInputException {
        for (ConsultRecord existingRecord : records) {
            // 检查咨询师或咨询室是否有时间冲突
            if (hasTimeConflict(newRecord, existingRecord)) {
                String conflictType = "";
                if (newRecord.getConsultant() != null && existingRecord.getConsultant() != null && 
                    newRecord.getConsultant().getId() == existingRecord.getConsultant().getId()) {
                    conflictType = "咨询师 " + newRecord.getConsultant().getName();
                } else if (newRecord.getRoom() != null && existingRecord.getRoom() != null && 
                          newRecord.getRoom().getId() == existingRecord.getRoom().getId()) {
                    conflictType = "咨询室 " + newRecord.getRoom().getRoomNo();
                }

                throw new InvalidInputException(String.format(
                    "预约时间冲突！%s 在 %s 已有预约。"+
"请选择其他时间。",
                    conflictType,
                    existingRecord.getFormattedStartTime() + " - " + existingRecord.getFormattedEndTime()
                ));
            }
        }
    }

    /**
     * 判断两个咨询记录是否有时间冲突
     * @param record1 第一个咨询记录
     * @param record2 第二个咨询记录
     * @return 如果有时间冲突返回true，否则返回false
     */
    private boolean hasTimeConflict(ConsultRecord record1, ConsultRecord record2) {
        // 如果是同一个记录，不算冲突
        if (record1.getId() == record2.getId()) {
            return false;
        }

        // 检查是否是同一个咨询师或同一个咨询室
        boolean sameConsultant = record1.getConsultant() != null && record2.getConsultant() != null && 
                               record1.getConsultant().getId() == record2.getConsultant().getId();
        boolean sameRoom = record1.getRoom() != null && record2.getRoom() != null && 
                          record1.getRoom().getId() == record2.getRoom().getId();

        // 如果不是同一个咨询师且不是同一个咨询室，则没有冲突
        if (!sameConsultant && !sameRoom) {
            return false;
        }

        // 检查时间是否有重叠
        Date start1 = record1.getStartTime();
        Date end1 = record1.getEndTime();
        Date start2 = record2.getStartTime();
        Date end2 = record2.getEndTime();

        // 如果任一记录的结束时间为空，则假设咨询时长为2小时
        if (end1 == null) {
            end1 = new Date(start1.getTime() + 2 * 60 * 60 * 1000); // 2小时后
        }
        if (end2 == null) {
            end2 = new Date(start2.getTime() + 2 * 60 * 60 * 1000); // 2小时后
        }

        // 时间重叠判断：开始时间在另一个时间段内，或者时间段包含另一个时间段
        return (start1.before(end2) && end1.after(start2));
    }

    public ConsultRecord findRecordById(int id) {
        return records.stream().filter(r -> r.getId() == id).findFirst().orElse(null);
    }

    public ConsultRecord findRecordById(String idStr) {
        try { return findRecordById(Integer.parseInt(idStr)); }
        catch (NumberFormatException e) { return null; }
    }

    public void updateRecord(ConsultRecord record) throws InvalidInputException {
        record.validateForRecord();
        for (int i = 0; i < records.size(); i++) {
            if (records.get(i).getId() == record.getId()) {
                records.set(i, record);

                // 更新CSV文件中的咨询记录（替换而非追加）
                try {
                    // 读取所有行
                    List<String> lines = Files.readAllLines(Paths.get(CSV_PATH));
                    List<String> updatedLines = new ArrayList<>();
                    boolean recordUpdated = false;

                    // 处理每一行
                    for (String line : lines) {
                        String trimmedLine = line.trim();
                        if (trimmedLine.isEmpty()) {
                            updatedLines.add(line);
                            continue;
                        }

                        // 替换中文逗号为英文逗号以便处理
                        String processedLine = trimmedLine.replace("，", ",");
                        String[] parts = processedLine.split(",", -1);

                        // 如果是咨询记录且ID匹配，则替换
                        if (parts.length >= 2 && parts[0].equals("咨询记录")) {
                            try {
                                int recordId = Integer.parseInt(parts[1].trim());
                                if (recordId == record.getId()) {
                                    // 构建新的记录行
                                    String newRecordInfo = String.format("咨询记录,%d,%s,%s,%s,%s,%s,%s,%s",
                                            record.getId(),
                                            record.getStudent() != null ? record.getStudent().getName() : "",
                                            record.getConsultant() != null ? record.getConsultant().getName() : "",
                                            record.getRoom() != null ? record.getRoom().getRoomNo() : "",
                                            record.getFormattedStartTime(),
                                            record.getFormattedEndTime(),
                                            record.getProblem() != null ? record.getProblem().replace(",", "_") : "",
                                            record.getConclusion() != null ? record.getConclusion().replace(",", "_") : "");
                                    updatedLines.add(newRecordInfo);
                                    recordUpdated = true;
                                    continue;
                                }
                            } catch (NumberFormatException e) {
                                // 忽略解析错误，继续处理下一行
                            }
                        }

                        // 保留不匹配的行
                        updatedLines.add(line);
                    }

                    // 如果没有找到匹配的记录，则追加新记录
                    if (!recordUpdated) {
                        String newRecordInfo = String.format("咨询记录,%d,%s,%s,%s,%s,%s,%s,%s",
                                record.getId(),
                                record.getStudent() != null ? record.getStudent().getName() : "",
                                record.getConsultant() != null ? record.getConsultant().getName() : "",
                                record.getRoom() != null ? record.getRoom().getRoomNo() : "",
                                record.getFormattedStartTime(),
                                record.getFormattedEndTime(),
                                record.getProblem() != null ? record.getProblem().replace(",", "_") : "",
                                record.getConclusion() != null ? record.getConclusion().replace(",", "_") : "");
                        updatedLines.add(newRecordInfo);
                    }

                    // 将更新后的内容写回文件
                    Files.write(Paths.get(CSV_PATH), updatedLines);
                    System.out.println("咨询记录已更新并写入Info.csv文件");
                } catch (Exception e) {
                    System.err.println("更新咨询记录到Info.csv失败: " + e.getMessage());
                    e.printStackTrace();
                }

                System.out.println("更新咨询记录: ID=" + record.getId());
                return;
            }
        }
        throw new InvalidInputException("未找到记录ID: " + record.getId());
    }

    // ==================== 数据导出（无需修改） ====================

    public void exportRecordsAsJson(String filePath) throws Exception {
        try {
            System.out.println("准备导出JSON文件到: " + filePath);
            System.out.println("当前记录数量: " + records.size());
            
            if (records.isEmpty()) {
                throw new Exception("没有可导出的咨询记录");
            }
            
            String json = util.JsonUtil.recordsToJson(records);
            System.out.println("JSON生成成功，长度: " + json.length());
            
            // 确保目录存在
            java.io.File file = new java.io.File(filePath);
            java.io.File parentDir = file.getParentFile();
            if (parentDir != null && !parentDir.exists()) {
                parentDir.mkdirs();
                System.out.println("创建目录: " + parentDir.getAbsolutePath());
            }
            
            FileUtil.writeTextFile(filePath, json);
            System.out.println("JSON文件导出成功: " + filePath);
        } catch (Exception e) {
            System.err.println("导出JSON文件失败: " + e.getMessage());
            e.printStackTrace();
            throw new Exception("导出JSON文件失败: " + e.getMessage());
        }
    }

    public void exportRecordsAsXml(String filePath) throws Exception {
        String xml = util.XmlUtil.recordsToXml(records);
        FileUtil.writeTextFile(filePath, xml);
    }

    public void exportRecordsAsTxt(String filePath) throws Exception {
        StringBuilder sb = new StringBuilder();
        sb.append("ID,学生姓名,咨询师姓名,咨询师类型,咨询室编号,开始时间,结束时间,问题,结论\n");
        for (ConsultRecord r : records) {
            sb.append(String.format("%d,%s,%s,%s,%s,%s,%s,%s,%s\n",
                    r.getId(),
                    r.getStudent() != null ? r.getStudent().getName() : "",
                    r.getConsultant() != null ? r.getConsultant().getName() : "",
                    r.getConsultant() != null ? r.getConsultant().getType() : "",
                    r.getRoom() != null ? r.getRoom().getRoomNo() : "",
                    r.getFormattedStartTime(),
                    r.getFormattedEndTime(),
                    r.getProblem() != null ? r.getProblem().replace(",", "_") : "",
                    r.getConclusion() != null ? r.getConclusion().replace(",", "_") : ""
            ));
        }
        FileUtil.writeTextFile(filePath, sb.toString());
    }

    // ==================== 学生删除功能 ====================


    /**
     * 从Info.csv文件中删除指定学号的学生记录
     * @param studentNo 要删除的学生学号
     * @throws IOException 文件操作失败时抛出
     */
    public void removeStudentFromCsv(String studentNo) throws IOException {
        List<String> lines = Files.readAllLines(Paths.get(CSV_PATH));

        // 过滤掉要删除的学生记录
        List<String> updatedLines = lines.stream()
                .filter(line -> {
                    String trimmedLine = line.trim();
                    if (trimmedLine.isEmpty()) return true; // 保留空行

                    // 替换中文逗号为英文逗号以便处理
                    String processedLine = trimmedLine.replace("，", ",");
                    String[] parts = processedLine.split(",");

                    // 如果是学生记录且学号匹配，则过滤掉（不保留）
                    if (parts.length >= 2 && (parts[0].equals("学生") || parts[0].startsWith("学生"))) {
                        int startIndex = parts[0].equals("学生") ? 1 : 0;
                        if (startIndex < parts.length && parts[startIndex].trim().equals(studentNo)) {
                            return false; // 不保留此行
                        }
                    }

                    return true; // 保留其他所有行
                })
                .collect(java.util.stream.Collectors.toList());

        // 将更新后的内容写回文件
        Files.write(Paths.get(CSV_PATH), updatedLines);
    }
}