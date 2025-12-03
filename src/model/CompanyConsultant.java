package model;

/**
 * 企业咨询师类
 * 继承自Consultant，表示来自企业的咨询师
 *
 * @author 你的名字
 * @version 1.0
 * @since 2024-11-22
 */
public class CompanyConsultant extends Consultant {
    /**
     * 所在单位名称
     */
    private String company;

    /**
     * 无参构造器，自动分配ID
     */
    public CompanyConsultant() {
        super();
    }

    /**
     * 全参构造器，用于数据加载
     * @param id 咨询师ID
     * @param idCard 身份证号
     * @param name 姓名
     * @param phone 联系电话
     * @param company 所在单位
     * @param profile 个人简介
     */
    public CompanyConsultant(int id, String idCard, String name, String phone, String company, String profile) {
        super(id, idCard, name, phone, profile);
        this.company = company;
    }

    /**
     * 获取所在单位
     * @return 单位名称
     */
    public String getCompany() {
        return company;
    }

    /**
     * 设置所在单位
     * @param company 单位名称
     */
    public void setCompany(String company) {
        this.company = company;
    }

    @Override
    public String getType() {
        return "企业咨询师";
    }

    @Override
    public String getOrganization() {
        return company;
    }

    @Override
    public String toString() {
        return String.format("CompanyConsultant{company='%s', %s}", company, super.toString());
    }
}