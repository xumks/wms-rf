package com.jdkukarf.presenter;

import android.text.TextUtils;

import com.alibaba.fastjson.JSONObject;
import com.jdkukarf.R;
import com.jdkukarf.model.api.ApiServer;
import com.jdkukarf.model.util.okgohttp.BaseObserver;
import com.jdkukarf.model.util.okgohttp.HttpRequest;
import com.jdkukarf.view.ICancelLoadVehicleDetailView;

import static com.jdkukarf.ui.activity.workbench.loadvehicle.CancelLoadVehicleActivity.CANCEL_LOAD_VEHICLE;
import static com.jdkukarf.ui.activity.workbench.loadvehicle.CancelLoadVehicleActivity.CANCEL_PALLET;

public class CancelLoadVehicleDetailPresenter extends BasePresenter {

    private ICancelLoadVehicleDetailView iCancelLoadVehicleDetailView;

    public CancelLoadVehicleDetailPresenter(ICancelLoadVehicleDetailView iCancelLoadVehicleDetailView) {
        this.iCancelLoadVehicleDetailView = iCancelLoadVehicleDetailView;

    }

    public int getButtonName() {
        String title = iCancelLoadVehicleDetailView.getName();
        int buttonName = -1;
        switch (title) {
            case CANCEL_LOAD_VEHICLE:
                buttonName = R.string.cancel_load_vehicle_complete;
                break;
            case CANCEL_PALLET:
                buttonName = R.string.confirm_number;
                break;
        }
        return buttonName;
    }

    public void operate() {
        String title = iCancelLoadVehicleDetailView.getName();
        String url = "";
        switch (title) {
            case CANCEL_LOAD_VEHICLE:
                url = ApiServer.WMSRF_TL_updateStockLocBytrayCode;
                break;
            case CANCEL_PALLET:
                url = ApiServer.WMSRF_TL_deleteStockLocBytrayCode;
                break;
        }

        if (TextUtils.isEmpty(iCancelLoadVehicleDetailView.getPalletCode())) {
            iCancelLoadVehicleDetailView.showMsg(R.string.NoCorrespondingTrayNumberFound);
            return;
        }

        JSONObject jsonObject = new JSONObject();
        jsonObject.put("trayCode", iCancelLoadVehicleDetailView.getPalletCode());
        HttpRequest.postString(url, jsonObject)
                .subscribe(new BaseObserver<String>(iCancelLoadVehicleDetailView) {

                    @Override
                    protected void onSucceesBaseBean(String body) {
                        iCancelLoadVehicleDetailView.successChangeView();
                    }

                });
    }

}
