package model;

import exception.InvalidInputException;

/**
 * 咨询室实体类
 * 存储咨询室的物理位置信息
 *
 * @author 你的名字
 * @version 1.0
 * @since 2024-11-22
 */
public class Room {
    /**
     * 咨询室唯一标识符（自动递增数字ID）
     */
    private int id;

    /**
     * 房间编号（对外显示编号）
     */
    private String roomNo;

    /**
     * 校区（友谊/长安）
     */
    private String campus;

    /**
     * 楼宇名称
     */
    private String building;

    /**
     * 房间号
     */
    private String roomNumber;

    /**
     * 无参构造器，自动分配ID
     */
    public Room() {
        this.id = util.IdGenerator.getInstance().nextRoomId();
    }

    /**
     * 全参构造器，用于数据加载
     * @param id 咨询室ID
     * @param roomNo 房间编号
     * @param campus 校区
     * @param building 楼宇
     * @param roomNumber 房间号
     */
    public Room(int id, String roomNo, String campus, String building, String roomNumber) {
        this.id = id;
        this.roomNo = roomNo;
        this.campus = campus;
        this.building = building;
        this.roomNumber = roomNumber;
    }

    // ==================== Getters and Setters ====================

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getRoomNo() { return roomNo; }
    public void setRoomNo(String roomNo) { this.roomNo = roomNo; }

    public String getCampus() { return campus; }
    public void setCampus(String campus) { this.campus = campus; }

    public String getBuilding() { return building; }
    public void setBuilding(String building) { this.building = building; }

    public String getRoomNumber() { return roomNumber; }
    public void setRoomNumber(String roomNumber) { this.roomNumber = roomNumber; }

    // ==================== 验证方法 ====================

    /**
     * 验证咨询室信息是否有效
     * @throws InvalidInputException 当输入不符合要求时抛出异常
     */
    public void validate() throws InvalidInputException {
        if (roomNo == null || roomNo.trim().isEmpty()) {
            throw new InvalidInputException("房间编号不能为空");
        }
        if (campus == null || (!campus.equals("友谊") && !campus.equals("长安"))) {
            throw new InvalidInputException("校区必须为'友谊'或'长安'");
        }
        if (building == null || building.trim().isEmpty()) {
            throw new InvalidInputException("楼宇不能为空");
        }
        if (roomNumber == null || roomNumber.trim().isEmpty()) {
            throw new InvalidInputException("房间号不能为空");
        }
    }

    // ==================== 通用方法 ====================

    @Override
    public String toString() {
        return String.format("Room{id=%d, roomNo='%s', campus='%s', building='%s', roomNumber='%s'}",
                id, roomNo, campus, building, roomNumber);
    }
}