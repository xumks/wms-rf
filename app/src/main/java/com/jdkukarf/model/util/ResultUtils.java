package com.jdkukarf.model.util;

import android.text.TextUtils;

import com.alibaba.fastjson.JSON;
import com.jdkukarf.model.entity.ResultEntity;

public class ResultUtils {
    public static String getResultData(String data) {
        if (TextUtils.isEmpty(data)) {
            return "";
        }
        ResultEntity resultEntity = JSON.parseObject(data, ResultEntity.class);
        if(resultEntity==null || resultEntity.getReturnData()==null){
            return "";
        }
        return JSON.toJSONString(resultEntity.getReturnData());
    }

    public static String getResultMsg(String data) {
        if (TextUtils.isEmpty(data)) {
            return "";
        }
        ResultEntity resultEntity = JSON.parseObject(data, ResultEntity.class);

        return resultEntity.getReturnMessage();
    }
}
