package com.jdkukarf.presenter;

import android.text.TextUtils;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.jdkukarf.R;
import com.jdkukarf.model.api.ApiServer;
import com.jdkukarf.model.entity.QueryTrayingResponseEntity;
import com.jdkukarf.model.util.Utils;
import com.jdkukarf.model.util.okgohttp.BaseObserver;
import com.jdkukarf.model.util.okgohttp.HttpRequest;
import com.jdkukarf.model.util.okgohttp.ResponseBaseBean;
import com.jdkukarf.view.IPrepareGoodsShelvesView;

public class PrepareGoodsShelvesPresenter extends BasePresenter {

    private IPrepareGoodsShelvesView iPrepareGoodsShelvesView;
    private String tracyCodeByRequest;

    public PrepareGoodsShelvesPresenter(IPrepareGoodsShelvesView iPrepareGoodsShelvesView) {
        this.iPrepareGoodsShelvesView = iPrepareGoodsShelvesView;
        this.tracyCodeByRequest = "";
    }

    public void updateLocStock() {
        if (TextUtils.isEmpty(iPrepareGoodsShelvesView.getPalletCode())) {
            iPrepareGoodsShelvesView.showMsg(R.string.NotFoundPaletteCode);
            return;
        }

        if (!TextUtils.equals(tracyCodeByRequest,iPrepareGoodsShelvesView.getPalletCode())) {
            iPrepareGoodsShelvesView.showMsg(R.string.IncorrectTrayOrTrayCode);
            return;
        }

        if (TextUtils.isEmpty(iPrepareGoodsShelvesView.getPrepareGoodsLocation())) {
            iPrepareGoodsShelvesView.showMsg(R.string.EnterOrScanPickingLocation);
            return;
        }

        JSONObject jsonObject = new JSONObject();
        jsonObject.put("serailNo", iPrepareGoodsShelvesView.getSerialNo());
        jsonObject.put("trayCode", iPrepareGoodsShelvesView.getPalletCode());
        jsonObject.put("locCode", iPrepareGoodsShelvesView.getPrepareGoodsLocation());
        HttpRequest.postString(ApiServer.WMSRF_PA_updateLocStock, jsonObject)
                .subscribe(new BaseObserver<String>(iPrepareGoodsShelvesView) {

                    @Override
                    protected void onSucceesBaseBean(String body) {
                        iPrepareGoodsShelvesView.cleanData();
                        iPrepareGoodsShelvesView.requestFocus();
                        iPrepareGoodsShelvesView.showMsg(R.string.ShelfPlacementSuccess);
                    }

                });

    }

    public void queryTraying(boolean isQuerySerialNo) {
        String serialNo = iPrepareGoodsShelvesView.getSerialNo();
        String trayCode = iPrepareGoodsShelvesView.getPalletCode();
        if (TextUtils.isEmpty(serialNo) && isQuerySerialNo) {
            iPrepareGoodsShelvesView.showMsg(R.string.ScanError);
            return;
        }
        if (TextUtils.isEmpty(trayCode) && !isQuerySerialNo) {
            iPrepareGoodsShelvesView.showMsg(R.string.FaultyTrayCodeIdentification);
            return;
        }

        JSONObject jsonObject = new JSONObject();
        jsonObject.put("serailNo", isQuerySerialNo ? serialNo : "");
        jsonObject.put("trayCode", isQuerySerialNo ? "" : trayCode);
        HttpRequest.postString(ApiServer.WMSRF_PA_QueryTraying, jsonObject)
                .subscribe(new BaseObserver<String>(iPrepareGoodsShelvesView) {

                    @Override
                    protected void onSucceesBaseBean(String body) {
                        if (!isQuerySerialNo) {
                            iPrepareGoodsShelvesView.setSerialNo("");
                        }

                        tracyCodeByRequest = JSON.parseObject(body).getString("trayCode");
                        iPrepareGoodsShelvesView.setPalletCode(tracyCodeByRequest);

                        if (TextUtils.isEmpty(tracyCodeByRequest)) {
                            iPrepareGoodsShelvesView.showList(null);
                            iPrepareGoodsShelvesView.showMsg(R.string.Traycodecannotbeempty);
                            return;
                        }

                        // 使备货库位获取焦点
                        iPrepareGoodsShelvesView.setEtPrepareGoodsLocationOnFocus();

                        iPrepareGoodsShelvesView.showList(JSON.parseObject(body, QueryTrayingResponseEntity.class));
                    }

                    @Override
                    protected void onCodeError(ResponseBaseBean t) {
                        super.onCodeError(t);
                        if (isQuerySerialNo) {
                            iPrepareGoodsShelvesView.requestFocus();
                        } else {
                            iPrepareGoodsShelvesView.requestEtPalletCodeFocus();
                        }
                        iPrepareGoodsShelvesView.showList(null);
                    }
                });
    }
}
