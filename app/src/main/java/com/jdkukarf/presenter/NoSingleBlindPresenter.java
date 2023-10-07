package com.jdkukarf.presenter;

import android.text.TextUtils;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.jdkukarf.R;
import com.jdkukarf.model.api.ApiServer;
import com.jdkukarf.model.entity.AsnHeardResponseEntity;
import com.jdkukarf.model.util.okgohttp.BaseObserver;
import com.jdkukarf.model.util.okgohttp.HttpRequest;
import com.jdkukarf.view.INoSingleBlindView;

/**
 * Created by Jimmy on 2019/1/15.
 */

public class NoSingleBlindPresenter extends BasePresenter {

    private INoSingleBlindView iNoSingleBlindView;

    public NoSingleBlindPresenter(INoSingleBlindView iNoSingleBlindView) {
        this.iNoSingleBlindView = iNoSingleBlindView;
    }

    public void getWMSRF_RC_SaveAsnHeard(){

        if(TextUtils.isEmpty(iNoSingleBlindView.getOwnerCode())){
            iNoSingleBlindView.showMsg(R.string.ScanOrEnterOwnerCode);
            return;
        }
        if(TextUtils.isEmpty(iNoSingleBlindView.getAsnType())){
            iNoSingleBlindView.showMsg(R.string.SelectInventoryNumberType);
            return;
        }

        JSONObject jsonObject = new JSONObject();
        jsonObject.put("ownerCode", iNoSingleBlindView.getOwnerCode());//货主编码
        jsonObject.put("supplierCode", iNoSingleBlindView.getSupplierCode());//供应商pmcode
        jsonObject.put("carrierCode", iNoSingleBlindView.getCarrierCode()); //承运商pmcode
        jsonObject.put("asnType", iNoSingleBlindView.getAsnType());// 订单类型

        HttpRequest.postString(ApiServer.WMSRF_RC_SaveAsnHeard, jsonObject)
                .subscribe(new BaseObserver<String>(iNoSingleBlindView) {

                    @Override
                    protected void onSucceesBaseBean(String body) {
                        AsnHeardResponseEntity asnHeardResponse = JSON.parseObject(
                                JSON.parseObject(body).getString("asnHeardResponse"), AsnHeardResponseEntity.class);
                        iNoSingleBlindView.startNoSingleBlindDetail(asnHeardResponse);
                    }
                });

    }
}
