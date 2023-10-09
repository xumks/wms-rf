package com.jdkukarf.presenter;

import android.text.TextUtils;

import com.alibaba.fastjson.JSONObject;
import com.jdkukarf.R;
import com.jdkukarf.model.api.ApiServer;
import com.jdkukarf.model.util.okgohttp.BaseObserver;
import com.jdkukarf.model.util.okgohttp.HttpRequest;
import com.jdkukarf.view.ILoadingRecordView;

public class LoadingRecordPresenter extends BasePresenter {

    private ILoadingRecordView iLoadingRecordView;

    public LoadingRecordPresenter(ILoadingRecordView iLoadingRecordView) {
        this.iLoadingRecordView = iLoadingRecordView;
    }

    public void getRfScanAppointNo() {
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("appointNo", iLoadingRecordView.getAppointNo());//预约单号

        HttpRequest.postString(ApiServer.RfScanAppointNo, jsonObject)
                .subscribe(new BaseObserver<String>(iLoadingRecordView) {

                    @Override
                    protected void onSucceesBaseBean(String body) {
                        iLoadingRecordView.setViewData(body);
                    }
                });
    }

    public void getRFLoadConfirm() {
        if(TextUtils.isEmpty(iLoadingRecordView.getFlag())){
            iLoadingRecordView.showMsg(R.string.LoadingDataError);
            return;
        }

        if(TextUtils.isEmpty(iLoadingRecordView.getFmLdTime()) ||
                iLoadingRecordView.getMsg(R.string.SelectStartTime).equals(iLoadingRecordView.getFmLdTime())){
            iLoadingRecordView.showMsg(R.string.SelectStartTime);
            return;
        }

        JSONObject jsonObject = new JSONObject();
        jsonObject.put("flag", iLoadingRecordView.getFlag());//标识
        jsonObject.put("appointNo", iLoadingRecordView.getAppointNo());//预约单号
        jsonObject.put("fmLdTime", iLoadingRecordView.getFmLdTime());//装车开始时间
        jsonObject.put("toLdTime", iLoadingRecordView.getToLdTime());//装车完成时间


        HttpRequest.postString(ApiServer.RFLoadConfirm, jsonObject)
                .subscribe(new BaseObserver<String>(iLoadingRecordView) {

                    @Override
                    protected void onSucceesBaseBean(String body) {
                        iLoadingRecordView.showMsg(R.string.LoadingComplete);
                        iLoadingRecordView.cleanView();
                    }
                });
    }
}
