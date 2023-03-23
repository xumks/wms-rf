package com.jdkukarf.presenter;

import android.text.TextUtils;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.jdkukarf.model.api.ApiServer;
import com.jdkukarf.model.util.Utils;
import com.jdkukarf.model.util.okgohttp.BaseObserver;
import com.jdkukarf.model.util.okgohttp.HttpRequest;
import com.jdkukarf.view.IShelvesBySerialNoView;

public class ShelvesBySerialNoPresenter extends BasePresenter {

    private IShelvesBySerialNoView iShelvesBySerialNoView;

    public ShelvesBySerialNoPresenter(IShelvesBySerialNoView iShelvesBySerialNoView) {
        this.iShelvesBySerialNoView = iShelvesBySerialNoView;
    }

    public void confirmShelves() {
        if (iShelvesBySerialNoView.getPaLoc().isEmpty()) {
            iShelvesBySerialNoView.showMsg("请输入上架库位");
            return;
        }
//        if (iShelvesBySerialNoView.getTraceId().isEmpty()) {
//            iShelvesBySerialNoView.showMsg("未查询到识别托盘对应的跟踪号");
//            return;
//        }
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("paLoc", iShelvesBySerialNoView.getPaLoc());
//        jsonObject.put("traceId", iShelvesBySerialNoView.getTraceId());
        HttpRequest.postString(ApiServer.savePutAwayTaskByTraceID, jsonObject)
                .subscribe(new BaseObserver<String>(iShelvesBySerialNoView) {

                    @Override
                    protected void onSucceesBaseBean(String body) {
                        iShelvesBySerialNoView.cleanDate();
                        iShelvesBySerialNoView.requestFocus();
                        iShelvesBySerialNoView.showMsg("上架成功！");
                    }

                });

    }

    public void queryBySerialNo() {
        String serialNo = Utils.getSerialNum(iShelvesBySerialNoView.getSerialNo());
        if (TextUtils.isEmpty(serialNo)) {
            iShelvesBySerialNoView.showMsg("您扫描的序列号有误！");
            return;
        }

        JSONObject jsonObject = new JSONObject();
        jsonObject.put("serialNo", serialNo);
        HttpRequest.postString(ApiServer.queryTraceIdAndLocCodeBySerialNo, jsonObject)
                .subscribe(new BaseObserver<String>(iShelvesBySerialNoView) {

                    @Override
                    protected void onSucceesBaseBean(String body) {
//                        iShelvesBySerialNoView.setTraceId(JSON.parseObject(body).getString("traceId"));
                        iShelvesBySerialNoView.setLocCode(JSON.parseObject(body).getString("locCode"));
                    }

                });
    }

}
