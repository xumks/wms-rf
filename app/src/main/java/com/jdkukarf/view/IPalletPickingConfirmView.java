package com.jdkukarf.view;

import com.jdkukarf.model.entity.SerialDetailRequest;
import com.jdkukarf.model.entity.StockLabelPrintEntity;

public interface IPalletPickingConfirmView extends IBaseNetView {

    void initView();

    String getSerialNumber();         //得到序列号输入框的值

    String getNumberShort();       //

    String getSoNo();

    String getLogisticNo();

    String getWaveNo();

    SerialDetailRequest getSerialDetail();

    void setViewData(SerialDetailRequest item);

    void setCounts(SerialDetailRequest item);

    void setPallets(String pallets);

    void scanSerialDetail(String skuCode);

    void scanSerialDetailAll(String body);

    void numberPickingSuccessfully();

    void playErrorSoundPool();

    long getTime();

    void setTime(long time);

    String getTrayCode();

    void setTrayCode(String traceId);

    void focus(boolean isTrayCode);

    void requestFocus();

    void print(String printTemplate);

    void printNotSerial(String body);

    void setPrintData(String body);

    void printZZMB();

    /**
     * 打印托盘码
     * @param detailListBean
     */
    void printStockLabel(StockLabelPrintEntity.DetailListBean detailListBean);
    /*
     * 清除扫描的的序列号信息
     */
    void clearScanInfo();
}
