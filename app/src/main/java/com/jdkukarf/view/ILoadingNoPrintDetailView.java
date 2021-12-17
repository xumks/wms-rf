package com.jdkukarf.view;

import com.jdkukarf.model.entity.RfPrintLabelScanSerialNumberEntity;

public interface ILoadingNoPrintDetailView extends IBaseNetView {
    String getLoadingNo();

    String getBarcode();

    void scan(boolean isPrint,String json);
}
