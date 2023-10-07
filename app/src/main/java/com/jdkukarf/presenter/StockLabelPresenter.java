package com.jdkukarf.presenter;

import android.text.TextUtils;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.jdkukarf.R;
import com.jdkukarf.model.api.ApiServer;
import com.jdkukarf.model.util.okgohttp.BaseObserver;
import com.jdkukarf.model.util.okgohttp.HttpRequest;
import com.jdkukarf.view.IStockLabelView;

public class StockLabelPresenter extends BasePresenter {
    private IStockLabelView iStockLabelView;

    public StockLabelPresenter(IStockLabelView iStockLabelView) {
        this.iStockLabelView = iStockLabelView;
    }

    public void queryDetailStock() {
        String serialNo = iStockLabelView.getSerialNo();
        String palletCode = iStockLabelView.getPalletCode();
        if (TextUtils.isEmpty(serialNo) && TextUtils.isEmpty(palletCode)) {
            iStockLabelView.showMsg(R.string.ScanOrEnterTrayOrTrayCode);
            return;
        }

        JSONObject jsonObject = new JSONObject();
        jsonObject.put("serialNo", serialNo);
        jsonObject.put("trayCode", palletCode);
        HttpRequest.postString(ApiServer.WMSRF_DC_queryDetailStock, jsonObject)
                .subscribe(new BaseObserver<String>(iStockLabelView) {

                    @Override
                    protected void onSucceesBaseBean(String body) {
                        iStockLabelView.setPalletCode(JSON.parseObject(body).getString("trayCode"));

                        if (TextUtils.isEmpty(JSON.parseObject(body).getString("trayCode"))) {
                            iStockLabelView.showMsg(R.string.TrayNumberEmpty);
                            return;
                        }

                        iStockLabelView.goToDetail();
                    }

                    @Override
                    public void onError(Throwable e) {
                        super.onError(e);
                        iStockLabelView.setPalletCode("");
                    }
                });

    }
}
