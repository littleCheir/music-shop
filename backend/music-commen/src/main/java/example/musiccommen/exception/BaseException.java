package example.musiccommen.exception;

/**
 * 自定义异常
 */
public class BaseException extends RuntimeException{

    public BaseException() {
    }

    public BaseException(String msg) {
        super(msg);
    }

}
