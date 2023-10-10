package com.jdkukarf.presenter;

import android.text.TextUtils;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.jdkukarf.R;
import com.jdkukarf.model.api.ApiServer;
import com.jdkukarf.model.util.okgohttp.BaseObserver;
import com.jdkukarf.model.util.okgohttp.HttpRequest;
import com.jdkukarf.view.ILoadingNoPrintView;

public class LoadingNoPrintPresenter extends BasePresenter {
    private ILoadingNoPrintView iLoadingNoPrintView;

    public LoadingNoPrintPresenter(ILoadingNoPrintView iLoadingNoPrintView){
        this.iLoadingNoPrintView = iLoadingNoPrintView;
    }



    public void RfPrintLabelScanLogisticNo(){
        if (TextUtils.isEmpty(iLoadingNoPrintView.getLogisticNo())){
            iLoadingNoPrintView.showMsg(R.string.ScanOrEnterLoadNumber);
            return;
        }

        JSONObject params = new JSONObject();
        params.put("logisticNo", iLoadingNoPrintView.getLogisticNo());
        params.put("serialNumber", "");

        HttpRequest.postString(ApiServer.RfPrintLabelScanLogisticNo, params)
                .subscribe(new BaseObserver<String>(iLoadingNoPrintView) {

                    @Override
                    protected void onSucceesBaseBean(String body) {
                        iLoadingNoPrintView.goToLoadingNoPrintDetailActivity(body);
                    }
                });
    }
}
