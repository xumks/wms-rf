package com.jdkukarf.view;

import com.jdkukarf.model.entity.AsnHeardResponseEntity;

public interface INoSingleBlindView extends IBaseNetView{

    String getOwnerCode();

    String getSupplierCode();

    String getCarrierCode();

    String getAsnType();

    void startNoSingleBlindDetail(AsnHeardResponseEntity asnHeardResponse);
}
