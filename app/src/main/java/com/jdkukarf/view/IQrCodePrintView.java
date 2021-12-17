package com.jdkukarf.view;

/**
 * Created by Jimmy on 2019/7/26.
 */

public interface IQrCodePrintView extends IBaseNetView {

    String getPrintNumber();

    void setData(String body);
}
