package com.jdkukarf.view;

import com.jdkukarf.model.entity.GetInvBySerialNoResponseEntity;
import com.jdkukarf.model.entity.SerialDetailRequest;

public interface IReturnLocationPalletDetailView extends IBaseNetView {

    void initView();

    String getSerialNumber();         //得到序列号输入框的值

    String getNumberShort();       //

    String getSoNo();

    String getLogisticNo();

    void setViewData(GetInvBySerialNoResponseEntity getInvBySerialNoResponseEntity);

    void setPalletCode(String pallet);

    void scanSerialDetail(GetInvBySerialNoResponseEntity getInvBySerialNoResponseEntity);

    void playErrorSoundPool();

    long getTime();

    void setTime(long time);

    String getTrayCode();

    GetInvBySerialNoResponseEntity getSerialDetail();

    void focus(boolean isTrayCode);

    void setNumbers(String scanQty,String qtypkPl);
}
