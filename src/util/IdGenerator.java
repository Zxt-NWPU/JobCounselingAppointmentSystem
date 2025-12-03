package util;

/**
 * ID生成器 - 单例模式
 * 为系统中所有实体类自动分配递增的数字ID，确保唯一性
 *
 * <h3>线程安全</h3>
 * 所有方法使用synchronized关键字，保证多线程环境下的ID唯一性
 *
 * <h3>ID分配规则</h3>
 * <ul>
 *   <li>咨询师ID：从1开始递增（1, 2, 3...）</li>
 *   <li>学生ID：从1开始递增（1, 2, 3...）</li>
 *   <li>咨询室ID：从1开始递增（1, 2, 3...）</li>
 *   <li>咨询记录ID：从1开始递增（1, 2, 3...）</li>
 * </ul>
 *
 * @author 你的名字
 * @version 1.0
 * @since 2024-11-22
 */
public class IdGenerator {
    /** 单例实例 */
    private static IdGenerator instance;

    /** 当前最大咨询师ID */
    private int currentConsultantId = 0;
    /** 当前最大学生ID */
    private int currentStudentId = 0;
    /** 当前最大咨询室ID */
    private int currentRoomId = 0;
    /** 当前最大咨询记录ID */
    private int currentRecordId = 0;

    /**
     * 私有构造器，防止外部实例化
     */
    private IdGenerator() {
        System.out.println("ID生成器初始化完成");
    }

    /**
     * 获取单例实例（线程安全）
     * @return ID生成器实例
     */
    public static synchronized IdGenerator getInstance() {
        if (instance == null) {
            instance = new IdGenerator();
        }
        return instance;
    }

    /**
     * 获取下一个咨询师ID
     * @return 递增后的咨询师ID
     */
    public synchronized int nextConsultantId() {
        return ++currentConsultantId;
    }

    /**
     * 获取下一个学生ID
     * @return 递增后的学生ID
     */
    public synchronized int nextStudentId() {
        return ++currentStudentId;
    }

    /**
     * 获取下一个咨询室ID
     * @return 递增后的咨询室ID
     */
    public synchronized int nextRoomId() {
        return ++currentRoomId;
    }

    /**
     * 获取下一个咨询记录ID
     * @return 递增后的咨询记录ID
     */
    public synchronized int nextRecordId() {
        return ++currentRecordId;
    }

    /**
     * 从现有数据恢复ID计数器
     * 在系统加载已有数据后调用，确保新分配的ID不会重复
     *
     * @param maxConsultantId 当前最大咨询师ID
     * @param maxStudentId 当前最大学生ID
     * @param maxRoomId 当前最大咨询室ID
     * @param maxRecordId 当前最大咨询记录ID
     */
    public synchronized void restoreIds(int maxConsultantId, int maxStudentId,
                                        int maxRoomId, int maxRecordId) {
        this.currentConsultantId = maxConsultantId;
        this.currentStudentId = maxStudentId;
        this.currentRoomId = maxRoomId;
        this.currentRecordId = maxRecordId;

        System.out.println(String.format("ID计数器已恢复：咨询师=%d, 学生=%d, 咨询室=%d, 记录=%d",
                maxConsultantId, maxStudentId, maxRoomId, maxRecordId));
    }

    /**
     * 获取当前所有ID状态（用于调试）
     * @return ID状态字符串
     */
    public synchronized String getIdStatus() {
        return String.format("ID状态[咨询师:%d, 学生:%d, 咨询室:%d, 记录:%d]",
                currentConsultantId, currentStudentId, currentRoomId, currentRecordId);
    }
}