package com.jdkukarf.view;

import com.jdkukarf.model.entity.EscoEntity;
import com.jdkukarf.model.entity.ItemEntity;

import java.util.ArrayList;

public interface ITransfersPickingActivityView extends IBaseNetView {

    void cleanView();

    void cleanData();
    // 获取调入仓库
    String getMoveInWhCode();
    // 初始化仓库下拉框
    void initWhSelectData(ArrayList<ItemEntity> itemEntityList);

    // 初始化基地下拉框
    void initBaseSelectData(ArrayList<ItemEntity> itemEntityList);

    void playErrorSoundPool();

    void initView();

    String getSerialNumber();         //得到序列号输入框的值

    void scanSerialNext(String body);

    void requestFocus();

    /**
     * 默认选中当前基地
     */
    void setDefaultBase();
}
