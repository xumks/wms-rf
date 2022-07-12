package com.jdkukarf.view;

import com.jdkukarf.model.entity.SerialDetailNewEntity;

public interface ICompleteLoadConfirmView extends IBaseNetView {

    ///使序列号框启用并聚焦
    void requestSerialNumFocus();

    void initData();

    void initView();

    void playErrorSoundPool();

    void playSuccessfulSoundPool();

    // 获取序列号
    String getSerialNumber();

    void addAdapterData(SerialDetailNewEntity entity);

    // 删除适配器中数据
    void removeAdaptData(int position);

    void setLoadNo(String moveNo);

    String getLoadNo();

    /**
     * 回到上个页面
     */
    void goToLastPage();
}
