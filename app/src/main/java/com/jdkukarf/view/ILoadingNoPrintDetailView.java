package com.jdkukarf.view;

import com.jdkukarf.model.entity.RfPrintLabelScanSerialNumberEntity;

public interface ILoadingNoPrintDetailView extends IBaseNetView {
    String getLoadingNo();

    void setLoadingNo(String loadingNo);

    String getBarcode();

    void scan(boolean isPrint,String json);

    /**
     * 设置打印数据
     * @param body
     */
    void setPrintData(String body);

    void requestFocus();
}
