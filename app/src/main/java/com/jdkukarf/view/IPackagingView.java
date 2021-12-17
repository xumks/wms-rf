package com.jdkukarf.view;

import com.jdkukarf.model.entity.AdvAsndetailsEntity;

import java.util.List;

/**
 * Created by Jimmy on 2019/7/26.
 */

public interface IPackagingView extends IBaseNetView {

    String getSerialNumber();

    String getLogisticNo();

    String getSoNo();

    String getTraceId();

    List<AdvAsndetailsEntity> getAdvAsndetails();

    List<Object> getAdapterData();

    void setBtnEnable(boolean b);

    void setDataView(String body);

    void setTraceId(String traceId);

    void cleanDataView();

    void initBluetoothDevice();
}
