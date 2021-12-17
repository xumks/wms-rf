package com.jdkukarf.view;

public interface IInventBySerialNoView extends IBaseNetView {

    String getCountNo();//盘点单号

    String getLocCode();//库位

    void nextStep();
}
