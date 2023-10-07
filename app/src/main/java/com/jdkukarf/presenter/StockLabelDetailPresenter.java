package com.jdkukarf.presenter;

import android.text.TextUtils;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.jdkukarf.R;
import com.jdkukarf.model.api.ApiServer;
import com.jdkukarf.model.entity.StockLabelPrintEntity;
import com.jdkukarf.model.util.okgohttp.BaseObserver;
import com.jdkukarf.model.util.okgohttp.HttpRequest;
import com.jdkukarf.model.util.okgohttp.ResponseBaseBean;
import com.jdkukarf.view.IStockLabelDetailView;

import java.util.List;

public class StockLabelDetailPresenter extends BasePresenter {
    private IStockLabelDetailView iStockLabelDetailView;

    public StockLabelDetailPresenter(IStockLabelDetailView iStockLabelDetailView) {
        this.iStockLabelDetailView = iStockLabelDetailView;
    }

    public void queryDetailStock() {
        String serialNo = iStockLabelDetailView.getSerialNo();
        String palletCode = iStockLabelDetailView.getPalletCode();
        if (TextUtils.isEmpty(serialNo) && TextUtils.isEmpty(palletCode)) {
            iStockLabelDetailView.showMsg(R.string.ScanOrEnterTrayOrTrayCode);
            return;
        }

        JSONObject jsonObject = new JSONObject();
        jsonObject.put("serialNo", serialNo);
        jsonObject.put("trayCode", palletCode);
        HttpRequest.postString(ApiServer.WMSRF_DC_queryDetailStock, jsonObject).subscribe(new BaseObserver<String>(iStockLabelDetailView) {

            @Override
            protected void onSucceesBaseBean(String body) {
                iStockLabelDetailView.setView(JSON.parseObject(body));
            }

            @Override
            protected void onCodeError(ResponseBaseBean t) {
                super.onCodeError(t);
                iStockLabelDetailView.setView(new JSONObject());
            }

            @Override
            public void onError(Throwable e) {
                super.onError(e);
                iStockLabelDetailView.setView(new JSONObject());
            }
        });

    }

    public void stockLabelPrint() {
        if (TextUtils.isEmpty(iStockLabelDetailView.getQtyAll())) {
            iStockLabelDetailView.showMsg(R.string.EnterPackageQuantity);
            return;
        }


        JSONObject jsonObject = new JSONObject();
        jsonObject.put("logisticNo", iStockLabelDetailView.getLogisticNo());
        jsonObject.put("trayCode", iStockLabelDetailView.getTrayCode());
        jsonObject.put("qtyAll", iStockLabelDetailView.getQtyAll());
        HttpRequest.postString(ApiServer.WMSRF_DC_StockLabelPrint, jsonObject).subscribe(new BaseObserver<String>(iStockLabelDetailView) {

            @Override
            protected void onSucceesBaseBean(String body) {
                List<StockLabelPrintEntity.DetailListBean> detailListBeans = JSONArray.parseArray(JSON.parseObject(body).getString("detailList"), StockLabelPrintEntity.DetailListBean.class);
                if (null == detailListBeans || detailListBeans.size() == 0) {
                    iStockLabelDetailView.showMsg(R.string.PrintDataEmpty);
                    return;
                }
                for (StockLabelPrintEntity.DetailListBean item : detailListBeans) {
                    iStockLabelDetailView.print(item);
                }
            }
        });
    }
}
