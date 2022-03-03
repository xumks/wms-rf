package com.jdkukarf.presenter;

import android.text.TextUtils;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.jdkukarf.model.api.ApiServer;
import com.jdkukarf.model.util.okgohttp.BaseObserver;
import com.jdkukarf.model.util.okgohttp.HttpRequest;
import com.jdkukarf.model.util.okgohttp.ResponseBaseBean;
import com.jdkukarf.view.ILoadingGoodsView;

/**
 * Created by Jimmy on 2019/4/18.
 */

public class LoadingGoodsPresenter extends BasePresenter{

    private ILoadingGoodsView iLoadingGoodsView;

    public LoadingGoodsPresenter(ILoadingGoodsView iLoadingGoodsView) {
        this.iLoadingGoodsView = iLoadingGoodsView;
    }

    public void getRfScanLoad() {
        if(TextUtils.isEmpty(iLoadingGoodsView.getLdNo())){
            iLoadingGoodsView.showMsg("请扫描或输入装车号！");
            iLoadingGoodsView.playErrorSoundPool();
            return;
        }
        if(TextUtils.isEmpty(iLoadingGoodsView.getLogisticNo())){
            iLoadingGoodsView.showMsg("请扫描或输入装载号！");
            iLoadingGoodsView.playErrorSoundPool();
            return;
        }

        JSONObject jsonObject = new JSONObject();
        jsonObject.put("logisticNo", iLoadingGoodsView.getLogisticNo());
        jsonObject.put("ldNo", iLoadingGoodsView.getLdNo());

        HttpRequest.postString(ApiServer.RfScanLoad, jsonObject)
                .subscribe(new BaseObserver<String>(iLoadingGoodsView) {

                    @Override
                    protected void onSucceesBaseBean(String body) {
                        iLoadingGoodsView.startLoadingGoodsDetail(JSON.parseObject(body).getString("asnDetails"));
                    }

                    @Override
                    protected void onCodeError(ResponseBaseBean t) {
                        super.onCodeError(t);
                        iLoadingGoodsView.playErrorSoundPool();
                    }
                });

    }

    public void getRfReceiveByOne() {

        if(TextUtils.isEmpty(iLoadingGoodsView.getLogisticNo())){
            iLoadingGoodsView.showMsg("请扫描或输入装载号！");
            iLoadingGoodsView.playErrorSoundPool();
            return;
        }

        if(TextUtils.isEmpty(iLoadingGoodsView.getLocCode())){
            iLoadingGoodsView.showMsg("请扫描或输入暂存库位！");
            iLoadingGoodsView.playErrorSoundPool();
            return;
        }

        JSONObject jsonObject = new JSONObject();
        jsonObject.put("logisticNo", iLoadingGoodsView.getLogisticNo());
        jsonObject.put("locCode", iLoadingGoodsView.getLocCode());

        HttpRequest.postString(ApiServer.rfReceiveByOne, jsonObject)
                .subscribe(new BaseObserver<String>(iLoadingGoodsView) {

                    @Override
                    protected void onSucceesBaseBean(String body) {
                        iLoadingGoodsView.showMsg("一键收货成功！");
                        iLoadingGoodsView.cleanView();
                    }

                    @Override
                    protected void onCodeError(ResponseBaseBean t) {
                        super.onCodeError(t);
                        iLoadingGoodsView.playErrorSoundPool();
                    }
                });

    }
}
