package com.jdkukarf.view;

import com.jdkukarf.model.entity.GetToBeExceHandleTaskWorkEntity;

import java.util.List;

public interface IElevatorPortAbnormalView extends IBaseNetView {
    String getSerialNo();

    String getPalletCode();

    void setSerialNo(String serialNo);

    void focusSerialNo();

    void setPalletCode(String palletCode);

    void focusPalletCode();

    void refresh(List<GetToBeExceHandleTaskWorkEntity.DetailListBean> data);

    List<GetToBeExceHandleTaskWorkEntity.DetailListBean> getList();
}
