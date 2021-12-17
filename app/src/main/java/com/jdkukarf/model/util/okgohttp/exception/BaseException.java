package com.jdkukarf.model.util.okgohttp.exception;

/**
 * Author: Jimmy Zhou
 * Date:   2018/11/12
 * Description:
 */

public class BaseException extends Exception {

    /* API错误*/
    public static final int API_ERROR = 0x0;
    /* 网络错误*/
    public static final int NETWORD_ERROR = 0x1;
    /* HTTP错误*/
    public static final int HTTP_ERROR = 0x2;
    /* JSON错误*/
    public static final int JSON_ERROR = 0x3;
    /* 未知错误*/
    public static final int UNKNOW_ERROR = 0x4;
    /* 运行时异常*/
    public static final int RUNTIME_ERROR = 0x5;
    /* 无法解析该域名*/
    public static final int UNKNOWHOST_ERROR = 0x6;
    /* 网络连接超时*/
    public static final int SOCKET_TIMEOUT_ERROR = 0x7;
    /* 无网络连接*/
    public static final int SOCKET_ERROR = 0x8;
    /* IP地址错误*/
    public static final int IP_ERROR = 0x9;

    //API异常
    //服务器错误
    public static final int ERROR_API_SYSTEM = 10000;
    //登录错误
    public static final int ERROR_API_LOGIN = 10001;
    //调用无效的API
    public static final int ERROR_API_PERMISSION = 10002;
    //账户被冻结
    public static final int ERROR_API_ACCOUNT = 10003;

    //HTTP异常
    public static final int ERROR_HTTP_400 = 400;
    public static final int ERROR_HTTP_404 = 404;
    public static final int ERROR_HTTP_500 = 500;
    public static final int ERROR_HTTP_503 = 503;

    private int code = -1;
    private String displayMessage;
    private int displayMessageCode;

    public BaseException() {}

    public int getCode() {
        return code;
    }

    public void setCode(int code) {
        this.code = code;
    }

    public String getDisplayMessage() {
        return displayMessage;
    }

    public void setDisplayMessage(String displayMessage) {
        this.displayMessage = displayMessage;
    }

    public int getDisplayMessageCode() {
        return displayMessageCode;
    }

    public void setDisplayMessageCode(int displayMessageCode) {
        this.displayMessageCode = displayMessageCode;
    }
}
