package com.jdkukarf.view;

public interface IBaseNetView {

    void showProgress();

    void hideProgress();

    String getMsg(int msgId);

    void showMsg(String msg);

    void showMsg(int msgId);

    void showMsgCode(int msg);

    String getHostUrl();

    boolean getIsNet();

    void toLogin(String msg);

    void toZSK(String code ,String message ,String pageId );
}
