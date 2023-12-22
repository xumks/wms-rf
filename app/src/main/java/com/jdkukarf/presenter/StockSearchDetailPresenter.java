package com.jdkukarf.presenter;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.jdkukarf.R;
import com.jdkukarf.model.api.ApiServer;
import com.jdkukarf.model.util.okgohttp.BaseObserver;
import com.jdkukarf.model.util.okgohttp.HttpRequest;
import com.jdkukarf.view.IStockSearchDetailView;

public class StockSearchDetailPresenter extends BasePresenter {

    private IStockSearchDetailView iStockSearchDetailView;

    public StockSearchDetailPresenter(IStockSearchDetailView iStockSearchDetailView) {
        this.iStockSearchDetailView = iStockSearchDetailView;
    }

    public void queryDetailStock(String palletCode) {
        if (null == palletCode || palletCode.isEmpty()) {
            iStockSearchDetailView.showMsg(R.string.Traycodecannotbeempty);
            return;
        }

        JSONObject jsonObject = new JSONObject();
        jsonObject.put("trayCode", palletCode);
        HttpRequest.postString(ApiServer.WMSRF_SU_queryDetailStock, jsonObject)
                .subscribe(new BaseObserver<String>(iStockSearchDetailView) {

                    @Override
                    protected void onSucceesBaseBean(String body) {
                        JSONArray jsonArray = JSON.parseObject(body).getJSONArray("invLotLocStockDetail");
                        judgeSuccess(JSON.parseObject(body), jsonArray);
                    }

                });

    }

    private void judgeSuccess(JSONObject jsonObject, JSONArray jsonArray) {
        if (null == jsonArray || jsonArray.size() == 0) {
            iStockSearchDetailView.showMsg(jsonObject.getString("returnMessage"));
            return;
        }
        iStockSearchDetailView.goToDetailPallet(jsonObject);

    }
}
