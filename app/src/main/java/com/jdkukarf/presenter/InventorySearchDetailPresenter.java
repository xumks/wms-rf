package com.jdkukarf.presenter;

import android.text.TextUtils;
import android.view.View;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.jdkukarf.R;
import com.jdkukarf.global.Constants;
import com.jdkukarf.model.api.ApiServer;
import com.jdkukarf.model.entity.OwnerDetailResponseEntity;
import com.jdkukarf.model.entity.QueryLocInvEntity;
import com.jdkukarf.model.entity.QuerySkuLocInvEntity;
import com.jdkukarf.model.util.Utils;
import com.jdkukarf.model.util.okgohttp.BaseObserver;
import com.jdkukarf.model.util.okgohttp.HttpRequest;
import com.jdkukarf.model.util.okgohttp.ResponseBaseBean;
import com.jdkukarf.view.IInventorySearchDetailView;
import com.jdkukarf.view.IInventorySearchDetailView;

import java.util.List;

/**
 * Created by 89005386 on 2019/1/7.
 */

public class InventorySearchDetailPresenter extends BasePresenter {

    private IInventorySearchDetailView iInventorySearchDetailView;

    public InventorySearchDetailPresenter(IInventorySearchDetailView iInventorySearchDetailView) {
        this.iInventorySearchDetailView = iInventorySearchDetailView;
    }

    public void loadData(){
        if (TextUtils.isEmpty(iInventorySearchDetailView.getBarcode())){
            getWMSRF_INV_QueryLocInv();
        }else{
            getWMSRF_INV_QuerySkuLocInv();
        }
    }

    //查询商品库位库存信息
    public void getWMSRF_INV_QueryLocInv(){
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("locationCode", iInventorySearchDetailView.getLocation());
        jsonObject.put("skuCode",  iInventorySearchDetailView.getBarcode());
        jsonObject.put("pageSize", iInventorySearchDetailView.getPageindex());
        jsonObject.put("whCode", iInventorySearchDetailView.getProjectId());

        HttpRequest.postString(ApiServer.queryLocInv, jsonObject)
                .subscribe(new BaseObserver<String>(iInventorySearchDetailView) {

                    @Override
                    protected void onSucceesBaseBean(String body) {
                        List<QueryLocInvEntity> querySkuLocInvResponse = JSON.parseArray(
                                JSON.parseObject(body).getString("queryLocInvBeans"), QueryLocInvEntity.class);
                        if (querySkuLocInvResponse.size() == 0 && iInventorySearchDetailView.getPageindex() == 1) {
                            iInventorySearchDetailView.setSRLVisibility(View.GONE);
                            iInventorySearchDetailView.setHintVisibility(View.VISIBLE);
                            return;
                        } else if (querySkuLocInvResponse.size() == 0) {
                            iInventorySearchDetailView.setAdapterEnableLoadMore(false);
                            iInventorySearchDetailView.setSRLEnabled(true);
                            iInventorySearchDetailView.showMsg(R.string.DataNotFound);
                            return;
                        } else {
                            iInventorySearchDetailView.setSRLVisibility(View.VISIBLE);
                            iInventorySearchDetailView.setHintVisibility(View.GONE);
                        }

                        if (iInventorySearchDetailView.getPageindex() == 1) {
                            iInventorySearchDetailView.addAllQueryLocInv(querySkuLocInvResponse);
                            iInventorySearchDetailView.setSRLRefreshing(false);
//                            iInventorySearchDetailView.setAdapterEnableLoadMore(true);
                            iInventorySearchDetailView.moveToPosition(0);
                        } else {
                            iInventorySearchDetailView.addQueryLocInv(querySkuLocInvResponse);
                            iInventorySearchDetailView.setSRLEnabled(true);
                        }

                        if (querySkuLocInvResponse.size() <= 0) {
                            iInventorySearchDetailView.setOnLoadMoreListener(false);
                        } else {
                            iInventorySearchDetailView.setOnLoadMoreListener(true);
                        }
                    }

                    @Override
                    protected void onCodeError(ResponseBaseBean t) {
                        super.onCodeError(t);
                        iInventorySearchDetailView.setHintVisibility(View.VISIBLE);
                        iInventorySearchDetailView.setSRLVisibility(View.GONE);
                    }
                });
    }

    //查询商库位库存信息
    public void getWMSRF_INV_QuerySkuLocInv(){
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("locationCode", iInventorySearchDetailView.getLocation());
        jsonObject.put("skuCode", iInventorySearchDetailView.getBarcode());
        jsonObject.put("pageSize", iInventorySearchDetailView.getPageindex());
        jsonObject.put("whCode", iInventorySearchDetailView.getProjectId());
        if(!TextUtils.isEmpty(iInventorySearchDetailView.getQrCode())){
            jsonObject.put("modelNo", Utils.getModelNo(iInventorySearchDetailView.getQrCode()));
        }

        HttpRequest.postString(ApiServer.querySkuLocInv, jsonObject)
                .subscribe(new BaseObserver<String>(iInventorySearchDetailView) {


                    @Override
                    protected void onSucceesBaseBean(String body) {
                        List<QuerySkuLocInvEntity> querySkuLocInvResponse = JSON.parseArray(
                                JSON.parseObject(body).getString("querySkuLocInvBeans"), QuerySkuLocInvEntity.class);
                        if (querySkuLocInvResponse.size() == 0 && iInventorySearchDetailView.getPageindex() == 1) {
                            iInventorySearchDetailView.setSRLVisibility(View.GONE);
                            iInventorySearchDetailView.setHintVisibility(View.VISIBLE);
                            return;
                        } else if (querySkuLocInvResponse.size() == 0) {
                            iInventorySearchDetailView.setAdapterEnableLoadMore(false);
                            iInventorySearchDetailView.setSRLEnabled(true);
                            iInventorySearchDetailView.showMsg(R.string.DataNotFound);
                            return;
                        } else {
                            iInventorySearchDetailView.setSRLVisibility(View.VISIBLE);
                            iInventorySearchDetailView.setHintVisibility(View.GONE);
                        }

                        if (iInventorySearchDetailView.getPageindex() == 1) {
                            iInventorySearchDetailView.addAllQuerySkuLocInv(querySkuLocInvResponse);
                            iInventorySearchDetailView.setSRLRefreshing(false);
                            iInventorySearchDetailView.setAdapterEnableLoadMore(true);
                            iInventorySearchDetailView.moveToPosition(0);
                        } else {
                            iInventorySearchDetailView.addQuerySkuLocInv(querySkuLocInvResponse);
                            iInventorySearchDetailView.setSRLEnabled(true);
                        }
                        if (querySkuLocInvResponse.size() <= 0) {
                            iInventorySearchDetailView.setOnLoadMoreListener(false);
                        } else {
                            iInventorySearchDetailView.setOnLoadMoreListener(true);
                        }
                    }

                    @Override
                    protected void onCodeError(ResponseBaseBean t) {
                        super.onCodeError(t);
                        iInventorySearchDetailView.setHintVisibility(View.VISIBLE);
                        iInventorySearchDetailView.setSRLVisibility(View.GONE);
                    }
                });
    }
}
