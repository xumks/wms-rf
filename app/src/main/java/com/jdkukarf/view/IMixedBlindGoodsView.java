package com.jdkukarf.view;

public interface IMixedBlindGoodsView extends IBaseNetView {

    String getAsnNo();

    String getOwnerCode();

    String getSkuCode();

    String getQtyAsnEa();

    String getSupplierCode();

    String getCarrierCode();

    String getTraceId();

    String getStatus();

    String getLocCode();

    void cleanViewSelectTraceId(String traceId);

    void startMixedBlindHome();

    String getModelNo();

    void setModelNo(String modelNo);
}
