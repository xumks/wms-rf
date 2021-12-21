package com.jdkukarf.model.entity;

import com.alibaba.fastjson.JSON;

/**
 * @Auth: yuxueqing
 * @Date: 2021-12-17
 * @Description: 接口返回值共用对象
 */
public class CommonResponseEntity extends BaseEntity {
    private static final int SUCCESS_FLAG = 0;

    private int returnCode;

    private String returnMessage;

    private Object returnData;

    public int getReturnCode() {
        return returnCode;
    }

    public void setReturnCode(int returnCode) {
        this.returnCode = returnCode;
    }

    public String getReturnMessage() {
        return returnMessage;
    }

    public void setReturnMessage(String returnMessage) {
        this.returnMessage = returnMessage;
    }

    public Object getReturnData() {
        return returnData;
    }

    public void setReturnData(Object returnData) {
        this.returnData = returnData;
    }

    @Override
    public String toString() {
        return "CommonResponseEntity{" +
                "returnCode=" + returnCode +
                ", returnMessage='" + returnMessage + '\'' +
                ", returnData=" + returnData +
                '}';
    }

    // 解析后端返回结果，是否成功
    public static Boolean checkResponseIsSuccess(String responseJsonStr) {
        CommonResponseEntity responseEntity = JSON.parseObject(responseJsonStr, CommonResponseEntity.class);
        int returnCode = responseEntity.getReturnCode();

        if (SUCCESS_FLAG == returnCode) {
            return true;
        }

        return false;
    }
}
