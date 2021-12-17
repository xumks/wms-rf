package com.jdkukarf.view;

import com.jdkukarf.model.entity.SerialDetailEntity;

import java.util.List;

public interface IMixedBlindSerialView extends IBaseNetView {

    String getAsnNo();

    String getOwnerCode();

    String getTraceId();

    String getSkuCode();

    String getSerialNo();

    String getPallet();

    String getSerialStatus();

    List<Object> getAdapterData();

    void cleanViewSelectTraceId(String traceId);

    void setTraceId(String traceId);

    void addAdapterData(SerialDetailEntity serialDetail);

    void startMixedBlindHome();

    String getType();
}
