package com.jdkukarf.view;

public interface IStandardRPView extends IBaseNetView {
    void initView();

    void playErrorSoundPool();

    void openConfirmActivity(String body);

    void setTargetLocNoFocus();

    /**
     * 聚焦到补货单号上
     * @return
     */
    void setRpNoFocus();

    /**
     * 获取补货单号
     * @return
     */
    String getRpNo();
    /**
     * 获取补货任务id
     * @return
     */
    String getRpTaskId();
    /**
     * 获取补货计划单号
     * @return
     */
    String getRpPlanNo();

    /**
     * 获取物料编码
     * @return
     */
    String getSkuCode();

    /**
     * 获取目标库位
     * @return
     */
    String getTargetLoc();
}
