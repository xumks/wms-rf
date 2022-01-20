package com.jdkukarf.view;

import com.jdkukarf.model.entity.ItemEntity;

import java.util.ArrayList;

public interface ICompleteLoadView extends IBaseNetView {

    //使车牌号框聚焦
    void requestCarNoFocus();

    void initView();

    void playErrorSoundPool();

    void setBody(String body);

    // 初始化下拉框
    void initSelectData(ArrayList<ItemEntity> itemEntityList);

    // 获取车牌号
    String getCarNo();

    // 获取调入仓库
    String getMoveInWhCode();

    // 打开确认页面
    void openConfirmActivity();

    void setLoadNo(String loadNo);

    String getLoadNo();
}
