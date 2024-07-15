package com.jdkukarf.presenter;

import android.text.Editable;
import android.text.TextUtils;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.jdkukarf.R;
import com.jdkukarf.global.App;
import com.jdkukarf.model.api.ApiServer;
import com.jdkukarf.model.entity.ItemPutGoodsGoEntity;
import com.jdkukarf.model.util.okgohttp.BaseObserver;
import com.jdkukarf.model.util.okgohttp.HttpRequest;
import com.jdkukarf.model.util.okgohttp.ResponseBaseBean;
import com.jdkukarf.ui.activity.workbench.stock.ExceptionTaskActivity;
import com.jdkukarf.view.IExceptionTaskView;
import com.jdkukarf.view.ITaskCancelView;
import com.jdkukarf.widget.CleanEditText;
import com.lzy.okgo.model.HttpParams;

import java.lang.reflect.Type;
import java.util.List;

public class ExceptionTaskPresenter extends BasePresenter {

    private IExceptionTaskView iExceptionTaskView;
    private String tracyCodeByRequest = "";

    public ExceptionTaskPresenter(IExceptionTaskView iExceptionTaskView) {
        this.iExceptionTaskView = iExceptionTaskView;
        this.tracyCodeByRequest = "";
    }

    public void getMoveTask(String serialNo, String trayCode) {

        if (TextUtils.isEmpty(serialNo) && TextUtils.isEmpty(trayCode)) {
            iExceptionTaskView.showMsg(R.string.InvalidScanOrTrayNumber);
            return;
        }

        JSONObject jsonObject = new JSONObject();
        jsonObject.put("serailNo", serialNo);
        jsonObject.put("trayCode", trayCode == null ? "":trayCode);

        HttpRequest.postString(ApiServer.WMSRF_AGV_MOV_QueryTraying, jsonObject)
                .subscribe(new BaseObserver<String>(iExceptionTaskView) {

                    @Override
                    protected void onSucceesBaseBean(String body) {
                        if (App.isDebug) {
//                            body = "{\"areaCode\":\"AREA\",\"locCode\":\"0-1\",\"logisticNo\":\"921010400500\",\"returnCode\":0,\"returnMessage\":\"操作成功\",\"taskLoadSequence\":3,\"taskType\":\"GD\",\"toLocCode\":\"L1\",\"toZoneCode\":\"H1\",\"toZoneFloor\":\"1\",\"trayCode\":\"test001\",\"zoneCode\":\"ZONE\",\"zoneFloor\":\"3\"}";
                        }
                        String returnCode = JSON.parseObject(body).getString("returnCode");
                        String returnMessage = JSON.parseObject(body).getString("returnMessage");

                        iExceptionTaskView.showMsg(returnMessage);


                        String trayCode = JSON.parseObject(body).getString("trayCode");
                        iExceptionTaskView.setPalletCode(trayCode);

                        String codeByRequest = JSON.parseObject(body).getString("toLocCode");
                        iExceptionTaskView.setToLocCode(codeByRequest);

                        codeByRequest = JSON.parseObject(body).getString("areaCode");
                        iExceptionTaskView.setAreaCode(codeByRequest);
                        codeByRequest = JSON.parseObject(body).getString("locCode");
                        iExceptionTaskView.setLocCode(codeByRequest);
                        codeByRequest = JSON.parseObject(body).getString("logisticNo");
                        iExceptionTaskView.setLogisticNo(codeByRequest);
                        codeByRequest = JSON.parseObject(body).getString("taskLoadSequence");
                        iExceptionTaskView.setTaskLoadSequence(Integer.parseInt(codeByRequest));

                        codeByRequest = JSON.parseObject(body).getString("taskType");
                        iExceptionTaskView.setTaskType(codeByRequest);
                        codeByRequest = JSON.parseObject(body).getString("toLocCode");
                        iExceptionTaskView.setToLocCode(codeByRequest);
                        codeByRequest = JSON.parseObject(body).getString("toZoneCode");
                        iExceptionTaskView.setToZoneCode(codeByRequest);
                        codeByRequest = JSON.parseObject(body).getString("toZoneFloor");
                        iExceptionTaskView.setToZoneFloor(codeByRequest);
                        codeByRequest = JSON.parseObject(body).getString("trayCode");
                        iExceptionTaskView.setTrayCode(codeByRequest);
                        codeByRequest = JSON.parseObject(body).getString("zoneCode");
                        iExceptionTaskView.setZoneCode(codeByRequest);
                        codeByRequest = JSON.parseObject(body).getString("zoneFloor");
                        iExceptionTaskView.setZoneFloor(codeByRequest);

                    }

                    @Override
                    protected void onCodeError(ResponseBaseBean t) {
                        super.onCodeError(t);
                        iExceptionTaskView.cleanData();
                    }
                });

    }

    public void moveTask(String serialNo, String trayCode ) {

        if (TextUtils.isEmpty(serialNo) && TextUtils.isEmpty(trayCode)) {
            iExceptionTaskView.showMsg(R.string.InvalidScanOrTrayNumber);
            return;
        }

        JSONObject jsonObject = new JSONObject();

        jsonObject.put("serailNo", iExceptionTaskView.getPalletCode());
        jsonObject.put("areaCode", iExceptionTaskView.getAreaCode());
        jsonObject.put("locCode", iExceptionTaskView.getLocCode());
        jsonObject.put("logisticNo", iExceptionTaskView.getLogisticNo());
        jsonObject.put("taskLoadSequence", iExceptionTaskView.getTaskLoadSequence());
        jsonObject.put("taskType", iExceptionTaskView.getTaskType());
        jsonObject.put("toLocCode", iExceptionTaskView.getToLocCode());
        jsonObject.put("toZoneCode", iExceptionTaskView.getToZoneCode());
        jsonObject.put("toZoneFloor", iExceptionTaskView.getToZoneFloor());
        jsonObject.put("trayCode", iExceptionTaskView.getTrayCode());
        jsonObject.put("zoneCode", iExceptionTaskView.getZoneCode());
        jsonObject.put("zoneFloor", iExceptionTaskView.getZoneFloor());

        HttpRequest.postString(ApiServer.WMSRF_AGV_MOV_TaskConfirmation, jsonObject)
                .subscribe(new BaseObserver<String>(iExceptionTaskView) {

                    @Override
                    protected void onSucceesBaseBean(String body) {
                        String returnCode = JSON.parseObject(body).getString("returnCode");
                        String returnMessage = JSON.parseObject(body).getString("returnMessage");

                        iExceptionTaskView.showMsg(returnMessage);
                        iExceptionTaskView.cleanData();

                    }

                    @Override
                    protected void onCodeError(ResponseBaseBean t) {
                        super.onCodeError(t);
                        iExceptionTaskView.cleanData();
                    }
                });

    }


}
