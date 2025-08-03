package com.yupi.lantzSS.common;

/**
 * 返回工具类
 *
  
 */
public class ResultUtils {

    /**
     * 成功
     *
     * @param data
     * @param <T>
     * @return
     */
    public static <T> com.yupi.lantzSS.common.BaseResponse<T> success(T data) {
        return new com.yupi.lantzSS.common.BaseResponse<>(0, data, "ok");
    }

    /**
     * 失败
     *
     * @param errorCode
     * @return
     */
    public static com.yupi.lantzSS.common.BaseResponse error(ErrorCode errorCode) {
        return new com.yupi.lantzSS.common.BaseResponse<>(errorCode);
    }

    /**
     * 失败
     *
     * @param code
     * @param message
     * @return
     */
    public static com.yupi.lantzSS.common.BaseResponse error(int code, String message) {
        return new com.yupi.lantzSS.common.BaseResponse(code, null, message);
    }

    /**
     * 失败
     *
     * @param errorCode
     * @return
     */
    public static com.yupi.lantzSS.common.BaseResponse error(ErrorCode errorCode, String message) {
        return new com.yupi.lantzSS.common.BaseResponse(errorCode.getCode(), null, message);
    }
}
