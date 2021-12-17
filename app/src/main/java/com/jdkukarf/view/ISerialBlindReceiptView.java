package com.jdkukarf.view;

import com.jdkukarf.model.entity.ItemEntity;

import java.util.List;

public interface ISerialBlindReceiptView extends IBaseNetView {

    void setItemData(List<ItemEntity> rfSeleteDetail_response);
}
