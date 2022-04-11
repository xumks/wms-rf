package com.jdkukarf.view;

public interface ILoadingGoodsView extends IBaseNetView {
    String getLogisticNo();

    String getLocCode();

    void startLoadingGoodsDetail(String asnDetails);

    void cleanView();

    void playErrorSoundPool();

    /**
     * 获取装车号
     * @return
     */
    String getLdNo();
}
