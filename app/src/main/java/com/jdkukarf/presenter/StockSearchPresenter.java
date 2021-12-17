package com.jdkukarf.presenter;

import android.text.TextUtils;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.google.gson.JsonObject;
import com.jdkukarf.model.api.ApiServer;
import com.jdkukarf.model.util.okgohttp.BaseObserver;
import com.jdkukarf.model.util.okgohttp.HttpRequest;
import com.jdkukarf.view.IStockSearchView;

public class StockSearchPresenter extends BasePresenter {
    private IStockSearchView iStockSearchView;

    public StockSearchPresenter(IStockSearchView iStockSearchView) {
        this.iStockSearchView = iStockSearchView;
    }

    public void query() {

        switch (iStockSearchView.getSelectTab()) {
            case 0:
                queryStockByLogisticNo();
                break;
            case 1:
                queryStockByLocCode();
                break;
            default:
                break;
        }
    }

    private void queryStockByLogisticNo() {
        if (TextUtils.isEmpty(iStockSearchView.getContent())) {
            iStockSearchView.showMsg("您扫描装载号有误！");
            return;
        }
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("logisticNo", iStockSearchView.getContent());
        HttpRequest.postString(ApiServer.WMSRF_SU_queryStockByLogisticNo, jsonObject)
                .subscribe(new BaseObserver<String>(iStockSearchView) {

                    @Override
                    protected void onSucceesBaseBean(String body) {
                        JSONArray jsonArray = JSON.parseObject(body).getJSONArray("sUinvLotLocStockDetail");
                        judgeSuccess(JSON.parseObject(body),jsonArray);
                    }

                });

    }

    private void queryStockByLocCode() {
        if (TextUtils.isEmpty(iStockSearchView.getContent())) {
            iStockSearchView.showMsg("您扫描库位有误！");
            return;
        }
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("locCode", iStockSearchView.getContent());
        HttpRequest.postString(ApiServer.WMSRF_SU_queryStockByLocCode, jsonObject)
                .subscribe(new BaseObserver<String>(iStockSearchView) {

                    @Override
                    protected void onSucceesBaseBean(String body) {
                        JSONArray jsonArray = JSON.parseObject(body).getJSONArray("wmsrf_su2_invLotLocStockDetail_responses");
                        judgeSuccess(JSON.parseObject(body),jsonArray);
                    }

                });

    }

    private void judgeSuccess(JSONObject jsonObject,JSONArray jsonArray) {
        if (null == jsonArray || jsonArray.size()==0){
            iStockSearchView.showMsg(jsonObject.getString("returnMessage"));
            return;
        }
        iStockSearchView.goToDetail(jsonObject);

    }
}
