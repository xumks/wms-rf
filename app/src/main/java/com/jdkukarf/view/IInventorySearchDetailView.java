package com.jdkukarf.view;

import com.jdkukarf.model.entity.QueryLocInvEntity;
import com.jdkukarf.model.entity.QuerySkuLocInvEntity;

import java.util.List;

public interface IInventorySearchDetailView extends IRecyclerView {
    String getLocation();//获取库位输入框的值

    String getBarcode();//获取条码输入框的值

    String getQrCode();

    String getProjectId();//获取仓库编码

    void addAllQueryLocInv(List<QueryLocInvEntity> queryLocInvResponse);

    void addQueryLocInv(List<QueryLocInvEntity> queryLocInvResponse);

    void addAllQuerySkuLocInv(List<QuerySkuLocInvEntity> querySkuLocInvResponse);

    void addQuerySkuLocInv(List<QuerySkuLocInvEntity> querySkuLocInvResponse);
}
