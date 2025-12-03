package model;

import util.IdGenerator;

/**
 * 咨询师抽象基类
 * 定义咨询师通用属性和行为
 *
 * @author 你的名字
 * @version 1.0
 * @since 2024-11-22
 */
public abstract class Consultant {
    /**
     * 咨询师唯一标识符（自动递增数字ID）
     */
    protected int id;

    /**
     * 身份证号，用于实名认证
     */
    protected String idCard;

    /**
     * 姓名
     */
    protected String name;

    /**
     * 联系电话
     */
    protected String phone;

    /**
     * 个人简介
     */
    protected String profile;

    /**
     * 无参构造器，自动分配ID
     */
    public Consultant() {
        this.id = IdGenerator.getInstance().nextConsultantId();
    }

    /**
     * 全参构造器，用于从数据文件加载
     * @param id 咨询师ID
     * @param idCard 身份证号
     * @param name 姓名
     * @param phone 联系电话
     * @param profile 个人简介
     */
    public Consultant(int id, String idCard, String name, String phone, String profile) {
        this.id = id;
        this.idCard = idCard;
        this.name = name;
        this.phone = phone;
        this.profile = profile;
    }

    // ==================== Getters and Setters ====================

    /**
     * 获取咨询师ID
     * @return 数字类型的ID
     */
    public int getId() {
        return id;
    }

    /**
     * 设置咨询师ID（加载数据时使用）
     * @param id 咨询师ID
     */
    public void setId(int id) {
        this.id = id;
    }

    /**
     * 获取身份证号
     */
    public String getIdCard() {
        return idCard;
    }

    /**
     * 设置身份证号
     */
    public void setIdCard(String idCard) {
        this.idCard = idCard;
    }

    /**
     * 获取姓名
     */
    public String getName() {
        return name;
    }

    /**
     * 设置姓名
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * 获取联系电话
     */
    public String getPhone() {
        return phone;
    }

    /**
     * 设置联系电话
     */
    public void setPhone(String phone) {
        this.phone = phone;
    }

    /**
     * 获取个人简介
     */
    public String getProfile() {
        return profile;
    }

    /**
     * 设置个人简介
     */
    public void setProfile(String profile) {
        this.profile = profile;
    }

    // ==================== 抽象方法 ====================

    /**
     * 获取咨询师类型（大学或企业）
     * @return 咨询师类型字符串
     */
    public abstract String getType();

    /**
     * 获取所属单位（学校或企业名称）
     * @return 单位名称
     */
    public abstract String getOrganization();

    // ==================== 通用方法 ====================

    @Override
    public String toString() {
        return String.format("Consultant{id=%d, name='%s', phone='%s'}", id, name, phone);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Consultant that = (Consultant) obj;
        return id == that.id;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(id);
    }
}