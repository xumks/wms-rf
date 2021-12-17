package com.jdkukarf.model.util.okgohttp.exception;

import com.jdkukarf.R;


/**
 * Author: Jimmy Zhou
 * Date:   2018/11/12
 * Description:
 */
public class ErrorMessageFactory {

    public static int create(int code){

        int errorMsgCode = -1;
        switch (code){
            case BaseException.JSON_ERROR:
                errorMsgCode = R.string.json_error;
                break;
            case BaseException.SOCKET_TIMEOUT_ERROR:
                errorMsgCode = R.string.socket_timeout_error;
                break;
            case BaseException.SOCKET_ERROR:
                errorMsgCode = R.string.socket_error;
                break;
            case BaseException.UNKNOW_ERROR:
                errorMsgCode = R.string.unknow_error;
                break;
            case BaseException.ERROR_API_SYSTEM:
                errorMsgCode = R.string.error_api_system;
                break;
            case BaseException.ERROR_API_LOGIN:
                errorMsgCode = R.string.error_api_login;
                break;
            case BaseException.ERROR_API_ACCOUNT:
                errorMsgCode = R.string.error_api_account;
                break;
            case BaseException.ERROR_API_PERMISSION:
                errorMsgCode = R.string.error_api_permission;
                break;
            case BaseException.ERROR_HTTP_400:
                errorMsgCode = R.string.error_http_400;
                break;
            case BaseException.ERROR_HTTP_404:
                errorMsgCode = R.string.error_http_404;
                break;
            case BaseException.ERROR_HTTP_500:
            case BaseException.ERROR_HTTP_503:
                errorMsgCode = R.string.error_http_500;
                break;
            case BaseException.IP_ERROR:
                errorMsgCode = R.string.ip_error;
                break;
            case BaseException.HTTP_ERROR:
                errorMsgCode = R.string.http_error;
                break;
        }
        return errorMsgCode;
    }
}
