package com.jdkukarf.view;

import com.jdkukarf.model.entity.SerialDetailEntity;

import java.util.List;

/**
 * 序列号取消拣货
 * created by yuxueqing on 2023-08-10
 */
public interface ICancelSerialPickingView extends IBaseNetView {

    /**
     * 获取序列号控件的值
     *
     * @return
     */
    String getSerialNumber();

    /**
     * 获取上架库位
     *
     * @return
     */
    String getLocCode();

    List<Object> getAdapterData();

    void playErrorSoundPool();

    void addAdapterData(SerialDetailEntity serialDetailEntity);

    void cleanView();

    void cleanData();
}
