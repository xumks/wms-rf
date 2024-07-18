package com.jdkukarf.view;

public interface ILoginView extends IBaseNetView {

    String getPhone();

    String getPassWord();

    boolean getChkRememberPwd();

    void goToServer();

    void saveHostUrl();

    void saveUserPhoneAndPws();

    void goToHome();

    void saveUserInfo(String result);

    void finish();

    void apkDownload(String data);
    boolean checkAutoUpdate(String data);

//    void checkVersion();

}
