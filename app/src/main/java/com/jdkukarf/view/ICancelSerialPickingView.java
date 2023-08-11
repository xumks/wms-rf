package com.jdkukarf.view;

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

    List<Object> getAdapterData();

    void playErrorSoundPool();

    void cleanData();

    void setViewEnabled(boolean b);

    void addAdapterData(String ownerCode, String ownerName);
}
