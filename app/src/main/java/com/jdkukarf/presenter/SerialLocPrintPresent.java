package com.jdkukarf.presenter;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.jdkukarf.model.api.ApiServer;
import com.jdkukarf.model.util.Utils;
import com.jdkukarf.model.util.okgohttp.BaseObserver;
import com.jdkukarf.model.util.okgohttp.HttpRequest;
import com.jdkukarf.model.util.okgohttp.ResponseBaseBean;
import com.jdkukarf.view.IPrintLocView;
import com.jdkukarf.view.ISerialSapCompleteinReceiptDetailView;

/**
 * Created by yuxueqing on 2022-05-24
 */

public class SerialLocPrintPresent extends BasePresenter {

    private IPrintLocView iPrintLocView;

    public SerialLocPrintPresent(IPrintLocView iPrintLocView) {
        this.iPrintLocView = iPrintLocView;
    }

    //扫描序列号带出货主信息并且将数据添加至适配器
    public void getWMSRF_RC_QueryOwnerCodeByWorkNoOrSerialNo() {
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("serialNo", Utils.getSerialNum(iPrintLocView.getSerialNumber())); //序列号
        jsonObject.put("workNo", Utils.getWorkCode(iPrintLocView.getSerialNumber()));    //工单号
        HttpRequest.postString(ApiServer.WMSRF_RC_InWhRecevingQueryOwnerCodeByWorkNoOrSerialNo, jsonObject)
                .subscribe(new BaseObserver<String>(iPrintLocView) {
                    @Override
                    protected void onSucceesBaseBean(String body) {
                        JSONObject resultJsonObject = JSON.parseObject(body);
//                        iPrintLocView.addAdapterData(resultJsonObject.getString("ownerCode"), resultJsonObject.getString("ownerName"));
                        iPrintLocView.addAdapterData(resultJsonObject);
                    }
                });
    }

    //确认接口
    public void comfire() {
        if (iPrintLocView.getAdapterData().size() == 0) {
            iPrintLocView.showMsg("序列号列表不能为空");
            return;
        }
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("serialsDetails", iPrintLocView.getAdapterData());//序列号集合
        HttpRequest.postString(ApiServer.WMSRF_RC_InWhRecevingBySerials, jsonObject)
                .subscribe(new BaseObserver<String>(iPrintLocView) {

                    @Override
                    protected void onSucceesBaseBean(String body) {
                        JSONObject jsonObject = JSONObject.parseObject(body);
                        iPrintLocView.showMsg("提交成功");
                        iPrintLocView.setViewEnabled(false);
                    }

                    @Override
                    protected void onCodeError(ResponseBaseBean t) {
                        super.onCodeError(t);
                        iPrintLocView.playErrorSoundPool();
                    }
                });

    }
}
