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
 * 库位打印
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
        HttpRequest.postString(ApiServer.WMSRF_RC_PRINT_LOC_GET_SERIAL_INFO, jsonObject)
                .subscribe(new BaseObserver<String>(iPrintLocView) {
                    @Override
                    protected void onSucceesBaseBean(String body) {
                        JSONObject resultJsonObject = JSON.parseObject(body);
                        iPrintLocView.print(resultJsonObject);

                    }
                });
    }
}
