package com.jdkukarf.view;

import com.jdkukarf.model.entity.ItemEntity;

import java.util.List;

public interface IInventorySearchView extends IBaseNetView {

    String getLocation();//获取库位输入框的值

    String getBarcode();//获取条码输入框的值

    String getProjectId();//获取仓库编码

    void setBody(String body);

}
