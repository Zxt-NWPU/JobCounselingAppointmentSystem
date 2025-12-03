package model;

import exception.InvalidInputException;

/**
 * 学生实体类
 * 存储学生的基本信息，支持输入验证
 *
 * @author 你的名字
 * @version 1.0
 * @since 2024-11-22
 */
public class Student {
    /**
     * 学生唯一标识符（自动递增数字ID）
     */
    private int id;

    /**
     * 学号，用于学校内部识别
     */
    private String studentNo;

    /**
     * 姓名
     */
    private String name;

    /**
     * 性别（男/女）
     */
    private String gender;

    /**
     * 学院名称
     */
    private String college;

    /**
     * 联系电话
     */
    private String phone;

    /**
     * 出生日期（格式：yyyy-MM-dd）
     */
    private String birthday;

   public Student() {
        this.id = 0;
    }

    /**
     * 带参数构造器，用于实际创建记录时自动分配ID
     * @param studentNo 学号
     * @param name 姓名
     * @param gender 性别
     * @param college 学院
     * @param phone 电话
     * @param birthday 生日
     */
    public Student(String studentNo, String name, String gender,
                   String college, String phone, String birthday) {
        this.id = util.IdGenerator.getInstance().nextStudentId();
        this.studentNo = studentNo;
        this.name = name;
        this.gender = gender;
        this.college = college;
        this.phone = phone;
        this.birthday = birthday;
    }

    /**
     * 全参构造器，用于数据加载
     * @param id 学生ID
     * @param studentNo 学号
     * @param name 姓名
     * @param gender 性别
     * @param college 学院
     * @param phone 电话
     * @param birthday 生日
     */
    public Student(int id, String studentNo, String name, String gender,
                   String college, String phone, String birthday) {
        this.id = id;
        this.studentNo = studentNo;
        this.name = name;
        this.gender = gender;
        this.college = college;
        this.phone = phone;
        this.birthday = birthday;
    }

    // ==================== Getters and Setters ====================

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getStudentNo() { return studentNo; }
    public void setStudentNo(String studentNo) { this.studentNo = studentNo; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getGender() { return gender; }
    public void setGender(String gender) { this.gender = gender; }

    public String getCollege() { return college; }
    public void setCollege(String college) { this.college = college; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getBirthday() { return birthday; }
    public void setBirthday(String birthday) { this.birthday = birthday; }

    // ==================== 验证方法 ====================

    /**
     * 验证学生信息是否有效
     * @throws InvalidInputException 当输入不符合要求时抛出异常
     */
    public void validate() throws InvalidInputException {
        if (studentNo == null || studentNo.trim().isEmpty()) {
            throw new InvalidInputException("学号不能为空");
        }
        if (name == null || name.trim().isEmpty()) {
            throw new InvalidInputException("姓名不能为空");
        }
        if (gender == null || (!gender.equals("男") && !gender.equals("女"))) {
            throw new InvalidInputException("性别必须为'男'或'女'");
        }
        if (college == null || college.trim().isEmpty()) {
            throw new InvalidInputException("学院不能为空");
        }
        if (phone == null || !phone.matches("\\d{11}")) {
            throw new InvalidInputException("联系电话必须为11位数字");
        }
        if (birthday == null || !birthday.matches("\\d{4}-\\d{2}-\\d{2}")) {
            throw new InvalidInputException("生日格式必须为yyyy-MM-dd");
        }
    }

    // ==================== 通用方法 ====================

    @Override
    public String toString() {
        return String.format("Student{id=%d, studentNo='%s', name='%s', gender='%s', college='%s', phone='%s', birthday='%s'}",
                id, studentNo, name, gender, college, phone, birthday);
    }
}