package com.jdkukarf.presenter;

import com.alibaba.fastjson.JSONObject;
import com.jdkukarf.model.api.ApiServer;
import com.jdkukarf.model.util.okgohttp.BaseObserver;
import com.jdkukarf.model.util.okgohttp.HttpRequest;
import com.jdkukarf.view.ITransferAllocationDetailView;

public class TransferAllocationDetailPresenter extends BasePresenter {
    ITransferAllocationDetailView iTransferAllocationDetailView;

    public TransferAllocationDetailPresenter(ITransferAllocationDetailView iTransferAllocationDetailView) {
        this.iTransferAllocationDetailView = iTransferAllocationDetailView;
    }

    public void WMSRF_RF_QuerySoSku(){
        if (iTransferAllocationDetailView.getDataRequest()==null){
            return;
        }

        HttpRequest.postString(ApiServer.WMSRF_RF_QuerySoSku, iTransferAllocationDetailView.getDataRequest())
                .subscribe(new BaseObserver<String>(iTransferAllocationDetailView) {

                    @Override
                    protected void onSucceesBaseBean(String body) {
                        iTransferAllocationDetailView.showData(JSONObject.parseObject(body).getJSONObject("querySoSkuBean"));
                    }

                });

    }

    public void rfInAllocationScan(){
        if (iTransferAllocationDetailView.getDataRequest()==null){
            return;
        }

        HttpRequest.postString(ApiServer.rfInAllocationScan, iTransferAllocationDetailView.getDataRequest())
                .subscribe(new BaseObserver<String>(iTransferAllocationDetailView) {

                    @Override
                    protected void onSucceesBaseBean(String body) {
                        iTransferAllocationDetailView.showData(JSONObject.parseObject(body).getJSONObject("querySoSkuBean"));
                    }

                });

    }

    public void WMSRF_RF_TransferInAllocation(){
        if (iTransferAllocationDetailView.getConfirmRequest()==null){
            return;
        }

        HttpRequest.postString(ApiServer.WMSRF_RF_TransferInAllocation, iTransferAllocationDetailView.getConfirmRequest())
                .subscribe(new BaseObserver<String>(iTransferAllocationDetailView) {

                    @Override
                    protected void onSucceesBaseBean(String body) {
                        iTransferAllocationDetailView.showData(null);
                    }
                });

    }
}
