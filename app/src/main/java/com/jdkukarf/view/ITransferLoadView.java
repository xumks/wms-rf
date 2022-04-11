package com.jdkukarf.view;

import com.jdkukarf.model.entity.ItemEntity;

import java.util.ArrayList;

public interface ITransferLoadView extends IBaseNetView {

    //使车牌号框聚焦
    void requestCarNoFocus();

    void initView();

    void playErrorSoundPool();

    void setBody(String body);

    // 获取车牌号
    String getCarNo();

    // 打开确认页面
    void openConfirmActivity();

    void setLdNo(String loadNo);

    String getLdNo();
}
