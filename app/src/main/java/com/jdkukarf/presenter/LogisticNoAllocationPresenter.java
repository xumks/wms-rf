package com.jdkukarf.presenter;

import android.text.TextUtils;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.jdkukarf.R;
import com.jdkukarf.global.Constants;
import com.jdkukarf.model.api.ApiServer;
import com.jdkukarf.model.entity.AllocationEntity;
import com.jdkukarf.model.util.okgohttp.BaseObserver;
import com.jdkukarf.model.util.okgohttp.HttpRequest;
import com.jdkukarf.view.ILogisticNoAllocationView;

import java.util.List;

public class LogisticNoAllocationPresenter extends BasePresenter {
    private ILogisticNoAllocationView iLogisticNoAllocationView;

    public LogisticNoAllocationPresenter(ILogisticNoAllocationView iLogisticNoAllocationView) {
        this.iLogisticNoAllocationView = iLogisticNoAllocationView;
    }

    public void rfLogisticNoAllocNext() {
        if (TextUtils.isEmpty(iLogisticNoAllocationView.getLoadingNo())) {
            iLogisticNoAllocationView.showMsg(R.string.ScanOrEnterLoadNumber);
            return;
        }
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("logisticNo", iLogisticNoAllocationView.getLoadingNo());
        HttpRequest.postString(ApiServer.RfLogisticNoAllocNext, jsonObject)
                .subscribe(new BaseObserver<String>(iLogisticNoAllocationView) {

                    @Override
                    protected void onSucceesBaseBean(String body) {
                        List<AllocationEntity> list = JSON.parseArray(
                                JSON.parseObject(body).getString("rfAllocLogisticNoInfoResponse"), AllocationEntity.class);
                        iLogisticNoAllocationView.setDatas(list);
                    }

                });

    }

    public void rfLogisticNoAllocConfirm() {
        if (TextUtils.isEmpty(iLogisticNoAllocationView.getLoadingNo())) {
            iLogisticNoAllocationView.showMsg(R.string.ScanOrEnterLoadNumber);
            return;
        }
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("logisticNo", iLogisticNoAllocationView.getLoadingNo());
        HttpRequest.postString(ApiServer.RfLogisticNoAllocConfirm, jsonObject)
                .subscribe(new BaseObserver<String>(iLogisticNoAllocationView) {

                    @Override
                    protected void onSucceesBaseBean(String body) {
                        iLogisticNoAllocationView.cleanDatas();
                        iLogisticNoAllocationView.showMsg(JSON.parseObject(body).getString("returnMessage"));
                    }

                });

    }


}
