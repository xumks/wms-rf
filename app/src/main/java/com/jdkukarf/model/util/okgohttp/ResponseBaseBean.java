package com.jdkukarf.model.util.okgohttp;


/**
 * Author: Jimmy Zhou
 * Date:   2018/11/12
 * Description:
 */

public class ResponseBaseBean{

    private int returnCode = -117;//0：表示成功，1表示业务失败；2：表示登录失效
    private String result;
    private String returnMessage;//访问失败的提示信息
    private String message;//访问失败的提示信息
    private String data;//返回结果。注意无论返回结果应该是一个列表还是单一元素，这个字段都会是一个列表。
    private boolean success;
    private int exeFlag;
    private String messagesAsString;//虚拟登录失败提示信息
    private String isPull;//扫描商品收货、序列号收货，错误的时候用来判断状态。
    private String errorCode;
    private String pageId;
    public int getReturnCode() {
        return returnCode;
    }

    public void setReturnCode(int returnCode) {
        this.returnCode = returnCode;
    }

    public String getResult() {
        return result;
    }

    public void setResult(String result) {
        this.result = result;
    }

    public String getReturnMessage() {
        return returnMessage;
    }

    public void setReturnMessage(String returnMessage) {
        this.returnMessage = returnMessage;
    }

    public String getData() {
        return data;
    }

    public void setData(String data) {
        this.data = data;
    }

    public boolean isSuccess() {
        return success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }

    public int getExeFlag() {
        return exeFlag;
    }

    public void setExeFlag(int exeFlag) {
        this.exeFlag = exeFlag;
    }

    public String getMessagesAsString() {
        return messagesAsString;
    }

    public void setMessagesAsString(String messagesAsString) {
        this.messagesAsString = messagesAsString;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getIsPull() {
        return isPull;
    }

    public void setIsPull(String isPull) {
        this.isPull = isPull;
    }

    public String getErrorCode() {
        return errorCode;
    }

    public void setErrorCode(String errorCode) {
        this.errorCode = errorCode;
    }

    public String getPageId() {
        return pageId;
    }

    public void setPageId(String pageId) {
        this.pageId = pageId;
    }
}
