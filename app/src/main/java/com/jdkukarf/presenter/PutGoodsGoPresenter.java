package com.jdkukarf.presenter;

import android.text.TextUtils;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.jdkukarf.model.api.ApiServer;
import com.jdkukarf.model.entity.ItemEntity;
import com.jdkukarf.model.entity.QueryTrayingResponseEntity;
import com.jdkukarf.model.util.Utils;
import com.jdkukarf.model.util.okgohttp.BaseObserver;
import com.jdkukarf.model.util.okgohttp.HttpRequest;
import com.jdkukarf.model.util.okgohttp.ResponseBaseBean;
import com.jdkukarf.ui.activity.workbench.stock.PutGoodsGoActivity;
import com.jdkukarf.ui.activity.workbench.stock.PutGoodsTaskActivity;
import com.jdkukarf.view.IPutGoodsGoView;

public class PutGoodsGoPresenter extends BasePresenter {

    private IPutGoodsGoView iPutGoodsGoView;
    private String tracyCodeByRequest = "";
    private  PutGoodsGoActivity putGoodsGoActivity ;

    public PutGoodsGoPresenter(PutGoodsGoActivity putGoodsGoActivity, IPutGoodsGoView iPutGoodsGoView) {
        this.putGoodsGoActivity=putGoodsGoActivity;
        this.iPutGoodsGoView = iPutGoodsGoView;
        this.tracyCodeByRequest = "";
    }

    public void getWMSRF_RC_QuerySelectBox() {
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("type", "SYS_WM_LOAD_PORT");

        HttpRequest.postString(ApiServer.WMSRF_RC_QuerySelectBox, jsonObject)
                .subscribe(new BaseObserver<String>(iPutGoodsGoView) {

                    @Override
                    protected void onSucceesBaseBean(String body) {
                        iPutGoodsGoView.setItemData(JSON.parseArray(
                                JSON.parseObject(body).getString("rfSeleteDetail_Response"), ItemEntity.class));
                    }
                });
    }


    public void queryTraying(IPutGoodsGoView iPutGoodsGoView, boolean isSerialNo, boolean isJump) {


        String palletCode = iPutGoodsGoView.getPalletCode();
        if (TextUtils.isEmpty(palletCode) && !isSerialNo) {
            iPutGoodsGoView.showMsg("您扫描的预约单号有误！");
            return;
        }

        String loadPort = iPutGoodsGoView.getLoadPort();
        if (TextUtils.isEmpty(loadPort) || loadPort ==null) {
            iPutGoodsGoView.showMsg("您选择的装车口有误！");
            return;
        }

//        JSONObject jsonObject = new JSONObject();
//        jsonObject.put("loadPort", isSerialNo ? loadPort: "");
//        jsonObject.put("trayCode", isSerialNo ? "" : palletCode);
//        HttpRequest.postString(ApiServer.WMSRF_MOVE_QueryTraying, jsonObject)
//                .subscribe(new BaseObserver<String>(iPutGoodsGoView) {
//
//                    @Override
//                    protected void onSucceesBaseBean(String body) {
//                        tracyCodeByRequest = JSON.parseObject(body).getString("trayCode");
//                        iPutGoodsGoView.setPalletCode(tracyCodeByRequest);
//
//                        if (TextUtils.isEmpty(tracyCodeByRequest)) {
//                            iPutGoodsGoView.showMsg("托盘码不能为空！");
//                            return;
//                        }
//
//                        iPutGoodsGoView.showList(JSON.parseObject(body, QueryTrayingResponseEntity.class));
//
//                        if (!isSerialNo) {
//                            iPutGoodsGoView.setSerialNo("");
//
//                            if (isJump) {
//                                JSONArray jsonArray = JSON.parseObject(body).getJSONArray("invLotLocStockDetail");
//                                judgeSuccess(JSON.parseObject(body), jsonArray);
//                            }
//                        }
//                    }
//
//                    @Override
//                    protected void onCodeError(ResponseBaseBean t) {
//                        super.onCodeError(t);
//                        iPutGoodsGoView.setPalletCode("");
//                    }
//                });

        Utils.start_Activity(putGoodsGoActivity, PutGoodsTaskActivity.class,
                Utils.getBasicNameValuePair("palletCode", iPutGoodsGoView.getPalletCode()),
                Utils.getBasicNameValuePair("loadPort", iPutGoodsGoView.getLoadPort()),
                Utils.getBasicNameValuePair("loadPortName", iPutGoodsGoView.getLoadPortName())
                );

    }

    private void judgeSuccess(JSONObject jsonObject, JSONArray jsonArray) {
        if (null == jsonArray || jsonArray.size() == 0) {
            iPutGoodsGoView.showMsg(jsonObject.getString("returnMessage"));
            return;
        }
        iPutGoodsGoView.goToDetailPallet(jsonObject);

    }

}
