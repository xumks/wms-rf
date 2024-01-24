package com.jdkukarf.view;


public interface ILoadingReviewView extends IBaseNetView{
    String getSerialNo();

    String getLoadingNo();

    void playFailSound();

    void playSuccessSound();

    void failConfirm(String msg);

    void loadNoRequestFocus();
}
