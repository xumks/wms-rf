package com.jdkukarf.view;

import com.jdkukarf.model.entity.SerialDetailNewEntity;

import java.util.List;

public interface ICompleteMoveView extends IBaseNetView {

    //使序列号框启用并聚焦
    void requestSerialNumFocus();

    void initData();

    void initView();

    void playErrorSoundPool();

    // 获取序列号
    String getSerialNumber();

    // 向适配器中添加数据
    void addAdapterData(SerialDetailNewEntity entity);

    // 删除适配器中数据
    void removeAdaptData(int position);

    void setMoveNo(String moveNo);

    // 给移动单号赋值
    String getMoveNo();

    // 获取适配器数据
    List<Object> getAdapterData();
}
