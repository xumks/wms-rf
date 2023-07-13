package com.jdkukarf.presenter;

import com.alibaba.fastjson.JSONObject;
import com.jdkukarf.model.api.ApiServer;
import com.jdkukarf.model.util.okgohttp.BaseObserver;
import com.jdkukarf.model.util.okgohttp.HttpRequest;
import com.jdkukarf.model.util.okgohttp.ResponseBaseBean;
import com.jdkukarf.ui.activity.workbench.inventory.InventoryExcelActivity;

/**
 * created by yuxueqing on 2023-07-13
 */
public class InventoryExcelPresenter extends BasePresenter {

    private InventoryExcelActivity inventoryExcelActivity;

    public InventoryExcelPresenter(InventoryExcelActivity inventoryExcelActivity) {
        this.inventoryExcelActivity = inventoryExcelActivity;
    }

    public void saveDataToDb(String locCode, String qrCode) {
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("locCode",locCode);
        jsonObject.put("qrCode",qrCode);

        HttpRequest.postString(ApiServer.WMSRF_INVENTORY_SAVESCANDATA, jsonObject)
                .subscribe(new BaseObserver<String>(inventoryExcelActivity) {

                    @Override
                    protected void onSucceesBaseBean(String body) {

                    }

                    @Override
                    protected void onCodeError(ResponseBaseBean t) {
                        super.onCodeError(t);
                        inventoryExcelActivity.playErrorSoundPool();
                    }

                    @Override
                    public void onError(Throwable e) {
                        super.onError(e);
                        inventoryExcelActivity.playErrorSoundPool();
                    }
                });

    }
}
