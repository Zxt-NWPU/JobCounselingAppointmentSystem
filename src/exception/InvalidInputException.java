package exception;

/**
 * 自定义输入验证异常类
 * 当用户输入不符合要求时抛出此异常
 *
 * @author 你的名字
 * @version 1.0
 * @since 2024-11-22
 */
public class InvalidInputException extends Exception {
    /**
     * 序列化版本UID
     */
    private static final long serialVersionUID = 1L;

    /**
     * 无参构造器
     */
    public InvalidInputException() {
        super("输入参数无效");
    }

    /**
     * 带消息构造器
     * @param message 错误描述信息
     */
    public InvalidInputException(String message) {
        super(message);
    }

    /**
     * 带消息和原因构造器
     * @param message 错误描述信息
     * @param cause 原始异常
     */
    public InvalidInputException(String message, Throwable cause) {
        super(message, cause);
    }
}