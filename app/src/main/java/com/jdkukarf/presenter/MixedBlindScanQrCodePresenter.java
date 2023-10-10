package com.jdkukarf.presenter;

import android.text.TextUtils;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.jdkukarf.R;
import com.jdkukarf.model.api.ApiServer;
import com.jdkukarf.model.entity.AsnHeardResponseEntity;
import com.jdkukarf.model.entity.SkuCodeEntity;
import com.jdkukarf.model.util.okgohttp.BaseObserver;
import com.jdkukarf.model.util.okgohttp.HttpRequest;
import com.jdkukarf.view.IMixedBlindScanQrCodeView;

/**
 * Created by Jimmy on 2019/1/18.
 */

public class MixedBlindScanQrCodePresenter extends BasePresenter {

    private IMixedBlindScanQrCodeView iMixedBlindScanQrCodeView;

    public MixedBlindScanQrCodePresenter(IMixedBlindScanQrCodeView iMixedBlindScanQrCodeView) {
        this.iMixedBlindScanQrCodeView = iMixedBlindScanQrCodeView;
    }

    public void getCheckSkuCode() {

        if(TextUtils.isEmpty(iMixedBlindScanQrCodeView.getSkuCode())){
            iMixedBlindScanQrCodeView.showMsg(R.string.ScanOrEnterProductCode);
            return;
        }
//        if(TextUtils.isEmpty(iMixedBlindScanQrCodeView.getOwnerCode())){
//            iMixedBlindScanQrCodeView.showMsg("获取货主编码出错，请返回上一页面重新选择货主!");
//            return;
//        }

        JSONObject jsonObject = new JSONObject();
        jsonObject.put("skuCode", iMixedBlindScanQrCodeView.getSkuCode());// 商品编码
        jsonObject.put("ownerCode", iMixedBlindScanQrCodeView.getOwnerCode());// 货主编码

        HttpRequest.postString(ApiServer.checkSkuCode, jsonObject)
                .subscribe(new BaseObserver<String>(iMixedBlindScanQrCodeView) {

                    @Override
                    protected void onSucceesBaseBean(String body) {
                        iMixedBlindScanQrCodeView.startMixedBlind(JSON.parseObject(body, SkuCodeEntity.class));
                    }
                });
    }
}
