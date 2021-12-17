package com.jdkukarf.view;

import com.jdkukarf.model.entity.AdvAsndetailsEntity;
import com.jdkukarf.model.entity.ItemEntity;

import java.util.List;

/**
 * Created by Jimmy on 2019/7/25.
 */

public interface IRefuseView extends IBaseNetView {

    void requestFocus();

    String getSerialNumber();

    String getAsnNo();

    String getRemark();

    List<Object> getAdapterData();

    void setItemData(List<ItemEntity> rfSeleteDetail_response);

    void refuseSuccessfully();
}
