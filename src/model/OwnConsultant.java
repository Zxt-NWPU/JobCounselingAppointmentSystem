package model;

/**
 * 大学咨询师类
 * 继承自Consultant，表示学校内部的咨询师
 *
 * @author 你的名字
 * @version 1.0
 * @since 2024-11-22
 */
public class OwnConsultant extends Consultant {
    /**
     * 所在学校名称
     */
    private String university;

    /**
     * 无参构造器，自动分配ID
     */
    public OwnConsultant() {
        super();
    }

    /**
     * 全参构造器，用于数据加载
     * @param id 咨询师ID
     * @param idCard 身份证号
     * @param name 姓名
     * @param phone 联系电话
     * @param university 所在学校
     * @param profile 个人简介
     */
    public OwnConsultant(int id, String idCard, String name, String phone, String university, String profile) {
        super(id, idCard, name, phone, profile);
        this.university = university;
    }

    /**
     * 获取所在学校
     * @return 学校名称
     */
    public String getUniversity() {
        return university;
    }

    /**
     * 设置所在学校
     * @param university 学校名称
     */
    public void setUniversity(String university) {
        this.university = university;
    }

    @Override
    public String getType() {
        return "大学咨询师";
    }

    @Override
    public String getOrganization() {
        return university;
    }

    @Override
    public String toString() {
        return String.format("OwnConsultant{university='%s', %s}", university, super.toString());
    }
}