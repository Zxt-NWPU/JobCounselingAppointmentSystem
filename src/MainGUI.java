import model.*;
import service.DataManager;
import exception.InvalidInputException;
import util.IdGenerator;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.event.ActionEvent;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.File;
import java.io.FileWriter;
import java.io.PrintWriter;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * 主图形界面类
 * 提供完整的用户交互界面，支持咨询师、咨询室、学生和咨询记录管理
 *
 * <h3>核心特性</h3>
 * <ul>
 *   <li>所有ID自动递增生成（从1开始）</li>
 *   <li>使用无参构造器创建实体，ID在构造时自动分配</li>
 *   <li>表格中ID列显示为整数类型</li>
 * </ul>
 *
 * @author 你的名字
 * @version 1.0
 * @since 2024-11-22
 */
public class MainGUI extends JFrame {
    /**
     * 数据管理器单例实例
     */
    private DataManager dataManager;

    /**
     * 选项卡面板，包含所有功能模块
     */
    private JTabbedPane tabbedPane;

    // ==================== 咨询师管理组件 ====================
    private JTable consultantTable;
    private DefaultTableModel consultantModel;
    private JTextArea consultantJsonArea;

    // ==================== 咨询室管理组件 ====================
    private JTable roomTable;
    private DefaultTableModel roomModel;
    private JTextArea roomJsonArea;

    // ==================== 学生管理组件 ====================
    private JTable studentTable;
    private DefaultTableModel studentModel;

    // ==================== 咨询记录管理组件 ====================
    private JTable recordTable;
    private DefaultTableModel recordModel;

    /**
     * 日期格式化工具（用于时间输入/显示）
     */
    private SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm");

    /**
     * 默认构造器
     * 初始化界面并加载初始数据
     */
    public MainGUI() {
        dataManager = DataManager.getInstance();
        dataManager.loadInitialData();

        initComponents();
        setupLayout();
        setupEventHandlers();
        loadInitialRooms();

        setTitle("就业咨询预约系统 - 自动ID生成版");
        setSize(1200, 800);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);  // 居中显示
        setExtendedState(JFrame.MAXIMIZED_BOTH);  // 最大化窗口

        System.out.println("图形界面初始化完成");
        System.out.println(IdGenerator.getInstance().getIdStatus());
    }

    /**
     * 初始化所有界面组件
     * 创建四个主要功能面板
     */
    private void initComponents() {
        tabbedPane = new JTabbedPane(JTabbedPane.TOP, JTabbedPane.SCROLL_TAB_LAYOUT);

        JPanel consultantPanel = createConsultantPanel();
        tabbedPane.addTab("咨询师管理", consultantPanel);

        JPanel roomPanel = createRoomPanel();
        tabbedPane.addTab("咨询室管理", roomPanel);

        JPanel studentPanel = createStudentPanel();
        tabbedPane.addTab("学生管理", studentPanel);

        JPanel recordPanel = createRecordPanel();
        tabbedPane.addTab("咨询预约", recordPanel);
    }

    /**
     * 设置窗口布局
     */
    private void setupLayout() {
        Container contentPane = getContentPane();
        contentPane.setLayout(new BorderLayout());
        contentPane.add(tabbedPane, BorderLayout.CENTER);
    }

    /**
     * 设置事件处理器
     * 包括窗口关闭事件
     */
    private void setupEventHandlers() {
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                saveAllData();
            }
        });
    }

    // ==================== 咨询师管理面板 ====================

    /**
     * 创建咨询师管理面板
     * @return 配置好的JPanel
     */
    private JPanel createConsultantPanel() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));

        // 顶部工具栏
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        JButton refreshBtn = new JButton("刷新列表");
        JButton showJsonBtn = new JButton("显示JSON");
        topPanel.add(refreshBtn);
        topPanel.add(showJsonBtn);

        // 表格
        String[] columns = {"ID", "姓名", "类型", "单位", "联系电话"};
        consultantModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;  // 表格只读
            }
        };
        consultantTable = new JTable(consultantModel);
        consultantTable.setRowHeight(25);
        consultantTable.setFont(new Font("微软雅黑", Font.PLAIN, 13));
        consultantTable.getTableHeader().setReorderingAllowed(false);
        JScrollPane tableScroll = new JScrollPane(consultantTable);
        tableScroll.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY));

        // JSON显示区域
        consultantJsonArea = new JTextArea(8, 50);
        consultantJsonArea.setEditable(false);
        consultantJsonArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        consultantJsonArea.setBackground(new Color(240, 240, 240));
        JScrollPane jsonScroll = new JScrollPane(consultantJsonArea);
        jsonScroll.setBorder(BorderFactory.createTitledBorder("JSON格式数据（咨询师信息）"));

        // 事件绑定
        refreshBtn.addActionListener(e -> refreshConsultants());
        showJsonBtn.addActionListener(e -> showConsultantJson());

        panel.add(topPanel, BorderLayout.NORTH);
        panel.add(tableScroll, BorderLayout.CENTER);
        panel.add(jsonScroll, BorderLayout.SOUTH);

        return panel;
    }

    /**
     * 刷新咨询师列表
     */
    private void refreshConsultants() {
        consultantModel.setRowCount(0);
        java.util.List<Consultant> consultants = dataManager.getAllConsultants();
        for (Consultant c : consultants) {
            consultantModel.addRow(new Object[]{
                    c.getId(),      // int类型ID
                    c.getName(),
                    c.getType(),
                    c.getOrganization(),
                    c.getPhone()
            });
        }
        System.out.println("刷新咨询师列表，共 " + consultants.size() + " 条");
    }

    /**
     * 显示咨询师JSON数据
     */
    private void showConsultantJson() {
        StringBuilder json = new StringBuilder("[\n");
        java.util.List<Consultant> consultants = dataManager.getAllConsultants();
        for (int i = 0; i < consultants.size(); i++) {
            if (i > 0) json.append(",\n");
            json.append("  ").append(util.JsonUtil.consultantToJson(consultants.get(i)));
        }
        json.append("\n]");
        consultantJsonArea.setText(json.toString());
        consultantJsonArea.setCaretPosition(0);
    }

    // ==================== 咨询室管理面板 ====================

    /**
     * 创建咨询室管理面板
     * @return 配置好的JPanel
     */
    private JPanel createRoomPanel() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));

        // 顶部工具栏
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        JButton addRoomBtn = new JButton("添加咨询室");
        JButton refreshBtn = new JButton("刷新列表");
        JButton showJsonBtn = new JButton("显示JSON");
        topPanel.add(addRoomBtn);
        topPanel.add(refreshBtn);
        topPanel.add(showJsonBtn);

        // 表格
        String[] columns = {"ID", "房间编号", "校区", "楼宇", "房间号"};
        roomModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        roomTable = new JTable(roomModel);
        roomTable.setRowHeight(25);
        roomTable.getTableHeader().setReorderingAllowed(false);
        JScrollPane tableScroll = new JScrollPane(roomTable);
        tableScroll.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY));

        // JSON显示区域
        roomJsonArea = new JTextArea(8, 50);
        roomJsonArea.setEditable(false);
        roomJsonArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        roomJsonArea.setBackground(new Color(240, 240, 240));
        JScrollPane jsonScroll = new JScrollPane(roomJsonArea);
        jsonScroll.setBorder(BorderFactory.createTitledBorder("JSON格式数据（咨询室信息）"));

        // 事件绑定
        addRoomBtn.addActionListener(e -> showAddRoomDialog());
        refreshBtn.addActionListener(e -> refreshRooms());
        showJsonBtn.addActionListener(e -> showRoomJson());

        panel.add(topPanel, BorderLayout.NORTH);
        panel.add(tableScroll, BorderLayout.CENTER);
        panel.add(jsonScroll, BorderLayout.SOUTH);

        return panel;
    }

    /**
     * 加载默认咨询室数据
     */
    private void loadInitialRooms() {
        System.out.println("开始加载咨询室数据，当前数量: " + dataManager.getAllRooms().size());
        
        if (dataManager.getAllRooms().isEmpty()) {
            String[][] defaultRooms = {
                    {"R001", "友谊", "教学楼A", "101"},
                    {"R002", "友谊", "教学楼A", "102"},
                    {"R003", "长安", "教学楼B", "201"},
                    {"R004", "长安", "教学楼B", "202"}
            };

            for (String[] roomData : defaultRooms) {
                try {
                    Room room = new Room();  // ID自动生成
                    room.setRoomNo(roomData[0]);
                    room.setCampus(roomData[1]);
                    room.setBuilding(roomData[2]);
                    room.setRoomNumber(roomData[3]);
                    dataManager.addRoom(room);
                    System.out.println("添加咨询室: " + room.getRoomNo() + " ID: " + room.getId());
                } catch (Exception e) {
                    System.err.println("加载默认咨询室失败: " + e.getMessage());
                    e.printStackTrace();
                }
            }
            System.out.println("加载默认咨询室数据完成，总数: " + dataManager.getAllRooms().size());
        } else {
            System.out.println("咨询室数据已存在，数量: " + dataManager.getAllRooms().size());
        }
        refreshRooms();
    }

    /**
     * 刷新咨询室列表
     */
    private void refreshRooms() {
        roomModel.setRowCount(0);
        java.util.List<Room> rooms = dataManager.getAllRooms();
        for (Room r : rooms) {
            roomModel.addRow(new Object[]{
                    r.getId(),      // int类型ID
                    r.getRoomNo(),
                    r.getCampus(),
                    r.getBuilding(),
                    r.getRoomNumber()
            });
        }
        System.out.println("刷新咨询室列表，共 " + rooms.size() + " 条");
    }

    /**
     * 显示咨询室JSON数据
     */
    private void showRoomJson() {
        StringBuilder json = new StringBuilder("[\n");
        java.util.List<Room> rooms = dataManager.getAllRooms();
        for (int i = 0; i < rooms.size(); i++) {
            if (i > 0) json.append(",\n");
            json.append("  ").append(util.JsonUtil.roomToJson(rooms.get(i)));
        }
        json.append("\n]");
        roomJsonArea.setText(json.toString());
        roomJsonArea.setCaretPosition(0);
    }

    /**
     * 显示添加咨询室对话框
     */
    private void showAddRoomDialog() {
        JDialog dialog = new JDialog(this, "添加咨询室", true);
        dialog.setLayout(new GridLayout(5, 2, 8, 8));
        dialog.setPreferredSize(new Dimension(450, 250));

        JTextField roomNoField = new JTextField(15);
        JComboBox<String> campusBox = new JComboBox<>(new String[]{"友谊", "长安"});
        JTextField buildingField = new JTextField(15);
        JTextField roomNumberField = new JTextField(15);

        dialog.add(new JLabel("房间编号:")); dialog.add(roomNoField);
        dialog.add(new JLabel("校区:")); dialog.add(campusBox);
        dialog.add(new JLabel("楼宇:")); dialog.add(buildingField);
        dialog.add(new JLabel("房间号:")); dialog.add(roomNumberField);

        JButton confirmBtn = new JButton("确定添加");
        JButton cancelBtn = new JButton("取消");
        dialog.add(confirmBtn); dialog.add(cancelBtn);

        confirmBtn.addActionListener(e -> {
            try {
                Room room = new Room();  // ID自动生成
                room.setRoomNo(roomNoField.getText());
                room.setCampus(campusBox.getSelectedItem().toString());
                room.setBuilding(buildingField.getText());
                room.setRoomNumber(roomNumberField.getText());
                dataManager.addRoom(room);
                refreshRooms();
                dialog.dispose();
                JOptionPane.showMessageDialog(this,
                        "添加成功！\n咨询室ID: " + room.getId(),
                        "成功", JOptionPane.INFORMATION_MESSAGE);
            } catch (InvalidInputException ex) {
                JOptionPane.showMessageDialog(this, "输入错误: " + ex.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
            }
        });

        cancelBtn.addActionListener(e -> dialog.dispose());

        dialog.pack();
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    // ==================== 学生管理面板 ====================

    /**
     * 创建学生管理面板
     * @return 配置好的JPanel
     */
    private JPanel createStudentPanel() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));

        // 顶部工具栏
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        JButton addStudentBtn = new JButton("添加学生");
        JButton refreshBtn = new JButton("刷新列表");
        JButton searchBtn = new JButton("查找学生");
        JButton clearSearchBtn = new JButton("清除搜索");  // 清除搜索按钮
        JButton deleteStudentBtn = new JButton("删除学生");  // 删除学生按钮
        topPanel.add(addStudentBtn);
        topPanel.add(refreshBtn);
        topPanel.add(searchBtn);
        topPanel.add(clearSearchBtn);  // 添加到工具栏
        topPanel.add(deleteStudentBtn);  // 添加删除按钮

        // 表格
        String[] columns = {"ID", "学号", "姓名", "性别", "学院", "联系电话", "生日"};
        studentModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        studentTable = new JTable(studentModel);
        studentTable.setRowHeight(25);
        studentTable.getTableHeader().setReorderingAllowed(false);
        JScrollPane tableScroll = new JScrollPane(studentTable);
        tableScroll.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY));

        // 事件绑定
        addStudentBtn.addActionListener(e -> showAddStudentDialog());
        refreshBtn.addActionListener(e -> refreshStudents());
        searchBtn.addActionListener(e -> searchStudent());
        clearSearchBtn.addActionListener(e -> {
            refreshStudents();
            JOptionPane.showMessageDialog(this, "已恢复显示所有学生", "清除搜索", JOptionPane.INFORMATION_MESSAGE);
        });  // 清除搜索即刷新列表
        deleteStudentBtn.addActionListener(e -> deleteSelectedStudent());  // 添加删除学生事件

        panel.add(topPanel, BorderLayout.NORTH);
        panel.add(tableScroll, BorderLayout.CENTER);

        return panel;
    }

    /**
     * 刷新学生列表
     */
    private void refreshStudents() {
        studentModel.setRowCount(0);
        java.util.List<Student> students = dataManager.getAllStudents();
        for (Student s : students) {
            studentModel.addRow(new Object[]{
                    s.getId(),      // int类型ID（自动生成）
                    s.getStudentNo(),
                    s.getName(),
                    s.getGender(),
                    s.getCollege(),
                    s.getPhone(),
                    s.getBirthday()
            });
        }
        System.out.println("刷新学生列表，共 " + students.size() + " 条");
    }

    /**
     * 显示添加学生对话框
     */
    private void showAddStudentDialog() {
        JDialog dialog = new JDialog(this, "添加学生", true);
        dialog.setLayout(new GridLayout(7, 2, 8, 8));
        dialog.setPreferredSize(new Dimension(500, 350));

        JTextField studentNoField = new JTextField(15);
        JTextField nameField = new JTextField(15);
        JComboBox<String> genderBox = new JComboBox<>(new String[]{"男", "女"});
        JTextField collegeField = new JTextField(15);
        JTextField phoneField = new JTextField(15);
        JTextField birthdayField = new JTextField(15);
        JLabel tipLabel = new JLabel("格式: 2024-03-15");
        tipLabel.setForeground(Color.GRAY);

        dialog.add(new JLabel("学号:")); dialog.add(studentNoField);
        dialog.add(new JLabel("姓名:")); dialog.add(nameField);
        dialog.add(new JLabel("性别:")); dialog.add(genderBox);
        dialog.add(new JLabel("学院:")); dialog.add(collegeField);
        dialog.add(new JLabel("联系电话:")); dialog.add(phoneField);
        dialog.add(new JLabel("生日:"));
        JPanel panel = new JPanel(new BorderLayout());
        panel.add(birthdayField, BorderLayout.CENTER);
        panel.add(tipLabel, BorderLayout.SOUTH);
        dialog.add(panel);

        JButton confirmBtn = new JButton("确定添加");
        JButton cancelBtn = new JButton("取消");
        dialog.add(confirmBtn); dialog.add(cancelBtn);

        confirmBtn.addActionListener(e -> {
            try {
                // 使用新的带参数构造器创建Student对象，自动分配ID
                Student student = new Student(
                        studentNoField.getText(),
                        nameField.getText(),
                        genderBox.getSelectedItem().toString(),
                        collegeField.getText(),
                        phoneField.getText(),
                        birthdayField.getText()
                );
                dataManager.addStudent(student);

                refreshStudents();
                dialog.dispose();
                JOptionPane.showMessageDialog(this,
                        "添加成功！\n学生ID: " + student.getId() + "\n信息已保存到info.csv",  // 显示新生成的ID
                        "成功", JOptionPane.INFORMATION_MESSAGE);
            } catch (InvalidInputException ex) {
                JOptionPane.showMessageDialog(this, "输入错误: " + ex.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
            }
        });

        cancelBtn.addActionListener(e -> dialog.dispose());

        dialog.pack();
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    /**
     * 查找学生（模糊查找，支持姓名、学号和学院）
     */
    private void searchStudent() {
        // 创建搜索对话框
        JDialog searchDialog = new JDialog(this, "学生搜索", true);
        searchDialog.setLayout(new BorderLayout(10, 10));
        searchDialog.setSize(600, 400);
        searchDialog.setLocationRelativeTo(this);

        // 搜索输入面板
        JPanel inputPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        JLabel searchLabel = new JLabel("搜索关键词:");
        JTextField searchField = new JTextField(20);
        JButton searchButton = new JButton("搜索");
        inputPanel.add(searchLabel);
        inputPanel.add(searchField);
        inputPanel.add(searchButton);

        // 结果展示面板
        JPanel resultPanel = new JPanel(new BorderLayout(5, 5));
        resultPanel.setBorder(BorderFactory.createTitledBorder("搜索结果"));

        // 创建学生选择下拉框
        JComboBox<Student> studentComboBox = new JComboBox<>();
        studentComboBox.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof Student) {
                    Student student = (Student) value;
                    setText(String.format("%s - %s - %s (%s)",
                            student.getStudentNo(), student.getName(),
                            student.getCollege(), student.getGender()));
                }
                return this;
            }
        });

        // 学生详情显示区域
        JTextArea detailArea = new JTextArea();
        detailArea.setEditable(false);
        detailArea.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        detailArea.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        JScrollPane detailScroll = new JScrollPane(detailArea);

        // 按钮面板
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        JButton selectButton = new JButton("选择学生");
        JButton cancelButton = new JButton("取消");
        buttonPanel.add(selectButton);
        buttonPanel.add(cancelButton);

        // 组装界面
        resultPanel.add(studentComboBox, BorderLayout.NORTH);
        resultPanel.add(detailScroll, BorderLayout.CENTER);

        searchDialog.add(inputPanel, BorderLayout.NORTH);
        searchDialog.add(resultPanel, BorderLayout.CENTER);
        searchDialog.add(buttonPanel, BorderLayout.SOUTH);

        // 搜索按钮事件
        searchButton.addActionListener(e -> {
            String keyword = searchField.getText().trim();
            if (!keyword.isEmpty()) {
                List<Student> results = dataManager.searchStudents(keyword);
                studentComboBox.removeAllItems();

                if (!results.isEmpty()) {
                    for (Student student : results) {
                        studentComboBox.addItem(student);
                    }
                    // 自动选择第一个结果并显示详情
                    if (!results.isEmpty()) {
                        studentComboBox.setSelectedIndex(0);
                        showStudentDetail(results.get(0), detailArea);
                    }
                } else {
                    detailArea.setText("未找到匹配的学生: " + keyword);
                }
            }
        });

        // 下拉框选择事件
        studentComboBox.addActionListener(e -> {
            Student selected = (Student) studentComboBox.getSelectedItem();
            if (selected != null) {
                showStudentDetail(selected, detailArea);
            }
        });

        // 选择按钮事件
        selectButton.addActionListener(e -> {
            Student selected = (Student) studentComboBox.getSelectedItem();
            if (selected != null) {
                // 清空表格并只显示选中的学生
                studentModel.setRowCount(0);
                studentModel.addRow(new Object[]{
                        selected.getId(),
                        selected.getStudentNo(),
                        selected.getName(),
                        selected.getGender(),
                        selected.getCollege(),
                        selected.getPhone(),
                        selected.getBirthday()
                });

                // 高亮显示该学生
                studentTable.setRowSelectionInterval(0, 0);

                searchDialog.dispose();
                JOptionPane.showMessageDialog(this,
                        "已选择学生: " + selected.getName() + " (" + selected.getStudentNo() + ")\n列表已更新为只显示该学生",
                        "选择成功", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(searchDialog, "请先搜索并选择一个学生", "提示", JOptionPane.WARNING_MESSAGE);
            }
        });

        // 取消按钮事件
        cancelButton.addActionListener(e -> searchDialog.dispose());

        // 搜索框回车事件
        searchField.addActionListener(e -> searchButton.doClick());

        searchDialog.setVisible(true);
    }

    /**
     * 显示学生详细信息
     * @param student 学生对象
     * @param detailArea 详情显示区域
     */
    private void showStudentDetail(Student student, JTextArea detailArea) {
        if (student == null) {
            detailArea.setText("");
            return;
        }

        StringBuilder sb = new StringBuilder();
        sb.append("学号: ").append(student.getStudentNo()).append("\n");
        sb.append("姓名: ").append(student.getName()).append("\n");
        sb.append("性别: ").append(student.getGender()).append("\n");
        sb.append("学院: ").append(student.getCollege()).append("\n");
        sb.append("联系电话: ").append(student.getPhone()).append("\n");
        sb.append("生日: ").append(student.getBirthday()).append("\n");
        sb.append("系统ID: ").append(student.getId()).append("\n");

        detailArea.setText(sb.toString());
        detailArea.setCaretPosition(0);
    }

    /**
     * 将单个学生信息写入CSV文件
     * @param student 学生对象
     */
    private void writeStudentToCsv(Student student) {
        File csvFile = new File(DataManager.CSV_PATH);
        boolean isNewFile = !csvFile.exists();

        try (PrintWriter writer = new PrintWriter(new FileWriter(csvFile, true))) {
            // 如果是新文件，写入CSV头部
            if (isNewFile) {
                writer.println("ID,学号,姓名,性别,学院,联系电话,生日");
            }

            // 写入学生数据
            writer.printf("%d,%s,%s,%s,%s,%s,%s\n",
                    student.getId(),
                    escapeCsv(student.getStudentNo()),
                    escapeCsv(student.getName()),
                    escapeCsv(student.getGender()),
                    escapeCsv(student.getCollege()),
                    escapeCsv(student.getPhone()),
                    escapeCsv(student.getBirthday()));
        } catch (Exception ex) {
            // 记录错误但不中断程序运行
            System.err.println("写入CSV文件失败: " + ex.getMessage());
        }
    }

    /**
     * 导出学生信息到CSV文件
     */
    private void exportStudentsToCsv() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("保存学生信息");
        fileChooser.setSelectedFile(new File(DataManager.CSV_PATH));

        int userSelection = fileChooser.showSaveDialog(this);
        if (userSelection == JFileChooser.APPROVE_OPTION) {
            File fileToSave = fileChooser.getSelectedFile();

            try (PrintWriter writer = new PrintWriter(fileToSave, "UTF-8")) {
                // 写入CSV头部
                writer.println("ID,学号,姓名,性别,学院,联系电话,生日");

                // 获取所有学生数据
                List<Student> students = dataManager.getAllStudents();

                // 写入学生数据
                for (Student student : students) {
                    writer.printf("%d,%s,%s,%s,%s,%s,%s\n",
                            student.getId(),
                            escapeCsv(student.getStudentNo()),
                            escapeCsv(student.getName()),
                            escapeCsv(student.getGender()),
                            escapeCsv(student.getCollege()),
                            escapeCsv(student.getPhone()),
                            escapeCsv(student.getBirthday()));
                }

                JOptionPane.showMessageDialog(this,
                        "成功导出 " + students.size() + " 条学生记录到: " + fileToSave.getAbsolutePath(),
                        "导出成功", JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this,
                        "导出失败: " + ex.getMessage(),
                        "导出错误", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    /**
     * 转义CSV字段中的特殊字符
     * @param field 字段值
     * @return 转义后的值
     */
    private String escapeCsv(String field) {
        if (field == null) {
            return "";
        }
        // 如果字段包含逗号、引号或换行符，则用引号包围并转义内部引号
        if (field.contains(",") || field.contains("\"") || field.contains("\n")) {
            return "\"" + field.replace("\"", "\"\"") + "\"";
        }
        return field;
    }

    /**
     * 显示咨询师详细信息
     * @param consultant 咨询师对象
     * @param detailArea 详情显示区域
     */
    private void showConsultantDetail(Consultant consultant, JTextArea detailArea) {
        if (consultant == null) {
            detailArea.setText("");
            return;
        }

        StringBuilder sb = new StringBuilder();
        sb.append("姓名: ").append(consultant.getName()).append("\n");
        sb.append("类型: ").append(consultant.getType()).append("\n");
        sb.append("单位: ").append(consultant.getOrganization()).append("\n");
        sb.append("联系电话: ").append(consultant.getPhone()).append("\n");
        sb.append("身份证号: ").append(consultant.getIdCard()).append("\n");
        sb.append("简介: ").append(consultant.getProfile()).append("\n");
        sb.append("系统ID: ").append(consultant.getId()).append("\n");

        detailArea.setText(sb.toString());
        detailArea.setCaretPosition(0);
    }

    // ==================== 预约记录管理面板 ====================

    /**
     * 创建咨询记录管理面板
     * @return 配置好的JPanel
     */
    private JPanel createRecordPanel() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));

        // 顶部工具栏
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        JButton bookBtn = new JButton("咨询预约");
        JButton recordBtn = new JButton("完善记录");
        JButton refreshBtn = new JButton("刷新列表");
        topPanel.add(bookBtn);
        topPanel.add(recordBtn);
        topPanel.add(refreshBtn);

        // 导出按钮组
        topPanel.add(new JSeparator(SwingConstants.VERTICAL));
        JLabel exportLabel = new JLabel("导出格式：");
        topPanel.add(exportLabel);
        JButton exportJsonBtn = new JButton("JSON");
        JButton exportXmlBtn = new JButton("XML");
        JButton exportTxtBtn = new JButton("TXT");
        topPanel.add(exportJsonBtn);
        topPanel.add(exportXmlBtn);
        topPanel.add(exportTxtBtn);

        // 表格
        String[] columns = {"ID", "学生", "咨询师", "类型", "咨询室", "开始时间", "结束时间", "问题摘要", "结论摘要"};
        recordModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        recordTable = new JTable(recordModel);
        recordTable.setRowHeight(25);
        recordTable.getTableHeader().setReorderingAllowed(false);
        recordTable.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        JScrollPane tableScroll = new JScrollPane(recordTable);
        tableScroll.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY));

        // 事件绑定
        bookBtn.addActionListener(e -> showBookingDialog());
        recordBtn.addActionListener(e -> showRecordDialog());
        refreshBtn.addActionListener(e -> refreshRecords());
        exportJsonBtn.addActionListener(e -> exportRecords("json"));
        exportXmlBtn.addActionListener(e -> exportRecords("xml"));
        exportTxtBtn.addActionListener(e -> exportRecords("txt"));

        panel.add(topPanel, BorderLayout.NORTH);
        panel.add(tableScroll, BorderLayout.CENTER);

        return panel;
    }

    /**
     * 刷新咨询记录列表
     */
    private void refreshRecords() {
        recordModel.setRowCount(0);
        List<ConsultRecord> records = dataManager.getAllRecords();
        for (ConsultRecord r : records) {
            recordModel.addRow(new Object[]{
                    r.getId(),      // int类型ID（自动生成）
                    r.getStudent() != null ? r.getStudent().getName() : "",
                    r.getConsultant() != null ? r.getConsultant().getName() : "",
                    r.getConsultant() != null ? r.getConsultant().getType() : "",
                    r.getRoom() != null ? r.getRoom().getRoomNo() : "",
                    r.getFormattedStartTime(),
                    r.getFormattedEndTime(),
                    truncate(r.getProblem(), 30),
                    truncate(r.getConclusion(), 30)
            });
        }
        System.out.println("刷新咨询记录列表，共 " + records.size() + " 条");
    }

    /**
     * 显示预约对话框
     */
    private void showBookingDialog() {
        JDialog dialog = new JDialog(this, "咨询预约", true);
        dialog.setLayout(new BorderLayout(10, 10));
        dialog.setPreferredSize(new Dimension(800, 600));
        dialog.setLocationRelativeTo(this);

        // 创建主面板 - 使用更灵活的布局
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // 创建选项卡面板，分别放置学生和咨询师选择
        JTabbedPane tabbedPane = new JTabbedPane();

        // ==================== 学生选择选项卡 ====================
        JPanel studentTab = new JPanel(new BorderLayout(10, 10));

        // 学生姓名输入面板
        JPanel studentNamePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 5));
        studentNamePanel.setBorder(BorderFactory.createTitledBorder("学生信息"));
        studentNamePanel.add(new JLabel("姓名:"));
        JTextField studentNameField = new JTextField(20);
        studentNamePanel.add(studentNameField);

        // 学生选择和详情面板
        JPanel studentDetailPanel = new JPanel(new BorderLayout(10, 10));

        // 学生选择面板
        JPanel studentSelectPanel = new JPanel(new BorderLayout(5, 5));
        studentSelectPanel.setBorder(BorderFactory.createTitledBorder("选择学生"));

        JComboBox<Student> studentComboBox = new JComboBox<>();
        studentComboBox.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof Student) {
                    Student student = (Student) value;
                    setText(String.format("%s - %s - %s",
                            student.getStudentNo(), student.getName(), student.getCollege()));
                }
                return this;
            }
        });

        // 搜索学生面板
        JPanel searchStudentPanel = new JPanel(new BorderLayout(5, 0));
        JTextField searchStudentField = new JTextField();
        JButton searchStudentBtn = new JButton("搜索");
        JButton clearStudentBtn = new JButton("清除");
        JPanel studentBtnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 5, 0));
        studentBtnPanel.add(searchStudentBtn);
        studentBtnPanel.add(clearStudentBtn);
        searchStudentPanel.add(searchStudentField, BorderLayout.CENTER);
        searchStudentPanel.add(studentBtnPanel, BorderLayout.EAST);

        studentSelectPanel.add(studentComboBox, BorderLayout.CENTER);
        studentSelectPanel.add(searchStudentPanel, BorderLayout.SOUTH);

        // 学生详情显示区域
        JTextArea studentDetailArea = new JTextArea(8, 30);
        studentDetailArea.setEditable(false);
        studentDetailArea.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        studentDetailArea.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        studentDetailArea.setBackground(new Color(245, 245, 245));
        JScrollPane studentDetailScroll = new JScrollPane(studentDetailArea);
        studentDetailScroll.setBorder(BorderFactory.createTitledBorder("学生详情"));

        // 组装学生选项卡
        studentDetailPanel.add(studentSelectPanel, BorderLayout.NORTH);
        studentDetailPanel.add(studentDetailScroll, BorderLayout.CENTER);

        studentTab.add(studentNamePanel, BorderLayout.NORTH);
        studentTab.add(studentDetailPanel, BorderLayout.CENTER);

        // 加载所有学生到下拉框
        List<Student> allStudents = dataManager.getAllStudents();
        for (Student student : allStudents) {
            studentComboBox.addItem(student);
        }

        // 如果有学生，默认显示第一个学生的详情
        if (!allStudents.isEmpty()) {
            showStudentDetail(allStudents.get(0), studentDetailArea);
            // 默认将第一个学生的姓名填入输入框
            studentNameField.setText(allStudents.get(0).getName());
        }

        // ==================== 咨询师选择选项卡 ====================
        JPanel consultantTab = new JPanel(new BorderLayout(10, 10));

        // 咨询师姓名输入面板
        JPanel consultantNamePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 5));
        consultantNamePanel.setBorder(BorderFactory.createTitledBorder("咨询师信息"));
        consultantNamePanel.add(new JLabel("姓名:"));
        JTextField consultantNameField = new JTextField(20);
        consultantNamePanel.add(consultantNameField);

        // 咨询师选择和详情面板
        JPanel consultantDetailPanel = new JPanel(new BorderLayout(10, 10));

        // 咨询师选择面板
        JPanel consultantSelectPanel = new JPanel(new BorderLayout(5, 5));
        consultantSelectPanel.setBorder(BorderFactory.createTitledBorder("选择咨询师"));

        JComboBox<Consultant> consultantComboBox = new JComboBox<>();
        consultantComboBox.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof Consultant) {
                    Consultant consultant = (Consultant) value;
                    setText(String.format("%s - %s (%s)",
                            consultant.getName(), consultant.getOrganization(), consultant.getType()));
                }
                return this;
            }
        });

        // 搜索咨询师面板
        JPanel searchConsultantPanel = new JPanel(new BorderLayout(5, 0));
        JTextField searchConsultantField = new JTextField();
        JButton searchConsultantBtn = new JButton("搜索");
        JButton clearConsultantBtn = new JButton("清除");
        JPanel consultantBtnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 5, 0));
        consultantBtnPanel.add(searchConsultantBtn);
        consultantBtnPanel.add(clearConsultantBtn);
        searchConsultantPanel.add(searchConsultantField, BorderLayout.CENTER);
        searchConsultantPanel.add(consultantBtnPanel, BorderLayout.EAST);

        consultantSelectPanel.add(consultantComboBox, BorderLayout.CENTER);
        consultantSelectPanel.add(searchConsultantPanel, BorderLayout.SOUTH);

        // 咨询师详情显示区域
        JTextArea consultantDetailArea = new JTextArea(8, 30);
        consultantDetailArea.setEditable(false);
        consultantDetailArea.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        consultantDetailArea.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        consultantDetailArea.setBackground(new Color(245, 245, 245));
        JScrollPane consultantDetailScroll = new JScrollPane(consultantDetailArea);
        consultantDetailScroll.setBorder(BorderFactory.createTitledBorder("咨询师详情"));

        // 组装咨询师选项卡
        consultantDetailPanel.add(consultantSelectPanel, BorderLayout.NORTH);
        consultantDetailPanel.add(consultantDetailScroll, BorderLayout.CENTER);

        consultantTab.add(consultantNamePanel, BorderLayout.NORTH);
        consultantTab.add(consultantDetailPanel, BorderLayout.CENTER);

        // 加载所有咨询师到下拉框
        List<Consultant> allConsultants = dataManager.getAllConsultants();
        for (Consultant consultant : allConsultants) {
            consultantComboBox.addItem(consultant);
        }

        // 如果有咨询师，默认显示第一个咨询师的详情
        if (!allConsultants.isEmpty()) {
            showConsultantDetail(allConsultants.get(0), consultantDetailArea);
            // 默认将第一个咨询师的姓名填入输入框
            consultantNameField.setText(allConsultants.get(0).getName());
        }

        // 添加选项卡到选项卡面板
        tabbedPane.addTab("学生选择", studentTab);
        tabbedPane.addTab("咨询师选择", consultantTab);

        // ==================== 预约信息面板 ====================
        JPanel bookingPanel = new JPanel(new GridBagLayout());
        bookingPanel.setBorder(BorderFactory.createTitledBorder("预约信息"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // 咨询室选择
        gbc.gridx = 0; gbc.gridy = 0;
        bookingPanel.add(new JLabel("咨询室:"), gbc);
        gbc.gridx = 1; gbc.gridy = 0;
        gbc.weightx = 1.0;
        JComboBox<Room> roomComboBox = new JComboBox<>();
        roomComboBox.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof Room) {
                    Room room = (Room) value;
                    setText(String.format("%s - %s %s",
                            room.getRoomNo(), room.getCampus(), room.getBuilding()));
                }
                return this;
            }
        });

        // 加载所有咨询室到下拉框
        List<Room> allRooms = dataManager.getAllRooms();
        System.out.println("加载咨询室数量: " + allRooms.size()); // 调试输出
        for (Room room : allRooms) {
            roomComboBox.addItem(room);
            System.out.println("添加咨询室: " + room.getRoomNo()); // 调试输出
        }
        
        // 确保至少选择一个咨询室
        if (roomComboBox.getItemCount() > 0) {
            roomComboBox.setSelectedIndex(0);
        }
        
        bookingPanel.add(roomComboBox, gbc);

        // 时间选择
        gbc.gridx = 0; gbc.gridy = 1;
        gbc.weightx = 0;
        bookingPanel.add(new JLabel("开始时间:"), gbc);
        gbc.gridx = 1; gbc.gridy = 1;
        gbc.weightx = 1.0;
        JTextField startTimeField = new JTextField();
        bookingPanel.add(startTimeField, gbc);

        // 时间格式提示
        gbc.gridx = 1; gbc.gridy = 2;
        gbc.weightx = 0;
        JLabel tipLabel = new JLabel("格式: 2024-03-15 14:30");
        tipLabel.setForeground(Color.GRAY);
        tipLabel.setFont(new Font("微软雅黑", Font.PLAIN, 11));
        bookingPanel.add(tipLabel, gbc);

        // 按钮面板
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        JButton confirmBtn = new JButton("确定预约");
        JButton cancelBtn = new JButton("取消");
        buttonPanel.add(confirmBtn);
        buttonPanel.add(cancelBtn);

        // 组装对话框
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.add(tabbedPane, BorderLayout.CENTER);
        topPanel.add(bookingPanel, BorderLayout.SOUTH);

        mainPanel.add(topPanel, BorderLayout.CENTER);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        dialog.add(mainPanel, BorderLayout.CENTER);

        // 搜索学生按钮事件
        searchStudentBtn.addActionListener(e -> {
            String keyword = searchStudentField.getText().trim();
            if (!keyword.isEmpty()) {
                List<Student> results = dataManager.searchStudents(keyword);
                studentComboBox.removeAllItems();

                if (!results.isEmpty()) {
                    for (Student student : results) {
                        studentComboBox.addItem(student);
                    }
                    // 显示第一个学生的详情
                    showStudentDetail(results.get(0), studentDetailArea);
                } else {
                    JOptionPane.showMessageDialog(dialog, "未找到匹配的学生: " + keyword, "搜索结果", JOptionPane.INFORMATION_MESSAGE);
                    // 重新加载所有学生
                    for (Student student : allStudents) {
                        studentComboBox.addItem(student);
                    }
                    if (!allStudents.isEmpty()) {
                        showStudentDetail(allStudents.get(0), studentDetailArea);
                    }
                }
            }
        });

        // 清除学生搜索按钮事件
        clearStudentBtn.addActionListener(e -> {
            searchStudentField.setText("");
            studentComboBox.removeAllItems();
            for (Student student : allStudents) {
                studentComboBox.addItem(student);
            }
            if (!allStudents.isEmpty()) {
                showStudentDetail(allStudents.get(0), studentDetailArea);
            }
        });

        // 学生下拉框选择事件
        studentComboBox.addActionListener(e -> {
            Student selected = (Student) studentComboBox.getSelectedItem();
            if (selected != null) {
                showStudentDetail(selected, studentDetailArea);
                // 将选中的学生姓名填入输入框
                studentNameField.setText(selected.getName());
            }
        });

        // 搜索咨询师按钮事件
        searchConsultantBtn.addActionListener(e -> {
            String keyword = searchConsultantField.getText().trim();
            if (!keyword.isEmpty()) {
                List<Consultant> results = dataManager.searchConsultants(keyword);
                consultantComboBox.removeAllItems();

                if (!results.isEmpty()) {
                    for (Consultant consultant : results) {
                        consultantComboBox.addItem(consultant);
                    }
                    // 显示第一个咨询师的详情
                    showConsultantDetail(results.get(0), consultantDetailArea);
                } else {
                    JOptionPane.showMessageDialog(dialog, "未找到匹配的咨询师: " + keyword, "搜索结果", JOptionPane.INFORMATION_MESSAGE);
                    // 重新加载所有咨询师
                    for (Consultant consultant : allConsultants) {
                        consultantComboBox.addItem(consultant);
                    }
                    if (!allConsultants.isEmpty()) {
                        showConsultantDetail(allConsultants.get(0), consultantDetailArea);
                    }
                }
            }
        });

        // 清除咨询师搜索按钮事件
        clearConsultantBtn.addActionListener(e -> {
            searchConsultantField.setText("");
            consultantComboBox.removeAllItems();
            for (Consultant consultant : allConsultants) {
                consultantComboBox.addItem(consultant);
            }
            if (!allConsultants.isEmpty()) {
                showConsultantDetail(allConsultants.get(0), consultantDetailArea);
            }
        });

        // 咨询师下拉框选择事件
        consultantComboBox.addActionListener(e -> {
            Consultant selected = (Consultant) consultantComboBox.getSelectedItem();
            if (selected != null) {
                showConsultantDetail(selected, consultantDetailArea);
                // 将选中的咨询师姓名填入输入框
                consultantNameField.setText(selected.getName());
            }
        });

        // 确认按钮事件
        confirmBtn.addActionListener(e -> {
            try {
                // 通过姓名查找学生
                String studentName = studentNameField.getText().trim();
                if (studentName.isEmpty()) {
                    throw new InvalidInputException("请输入学生姓名");
                }
                Student student = dataManager.findStudentByName(studentName);
                if (student == null) {
                    throw new InvalidInputException("未找到学生: " + studentName);
                }

                // 通过姓名查找咨询师
                String consultantName = consultantNameField.getText().trim();
                if (consultantName.isEmpty()) {
                    throw new InvalidInputException("请输入咨询师姓名");
                }
                Consultant consultant = dataManager.findConsultantByName(consultantName);
                if (consultant == null) {
                    throw new InvalidInputException("未找到咨询师: " + consultantName);
                }

                Room room = (Room) roomComboBox.getSelectedItem();
                if (room == null) throw new InvalidInputException("请选择咨询室");

                // 解析时间
                Date startTime = dateFormat.parse(startTimeField.getText());

                // 创建预约记录（ID自动生成）
                ConsultRecord record = new ConsultRecord();  // ID自动分配
                record.setStudent(student);
                record.setConsultant(consultant);
                record.setRoom(room);
                record.setStartTime(startTime);

                dataManager.addRecord(record);
                refreshRecords();
                dialog.dispose();
                JOptionPane.showMessageDialog(this,
                        "预约成功！\n记录ID: " + record.getId() + "（请牢记此ID用于后续完善）",
                        "预约成功", JOptionPane.INFORMATION_MESSAGE);

            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "操作失败: " + ex.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
            }
        });

        cancelBtn.addActionListener(e -> dialog.dispose());

        dialog.pack();
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    /**
     * 显示完善记录对话框
     */
    private void showRecordDialog() {
        String recordId = JOptionPane.showInputDialog(this, "请输入咨询记录ID:");
        if (recordId == null || recordId.trim().isEmpty()) return;

        ConsultRecord record = dataManager.findRecordById(recordId.trim());
        if (record == null) {
            JOptionPane.showMessageDialog(this, "未找到记录ID: " + recordId, "错误", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // 检查是否已完善
        if (record.getEndTime() != null) {
            int confirm = JOptionPane.showConfirmDialog(this,
                    "该记录已完善，是否继续编辑？", "提示", JOptionPane.YES_NO_OPTION);
            if (confirm != JOptionPane.YES_OPTION) return;
        }

        JDialog dialog = new JDialog(this, "完善记录 ID=" + record.getId(), true);
        dialog.setLayout(new GridLayout(4, 2, 8, 8));
        dialog.setPreferredSize(new Dimension(600, 350));

        JTextField endTimeField = new JTextField(15);
        JLabel timeTip = new JLabel("格式: 2024-03-15 16:30");
        timeTip.setForeground(Color.GRAY);
        JTextArea problemArea = new JTextArea(4, 30);
        problemArea.setLineWrap(true);
        JTextArea conclusionArea = new JTextArea(4, 30);
        conclusionArea.setLineWrap(true);

        dialog.add(new JLabel("结束时间:"));
        JPanel panel = new JPanel(new BorderLayout());
        panel.add(endTimeField, BorderLayout.CENTER);
        panel.add(timeTip, BorderLayout.SOUTH);
        dialog.add(panel);
        dialog.add(new JLabel("咨询问题:")); dialog.add(new JScrollPane(problemArea));
        dialog.add(new JLabel("咨询结论:")); dialog.add(new JScrollPane(conclusionArea));

        JButton confirmBtn = new JButton("确定保存");
        JButton cancelBtn = new JButton("取消");
        dialog.add(confirmBtn); dialog.add(cancelBtn);

        confirmBtn.addActionListener(e -> {
            try {
                record.setEndTime(dateFormat.parse(endTimeField.getText()));
                record.setProblem(problemArea.getText());
                record.setConclusion(conclusionArea.getText());
                dataManager.updateRecord(record);
                refreshRecords();
                dialog.dispose();
                JOptionPane.showMessageDialog(this, "记录完善成功！", "成功", JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "操作失败: " + ex.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
            }
        });

        cancelBtn.addActionListener(e -> dialog.dispose());

        dialog.pack();
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    /**
     * 导出记录到文件
     * @param format 导出格式（json/xml/txt）
     */
    private void exportRecords(String format) {
        JFileChooser chooser = new JFileChooser();
        String fileName = "咨询记录_" + System.currentTimeMillis() + "." + format;
        chooser.setSelectedFile(new java.io.File(fileName));

        if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            try {
                String path = chooser.getSelectedFile().getAbsolutePath();
                switch (format) {
                    case "json": dataManager.exportRecordsAsJson(path); break;
                    case "xml": dataManager.exportRecordsAsXml(path); break;
                    case "txt": dataManager.exportRecordsAsTxt(path); break;
                }
                JOptionPane.showMessageDialog(this,
                        "导出成功！\n文件: " + path,
                        "导出成功", JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this,
                        "导出失败: " + ex.getMessage(),
                        "导出错误", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    /**
     * 截取字符串（用于摘要显示）
     * @param str 原始字符串
     * @param maxLength 最大长度
     * @return 截断后的字符串
     */
    private String truncate(String str, int maxLength) {
        if (str == null) return "";
        return str.length() <= maxLength ? str : str.substring(0, maxLength) + "...";
    }

    /**
     * 保存所有数据（退出时调用）
     * 可扩展为持久化到文件或数据库
     */
    private void saveAllData() {
        System.out.println("\n========== 系统关闭，最终ID状态 ==========");
        System.out.println(IdGenerator.getInstance().getIdStatus());
        // 此处可添加数据持久化逻辑
    }

    /**
     * 删除选中的学生（文件优先删除版）
     * 操作流程：1.删文件 → 2.清内存 → 3.刷UI
     */
    private void deleteSelectedStudent() {
        // 检查是否选中行
        int selectedRow = studentTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "请先选择要删除的学生", "提示",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        // 获取选中学生的学号和姓名（表格第2列是学号，第3列是姓名）
        String studentNo = studentTable.getValueAt(selectedRow, 1).toString();
        String studentName = studentTable.getValueAt(selectedRow, 2).toString();

        // 弹出确认对话框
        int option = JOptionPane.showConfirmDialog(
                this,
                "确定删除学生 " + studentName + " (学号: " + studentNo + ") 吗？\n此操作将同步从文件中移除！",
                "⚠️ 确认删除",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE);

        if (option != JOptionPane.YES_OPTION) {
            return; // 用户取消
        }

        try {
            // ========== 第一步：先修改CSV文件 ==========
            dataManager.removeStudentFromCsv(studentNo);
            System.out.println("✅ CSV文件已删除学号: " + studentNo);

            // ========== 第二步：清空当前内存数据 ==========
            // 清空所有数据列表，模拟程序重新启动时的状态
            dataManager.clearAllData();
            System.out.println("✅ 已清空内存中的所有数据");

            // ========== 第三步：重新加载完整数据（包含文件读取与生成类） ==========
            dataManager.loadInitialData();
            System.out.println("✅ 已重新从CSV文件加载所有数据");

            // ========== 第四步：再次进行显示（刷新学生列表） ==========
            // 清空表格模型
            studentModel.setRowCount(0);
            
            // 重新从内存加载学生数据到表格
            List<Student> students = dataManager.getAllStudents();
            for (Student s : students) {
                studentModel.addRow(new Object[]{
                        s.getId(),      // int类型ID（自动生成）
                        s.getStudentNo(),
                        s.getName(),
                        s.getGender(),
                        s.getCollege(),
                        s.getPhone(),
                        s.getBirthday()
                });
            }
            System.out.println("✅ 学生列表已重新显示，共 " + students.size() + " 条记录");

            JOptionPane.showMessageDialog(this,
                    "删除成功！\n学生 " + studentName + " 已从系统和文件中移除\n学生列表已重新加载",
                    "🗑️ 删除成功", JOptionPane.INFORMATION_MESSAGE);

        } catch (Exception ex) {
            // 任何一步失败都提示错误
            JOptionPane.showMessageDialog(this,
                    "删除失败: " + ex.getMessage() + "\n请检查文件是否被占用",
                    "❌ 删除错误", JOptionPane.ERROR_MESSAGE);
            System.err.println("删除失败: " + ex.getMessage());
            ex.printStackTrace();
        }
    }
}