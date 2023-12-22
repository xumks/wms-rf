package com.jdkukarf.presenter;

import android.text.TextUtils;
import android.view.View;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.jdkukarf.R;
import com.jdkukarf.global.Constants;
import com.jdkukarf.model.api.ApiServer;
import com.jdkukarf.model.entity.AsnResponseEntity;
import com.jdkukarf.model.util.okgohttp.BaseObserver;
import com.jdkukarf.model.util.okgohttp.HttpRequest;
import com.jdkukarf.model.util.okgohttp.ResponseBaseBean;
import com.jdkukarf.view.IScanSelectGoodsListView;

import java.util.ArrayList;
import java.util.List;

/**
 * Created by Jimmy on 2019/1/9.
 */

public class ScanSelectGoodsListPresenter extends BasePresenter {

    private IScanSelectGoodsListView iScanSelectGoodsListView;

    public ScanSelectGoodsListPresenter(IScanSelectGoodsListView iScanSelectGoodsListView) {
        this.iScanSelectGoodsListView = iScanSelectGoodsListView;
    }

    @Override
    public void loadData() {
        super.loadData();
        switch (iScanSelectGoodsListView.getStatus()) {
            case Constants.COMMODITY_CODE:
                getWMSRF_RC_QueryAsnDetailByTraceIDOrSku(iScanSelectGoodsListView.isTotal());
                break;
        }
    }

    /**
     *
     * @param isTotal 扫描商品收货页面的选择，返回false
     */
    public void getWMSRF_RC_QueryAsnDetailByTraceIDOrSku(boolean isTotal) {

        JSONObject jsonObject = new JSONObject();
        jsonObject.put("asnNo", iScanSelectGoodsListView.getReceiptNo());
        jsonObject.put("skuCode", "");
        jsonObject.put("funType", "2");

        HttpRequest.postString(ApiServer.WMSRF_RC_QueryAsnDetailByTraceIDOrSku, jsonObject)
                .subscribe(new BaseObserver<String>(iScanSelectGoodsListView) {

                    @Override
                    protected void onSucceesBaseBean(String body) {
                        List<AsnResponseEntity> asnResponse = JSON.parseArray(
                                JSON.parseObject(body).getString("asnResponse"), AsnResponseEntity.class);
                        List<AsnResponseEntity> currentAsnResponse = new ArrayList<>();

                        if (!isTotal) {
                            for (AsnResponseEntity entity : asnResponse) {
                                if (!TextUtils.equals("Y", entity.isSerial)) {
                                    currentAsnResponse.add(entity);
                                }
                            }
                        }else{
                            currentAsnResponse.addAll(asnResponse);
                        }
                        if (currentAsnResponse.size() == 0 && iScanSelectGoodsListView.getPageindex() == 1) {
                            iScanSelectGoodsListView.setSRLVisibility(View.GONE);
                            iScanSelectGoodsListView.setHintVisibility(View.VISIBLE);
                            return;
                        } else if (currentAsnResponse.size() == 0) {
                            iScanSelectGoodsListView.setAdapterEnableLoadMore(false);
                            iScanSelectGoodsListView.setSRLEnabled(true);
                            iScanSelectGoodsListView.showMsg(R.string.DataNotFound);
                            return;
                        } else {
                            iScanSelectGoodsListView.setSRLVisibility(View.VISIBLE);
                            iScanSelectGoodsListView.setHintVisibility(View.GONE);
                        }

                        if (iScanSelectGoodsListView.getPageindex() == 1) {
                            iScanSelectGoodsListView.setOnLoadMoreListener(false);
                            iScanSelectGoodsListView.addAllAsn(currentAsnResponse);
                            iScanSelectGoodsListView.setSRLRefreshing(false);
                            iScanSelectGoodsListView.setAdapterEnableLoadMore(true);
                            iScanSelectGoodsListView.moveToPosition(0);
                        }
                    }

                    @Override
                    protected void onCodeError(ResponseBaseBean t) {
                        super.onCodeError(t);
                        iScanSelectGoodsListView.setHintVisibility(View.VISIBLE);
                        iScanSelectGoodsListView.setSRLVisibility(View.GONE);
                    }
                });

    }
}
