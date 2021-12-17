package com.jdkukarf.view;

import com.jdkukarf.model.entity.AdvAsndetailsEntity;

import java.util.List;

/**
 * Created by Jimmy on 2019/7/25.
 */

public interface ICaseJoinView extends IBaseNetView {

    void requestFocus();

    String getSerialNumber();

    String getAsnNo();

    String getOwnerCode();

    List<AdvAsndetailsEntity> getAdvAsndetails();

    List<Object> getAdapterData();

    void caseJoinSuccessfully();
}
