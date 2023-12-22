package com.jdkukarf.presenter;

import android.text.TextUtils;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.jdkukarf.R;
import com.jdkukarf.global.Constants;
import com.jdkukarf.model.api.ApiServer;
import com.jdkukarf.model.entity.DataEntity;
import com.jdkukarf.model.entity.ItemEntity;
import com.jdkukarf.model.util.Utils;
import com.jdkukarf.model.util.okgohttp.BaseObserver;
import com.jdkukarf.model.util.okgohttp.HttpRequest;
import com.jdkukarf.model.util.okgohttp.ResponseBaseBean;
import com.jdkukarf.view.IInventorySearchView;
import com.jdkukarf.view.INumberPickingView;

/**
 * Created by 89005386 on 2019/1/7.
 */

public class InventorySearchPresenter extends BasePresenter {

    private IInventorySearchView iInventorySearchView;

    public InventorySearchPresenter(IInventorySearchView iInventorySearchView) {
        this.iInventorySearchView = iInventorySearchView;
    }

    //点击下一步方法
    public void getWMSRF_PK_GetPick() {
        if (TextUtils.isEmpty(iInventorySearchView.getLocation()) &&
                TextUtils.isEmpty(iInventorySearchView.getBarcode())) {
            iInventorySearchView.showMsg(R.string.ScanOrInputLocationOrBarcode);
            return;
        }

        if (!TextUtils.isEmpty(iInventorySearchView.getLocation())){
            getWMSRF_INV_QueryLocInv();
        }else{
            getWMSRF_INV_QuerySkuLocInv();
        }
    }

    //查询商品库位库存信息
    public void getWMSRF_INV_QuerySkuLocInv(){
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("locationCode", iInventorySearchView.getLocation());
        jsonObject.put("skuCode",  Utils.getProductCode(iInventorySearchView.getBarcode()));
        jsonObject.put("modelNo",  Utils.getModelNo(iInventorySearchView.getBarcode()));
        jsonObject.put("pageSize", "1");
        jsonObject.put("whCode", iInventorySearchView.getProjectId());

        HttpRequest.postString(ApiServer.querySkuLocInv, jsonObject)
                .subscribe(new BaseObserver<String>(iInventorySearchView) {

                    @Override
                    protected void onSucceesBaseBean(String body) {
                        iInventorySearchView.setBody(body);
                    }

                    @Override
                    protected void onCodeError(ResponseBaseBean t) {
                        super.onCodeError(t);
                    }
                });
    }

    //查询商库位库存信息
    public void getWMSRF_INV_QueryLocInv(){
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("locationCode", iInventorySearchView.getLocation());
        jsonObject.put("skuCode",  Utils.getProductCode(iInventorySearchView.getBarcode()));
        jsonObject.put("modelNo",  Utils.getModelNo(iInventorySearchView.getBarcode()));
        jsonObject.put("pageSize", "1");
        jsonObject.put("whCode", iInventorySearchView.getProjectId());

        HttpRequest.postString(ApiServer.queryLocInv, jsonObject)
                .subscribe(new BaseObserver<String>(iInventorySearchView) {

                    @Override
                    protected void onSucceesBaseBean(String body) {
                        iInventorySearchView.setBody(body);
                    }

                    @Override
                    protected void onCodeError(ResponseBaseBean t) {
                        super.onCodeError(t);
                    }
                });
    }
}
