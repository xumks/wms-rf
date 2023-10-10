package com.jdkukarf.presenter;

import android.text.TextUtils;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.jdkukarf.R;
import com.jdkukarf.model.api.ApiServer;
import com.jdkukarf.model.entity.GetToBeExceHandleTaskWorkEntity;
import com.jdkukarf.model.util.okgohttp.BaseObserver;
import com.jdkukarf.model.util.okgohttp.HttpRequest;
import com.jdkukarf.view.IElevatorPortAbnormalView;

import java.util.ArrayList;
import java.util.List;

public class ElevatorPortAbnormalPresenter extends BasePresenter {
    private IElevatorPortAbnormalView iElevatorPortAbnormalView;

    public ElevatorPortAbnormalPresenter(IElevatorPortAbnormalView iElevatorPortAbnormalView) {
        this.iElevatorPortAbnormalView = iElevatorPortAbnormalView;
    }

    public void queryTraying() {
        String serialNo = iElevatorPortAbnormalView.getSerialNo();
        if (TextUtils.isEmpty(serialNo)) {
            iElevatorPortAbnormalView.showMsg(R.string.ScanError);
            return;
        }

        JSONObject jsonObject = new JSONObject();
        jsonObject.put("serialNo", serialNo);
        jsonObject.put("trayCode", "");
        HttpRequest.postString(ApiServer.WMSRF_TL_queryDetailStock, jsonObject)
                .subscribe(new BaseObserver<String>(iElevatorPortAbnormalView) {

                    @Override
                    protected void onSucceesBaseBean(String body) {
                        iElevatorPortAbnormalView.setPalletCode(JSON.parseObject(body).getString("trayCode"));

                        if (TextUtils.isEmpty(JSON.parseObject(body).getString("trayCode"))) {
                            iElevatorPortAbnormalView.showMsg(R.string.TrayNumberEmpty);
                            return;
                        }

                        getToBeExceHandleTaskWork(true);
                    }

                    @Override
                    public void onError(Throwable e) {
                        super.onError(e);
                        iElevatorPortAbnormalView.focusSerialNo();
                        iElevatorPortAbnormalView.setPalletCode("");
                    }
                });

    }

    public void getToBeExceHandleTaskWork(boolean isScanSerial) {
        if (TextUtils.isEmpty(iElevatorPortAbnormalView.getPalletCode())) {
            iElevatorPortAbnormalView.showMsg(R.string.ScanOrEnterTrayCode);
            return;
        }
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("taskTdrNo", iElevatorPortAbnormalView.getPalletCode());
        HttpRequest.postString(ApiServer.getToBeExceHandleTaskWork, jsonObject)
                .subscribe(new BaseObserver<String>(iElevatorPortAbnormalView) {

                    @Override
                    protected void onSucceesBaseBean(String body) {
                        List<GetToBeExceHandleTaskWorkEntity.DetailListBean> getToBeExceHandleTaskWorkEntityList = JSON.parseArray(
                                JSON.parseObject(body).getString("detailList"), GetToBeExceHandleTaskWorkEntity.DetailListBean.class);
                        iElevatorPortAbnormalView.refresh(getToBeExceHandleTaskWorkEntityList);
                        if (isScanSerial) {
                            iElevatorPortAbnormalView.focusSerialNo();
                        } else {
                            iElevatorPortAbnormalView.focusPalletCode();
                        }
                    }

                });

    }

    public void execHandle() {
        if (null == iElevatorPortAbnormalView.getList() || iElevatorPortAbnormalView.getList().size() == 0) {
            iElevatorPortAbnormalView.showMsg(R.string.ScanOrEnterTrayOrTrayCode);
            return;
        }
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("taskTdoNo", iElevatorPortAbnormalView.getPalletCode());
        HttpRequest.postString(ApiServer.execHandle, jsonObject)
                .subscribe(new BaseObserver<String>(iElevatorPortAbnormalView) {

                    @Override
                    protected void onSucceesBaseBean(String body) {
                        iElevatorPortAbnormalView.setSerialNo("");
                        iElevatorPortAbnormalView.setPalletCode("");
                        iElevatorPortAbnormalView.refresh(new ArrayList<>());
                        iElevatorPortAbnormalView.showMsg(R.string.OperationSuccessful);
                    }

                });

    }

}
