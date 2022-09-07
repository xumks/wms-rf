package com.jdkukarf.view;

import com.alibaba.fastjson.JSONObject;
import com.jdkukarf.model.entity.QueryTrayingResponseEntity;

public interface ITaskCancelView extends IBaseNetView {

    String getPalletCode();

    void setPalletCode(String palletCode);

    void cleanData();

    void requestFocus();

}
