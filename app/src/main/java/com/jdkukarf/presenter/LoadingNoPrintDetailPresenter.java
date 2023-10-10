package com.jdkukarf.presenter;

import android.text.TextUtils;

import com.alibaba.fastjson.JSONObject;
import com.jdkukarf.R;
import com.jdkukarf.model.api.ApiServer;
import com.jdkukarf.model.entity.RfPrintLabelScanSerialNumberEntity;
import com.jdkukarf.model.util.okgohttp.BaseObserver;
import com.jdkukarf.model.util.okgohttp.HttpRequest;
import com.jdkukarf.model.util.okgohttp.ResponseBaseBean;
import com.jdkukarf.view.ILoadingNoPrintDetailView;

public class LoadingNoPrintDetailPresenter extends BasePresenter {
    private ILoadingNoPrintDetailView iLoadingNoPrintDetailView;

    public LoadingNoPrintDetailPresenter(ILoadingNoPrintDetailView iLoadingNoPrintDetailView){
        this.iLoadingNoPrintDetailView = iLoadingNoPrintDetailView;
    }

    public void RfPrintLabelScanSerialNumber(){
        if (TextUtils.isEmpty(iLoadingNoPrintDetailView.getBarcode())){
            iLoadingNoPrintDetailView.showMsg(R.string.ScanOrEnterBarcode);
            return;
        }

        JSONObject params = new JSONObject();
        params.put("logisticNo", iLoadingNoPrintDetailView.getLoadingNo());
        params.put("serialNumber", iLoadingNoPrintDetailView.getBarcode());

        HttpRequest.postString(ApiServer.RfPrintLabelScanSerialNumber, params)
                .subscribe(new BaseObserver<String>(iLoadingNoPrintDetailView) {

                    @Override
                    protected void onSucceesBaseBean(String body) {
//                        if(TextUtils.isEmpty(iLoadingNoPrintDetailView.getLoadingNo())) {
//                            iLoadingNoPrintDetailView.setPrintData(body);
//                        }
                        iLoadingNoPrintDetailView.setPrintData(body);
                        iLoadingNoPrintDetailView.scan(true,body);
                    }

                    @Override
                    protected void onCodeError(ResponseBaseBean t) {
                        super.onCodeError(t);
                        iLoadingNoPrintDetailView.scan(false,null);
                    }

                    @Override
                    public void onError(Throwable e) {
                        super.onError(e);
                        iLoadingNoPrintDetailView.scan(false,null);
                    }
                });
    }

    public void RfPrintLabelScanLogisticNo(){
        if (TextUtils.isEmpty(iLoadingNoPrintDetailView.getLoadingNo())){
            iLoadingNoPrintDetailView.showMsg(R.string.ScanOrEnterLoadNumber);
            return;
        }

        JSONObject params = new JSONObject();
        params.put("logisticNo", iLoadingNoPrintDetailView.getLoadingNo());
        params.put("serialNumber", "");

        HttpRequest.postString(ApiServer.RfPrintLabelScanLogisticNo, params)
                .subscribe(new BaseObserver<String>(iLoadingNoPrintDetailView) {

                    @Override
                    protected void onSucceesBaseBean(String body) {
                        iLoadingNoPrintDetailView.setPrintData(body);
                        iLoadingNoPrintDetailView.requestFocus();
                    }
                });
    }
}
