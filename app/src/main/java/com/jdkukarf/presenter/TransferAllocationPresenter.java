package com.jdkukarf.presenter;

import android.text.TextUtils;

import com.alibaba.fastjson.JSONObject;
import com.jdkukarf.R;
import com.jdkukarf.model.api.ApiServer;
import com.jdkukarf.model.util.okgohttp.BaseObserver;
import com.jdkukarf.model.util.okgohttp.HttpRequest;
import com.jdkukarf.view.ITransferAllocationView;

public class TransferAllocationPresenter extends BasePresenter {
    private ITransferAllocationView iTransferAllocationView;

    public TransferAllocationPresenter(ITransferAllocationView iTransferAllocationView){
        this.iTransferAllocationView = iTransferAllocationView;
    }



    public void WMSRF_RF_CheckLogisticNo(){
        if (TextUtils.isEmpty(iTransferAllocationView.getLogisticNo())){
            iTransferAllocationView.showMsg(R.string.ScanOrEnterLoadNumber);
            return;
        }

        JSONObject params = new JSONObject();
        params.put("logisticNo", iTransferAllocationView.getLogisticNo());
        params.put("whCode", iTransferAllocationView.getProjectId());

        HttpRequest.postString(ApiServer.WMSRF_RF_CheckLogisticNo, params)
                .subscribe(new BaseObserver<String>(iTransferAllocationView) {

                    @Override
                    protected void onSucceesBaseBean(String body) {
                        iTransferAllocationView.goToTransferAllocationDetailActivity();
                    }
                });
    }
}
