package com.jdkukarf.presenter;

import android.text.TextUtils;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.jdkukarf.R;
import com.jdkukarf.model.api.ApiServer;
import com.jdkukarf.model.util.okgohttp.BaseObserver;
import com.jdkukarf.model.util.okgohttp.HttpRequest;
import com.jdkukarf.view.IMixedSapBlindSingleView;

/**
 * Created by Jimmy on 2019/1/21.
 */

public class MixedSapBlindSinglePresenter extends BasePresenter{

    private IMixedSapBlindSingleView iMixedBlindSingleView;

    public MixedSapBlindSinglePresenter(IMixedSapBlindSingleView iMixedSapBlindSingleView) {
        this.iMixedBlindSingleView = iMixedSapBlindSingleView;
    }

    public void getCheckMixAsnNo(){

        if(TextUtils.isEmpty(iMixedBlindSingleView.getAsnNo())){
            iMixedBlindSingleView.showMsg(R.string.ScanOrEnterReceiptNumber);
            return;
        }

        JSONObject jsonObject = new JSONObject();
        jsonObject.put("asnNo", iMixedBlindSingleView.getAsnNo());

        HttpRequest.postString(ApiServer.checkMixAsnNo, jsonObject)
                .subscribe(new BaseObserver<String>(iMixedBlindSingleView) {

                    @Override
                    protected void onSucceesBaseBean(String body) {
                        iMixedBlindSingleView.setAndStart(JSON.parseObject(body).getString("ownerCode"));
                    }
                });
    }

    public void getGetAsnNoByAllotSo(){

        JSONObject jsonObject = new JSONObject();
        jsonObject.put("allotSoNo", iMixedBlindSingleView.getAllotSoNo());

        HttpRequest.postString(ApiServer.GetAsnNoByAllotSo, jsonObject)
                .subscribe(new BaseObserver<String>(iMixedBlindSingleView) {

                    @Override
                    protected void onSucceesBaseBean(String body) {
                        iMixedBlindSingleView.setAsnNo(JSON.parseObject(body).getString("asnNo"));
                    }
                });
    }
}
