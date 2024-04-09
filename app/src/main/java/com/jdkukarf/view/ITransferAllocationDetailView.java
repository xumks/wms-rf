package com.jdkukarf.view;

import com.alibaba.fastjson.JSONObject;

public interface ITransferAllocationDetailView extends IBaseNetView {
    JSONObject getDataRequest();

    void showData(JSONObject data);

    JSONObject getConfirmRequest();

    void showDataNew(JSONObject data);

    void showUnAllocData(JSONObject data);

    JSONObject getUnAllocationRequest();

    void playErrorSound();
}
