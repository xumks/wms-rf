package com.jdkukarf.view;

import com.jdkukarf.model.entity.SerialDetailEntity;
import com.jdkukarf.model.entity.SerialDetailNewEntity;

public interface ICompleteMoveView extends IBaseNetView {

    //使序列号框启用并聚焦
    void requestSerialNumFocus();

    void initData();

    void initView();

    void playErrorSoundPool();

    // 获取序列号
    String getSerialNumber();

    void addAdapterData(SerialDetailNewEntity entity);

    // 删除适配器中数据
    void removeAdaptData(int position);

    void setMoveNo(String moveNo);

    String getMoveNo();
}
