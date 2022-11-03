package com.jdkukarf.view;

/**
 * Created by jonny on 2022-09-27
 */
public interface IStandardRPConfirmView extends IBaseNetView {
    void toLastPage();

    void playErrorSoundPool();

    void playSuccessfulSoundPool();

    /**
     * 初始化适配器数据
     * @param data
     */
    void initAdataperData(String data);

    void initPageData();

    void initAdataper();
}
