package com.jdkukarf.view;

import com.jdkukarf.model.entity.SkuCodeEntity;

public interface IMixedBlindScanQrCodeView extends IBaseNetView {

    String getSkuCode();

    String getOwnerCode();

    void startMixedBlind(SkuCodeEntity skuCodeEntity);
}
