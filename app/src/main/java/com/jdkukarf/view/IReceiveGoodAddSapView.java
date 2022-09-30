package com.jdkukarf.view;

import com.jdkukarf.model.entity.SerialDetailEntity;

import java.util.List;

public interface IReceiveGoodAddSapView extends IBaseNetView {

    String getReceiptNo();                     //获取入库单

    String getPallet();                     //获取托盘值

    String getTrackNo();                    //获取跟踪号的值

    String getSerialNumber();               //获取序列号的值

    List<Object> getAdapterData();

    void setPalletLayoutVisibility(int v);

    void setTrackNoLayoutVisibility(int v);

    void setTrackNo(String traceId);

    void setCountText(int s);

    void setPalletText(int s);

    void setPalletFocusable(boolean b);

    void setReceiptNoFocusable(boolean b);

    void setTrackNoFocusable(boolean b);

    boolean getPalletFocused();

    boolean getSerialNumberFocused();

    void requestFocus();

    void setAdapterData();

    void setAdapter(SerialDetailEntity entity);

    void setPallet(String serialNum);

    void setScanPallet(String scanPallet);

    void getTrackNoFocused();

    void setReceiptNo(String receiptNo);

    void setCheckBoxVisibility(int v);

    void clearAdapter();

    void playErrorSoundPool();

    void startActivity(int code);

    void showAddConfirmDialog();

    void showScannedAndUnRcvQty(String scanedQty,String unRcvQty);
}
