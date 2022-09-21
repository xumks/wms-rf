package com.jdkukarf.view;

public interface IStandardRPView extends IBaseNetView {
    void initView();

    void playErrorSoundPool();

    void openConfirmActivity(String body);

    void setRpNoFocus();
}
