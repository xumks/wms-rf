package com.jdkukarf.view;

/**
 * 拣货派单
 */
public interface IPackagingDispatchView extends IBaseNetView {
    // 获取出库单号
    public String getOutBillNo();

    // 获取工号
    public String getEmployeeNo();

    // 获取装载号
    public String getLoadingNo();

    // 设置页面数据
    public void setViewData(String body);

    // 校验页面数据是否符合要求
    public String validViewData();

    // 清除页面数据
    void cleanView();

    // 禁用开始拣货按钮
    void disableConfirmBtn();

    // 开启开始拣货按钮
    public void enableConfirmBtn();

}
