package com.jdkukarf.view;

import java.util.List;

public interface IPalletChangeAddView extends IBaseNetView {

    String getLoadingNo();                     //获取装载号

    String getPalletCode();                    //获取托盘号的值

    String getSerialNumber();               //获取序列号的值

    void setLoadingNo(String loadingNo);

    void setPalletCode(String palletCode);

    List<String> getAdapterData();

    boolean getSerialNumberFocused();

    void requestFocus();

    void setAdapterData();

    void setAdapter(String entity);

    void setCheckBoxVisibility(int v);

    void clearAdapter();

    void playErrorSoundPool();

    void showAddConfirmDialog();

    void setCountText(int s);
}
