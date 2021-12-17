package com.jdkukarf.model.util.okgohttp.exception;


import com.google.gson.JsonParseException;
import com.lzy.okgo.exception.HttpException;

import java.net.SocketException;
import java.net.SocketTimeoutException;

/**
 * Author: Jimmy Zhou
 * Date:   2018/11/12
 * Description:
 */
public class RxErrorHandler {

    private static class LazyHolder {
        private static final RxErrorHandler INSTANCE = new RxErrorHandler();
    }

    private RxErrorHandler (){}

    public static final RxErrorHandler getInstance() {
        return LazyHolder.INSTANCE;
    }

    public BaseException handlerError(Throwable e){
        BaseException exception = new BaseException();
        if(e instanceof SocketException){
            exception.setCode(BaseException.SOCKET_ERROR);
        }else if(e instanceof SocketTimeoutException){
            exception.setCode(BaseException.SOCKET_TIMEOUT_ERROR);
        }else if(e instanceof JsonParseException){
            exception.setCode(BaseException.JSON_ERROR);
        }else if(e instanceof ClassCastException){
            exception.setCode(BaseException.ERROR_API_SYSTEM);
        }else if(e instanceof IllegalArgumentException){
            exception.setCode(BaseException.IP_ERROR);
        }else if(e instanceof HttpException){
            if(e.getMessage().contains("400")){
                exception.setCode(BaseException.ERROR_HTTP_400);
            }else if(e.getMessage().contains("404")){
                exception.setCode(BaseException.ERROR_HTTP_404);
            }else if(e.getMessage().contains("500")){
                exception.setCode(BaseException.ERROR_HTTP_500);
            }else if(e.getMessage().contains("503")){
                exception.setCode(BaseException.ERROR_HTTP_503);
            }else{
                exception.setCode(BaseException.HTTP_ERROR);
            }
        }else  if(e instanceof BaseException) {
            exception.setCode(((BaseException) e).getCode());
        }
        if(exception.getCode() != -1){
            exception.setDisplayMessageCode(ErrorMessageFactory.create(exception.getCode()));
        }else{
            if(e.getMessage() == null){
                exception.setDisplayMessage(e.toString());
            }else {
                exception.setDisplayMessage(e.getMessage());
            }
        }
        return exception;
    }

}
