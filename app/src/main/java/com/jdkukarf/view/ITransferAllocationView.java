package com.jdkukarf.view;

public interface ITransferAllocationView extends IBaseNetView {
    String getLogisticNo();

    String getProjectId();//获取仓库编码

    void goToTransferAllocationDetailActivity();
}
