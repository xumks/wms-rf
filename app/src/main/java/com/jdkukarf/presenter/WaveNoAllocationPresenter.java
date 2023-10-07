package com.jdkukarf.presenter;

import android.text.TextUtils;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.jdkukarf.R;
import com.jdkukarf.model.api.ApiServer;
import com.jdkukarf.model.entity.AllocationEntity;
import com.jdkukarf.model.util.okgohttp.BaseObserver;
import com.jdkukarf.model.util.okgohttp.HttpRequest;
import com.jdkukarf.view.IWaveNoAllocationView;

import java.util.List;

public class WaveNoAllocationPresenter extends BasePresenter {
    private IWaveNoAllocationView iWaveNoAllocationView;

    public WaveNoAllocationPresenter(IWaveNoAllocationView iWaveNoAllocationView) {
        this.iWaveNoAllocationView = iWaveNoAllocationView;
    }

    public void rfWaveAllocNext() {
        if (TextUtils.isEmpty(iWaveNoAllocationView.getLoadingNo())) {
            iWaveNoAllocationView.showMsg(R.string.ScanOrEnterLoadNumber);
            return;
        }
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("logisticNo", iWaveNoAllocationView.getLoadingNo());
        HttpRequest.postString(ApiServer.RfWaveAllocNext, jsonObject)
                .subscribe(new BaseObserver<String>(iWaveNoAllocationView) {

                    @Override
                    protected void onSucceesBaseBean(String body) {
                        JSONObject jsonObject =  JSON.parseObject(body);
                        List<AllocationEntity> list = JSON.parseArray(jsonObject.getString("rfAllocLogisticNoInfoResponse"), AllocationEntity.class);
                        iWaveNoAllocationView.setDatas(list);
                        iWaveNoAllocationView.setWaveNo(jsonObject.getString("waveNo"));
                        iWaveNoAllocationView.setWaveStatus(jsonObject.getString("waveStatus"));
                    }

                });

    }

    public void rfWaveNoAllocConfirm() {
        if (TextUtils.isEmpty(iWaveNoAllocationView.getWaveNo())) {
            iWaveNoAllocationView.showMsg(R.string.ScanOrEnterOrderBatchNumber);
            return;
        }
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("waveNo", iWaveNoAllocationView.getWaveNo());
        HttpRequest.postString(ApiServer.RfWaveNoAllocConfirm, jsonObject)
                .subscribe(new BaseObserver<String>(iWaveNoAllocationView) {

                    @Override
                    protected void onSucceesBaseBean(String body) {
                        iWaveNoAllocationView.cleanDatas();
                        iWaveNoAllocationView.setWaveNo("");
                        iWaveNoAllocationView.setWaveStatus("");
                        iWaveNoAllocationView.showMsg(JSON.parseObject(body).getString("returnMessage"));
                    }

                });

    }


}
