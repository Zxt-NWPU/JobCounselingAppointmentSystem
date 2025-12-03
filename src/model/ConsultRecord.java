package model;

import exception.InvalidInputException;
import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * 咨询记录实体类
 * 存储完整的咨询预约和记录信息
 *
 * @author 你的名字
 * @version 1.0
 * @since 2024-11-22
 */
public class ConsultRecord {
    /**
     * 咨询记录唯一标识符（自动递增数字ID）
     */
    private int id;

    /**
     * 学生对象
     */
    private Student student;

    /**
     * 咨询师对象
     */
    private Consultant consultant;

    /**
     * 咨询室对象
     */
    private Room room;

    /**
     * 咨询开始时间
     */
    private Date startTime;

    /**
     * 咨询结束时间
     */
    private Date endTime;

    /**
     * 咨询问题描述
     */
    private String problem;

    /**
     * 咨询结论
     */
    private String conclusion;

    /**
     * 日期格式化工具
     */
    private SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm");

    /**
     * 无参构造器，自动分配ID
     */
    public ConsultRecord() {
        this.id = util.IdGenerator.getInstance().nextRecordId();
    }

    /**
     * 全参构造器，用于创建预约
     * @param id 记录ID
     * @param student 学生
     * @param consultant 咨询师
     * @param room 咨询室
     * @param startTime 开始时间
     */
    public ConsultRecord(int id, Student student, Consultant consultant, Room room, Date startTime) {
        this.id = id;
        this.student = student;
        this.consultant = consultant;
        this.room = room;
        this.startTime = startTime;
    }

    // ==================== Getters and Setters ====================

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public Student getStudent() { return student; }
    public void setStudent(Student student) { this.student = student; }

    public Consultant getConsultant() { return consultant; }
    public void setConsultant(Consultant consultant) { this.consultant = consultant; }

    public Room getRoom() { return room; }
    public void setRoom(Room room) { this.room = room; }

    public Date getStartTime() { return startTime; }
    public void setStartTime(Date startTime) { this.startTime = startTime; }

    public Date getEndTime() { return endTime; }
    public void setEndTime(Date endTime) { this.endTime = endTime; }

    public String getProblem() { return problem; }
    public void setProblem(String problem) { this.problem = problem; }

    public String getConclusion() { return conclusion; }
    public void setConclusion(String conclusion) { this.conclusion = conclusion; }

    // ==================== 格式化方法 ====================

    /**
     * 获取格式化的开始时间字符串
     * @return yyyy-MM-dd HH:mm格式的时间字符串
     */
    public String getFormattedStartTime() {
        return startTime != null ? dateFormat.format(startTime) : "";
    }

    /**
     * 获取格式化的结束时间字符串
     * @return yyyy-MM-dd HH:mm格式的时间字符串
     */
    public String getFormattedEndTime() {
        return endTime != null ? dateFormat.format(endTime) : "";
    }

    // ==================== 验证方法 ====================

    /**
     * 验证预约信息是否有效
     * @throws InvalidInputException 当预约信息不完整时抛出异常
     */
    public void validateForBooking() throws InvalidInputException {
        if (student == null) {
            throw new InvalidInputException("学生信息不能为空");
        }
        if (consultant == null) {
            throw new InvalidInputException("咨询师信息不能为空");
        }
        if (room == null) {
            throw new InvalidInputException("咨询室信息不能为空");
        }
        if (startTime == null) {
            throw new InvalidInputException("咨询起始时间不能为空");
        }
    }

    /**
     * 验证记录信息是否有效
     * @throws InvalidInputException 当记录信息不完整时抛出异常
     */
    public void validateForRecord() throws InvalidInputException {
        if (problem == null || problem.trim().isEmpty()) {
            throw new InvalidInputException("咨询问题不能为空");
        }
        if (conclusion == null || conclusion.trim().isEmpty()) {
            throw new InvalidInputException("咨询结论不能为空");
        }
        if (endTime == null) {
            throw new InvalidInputException("咨询结束时间不能为空");
        }
        if (startTime != null && endTime.before(startTime)) {
            throw new InvalidInputException("结束时间不能早于开始时间");
        }
    }

    // ==================== 通用方法 ====================

    @Override
    public String toString() {
        return String.format("ConsultRecord{id=%d, student='%s', consultant='%s', room='%s', startTime='%s'}",
                id,
                student != null ? student.getName() : "null",
                consultant != null ? consultant.getName() : "null",
                room != null ? room.getRoomNo() : "null",
                getFormattedStartTime());
    }
}