package com.jdkukarf.presenter;

import android.text.TextUtils;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.jdkukarf.model.api.ApiServer;
import com.jdkukarf.model.entity.GetLocBySaleOrderEntity;
import com.jdkukarf.model.util.okgohttp.BaseObserver;
import com.jdkukarf.model.util.okgohttp.HttpRequest;
import com.jdkukarf.view.IInventoryLocSearchBySaleOrderView;
import java.util.List;

public class InventoryLocSearchBySaleOrderPresenter extends BasePresenter {
    private IInventoryLocSearchBySaleOrderView view;

    public InventoryLocSearchBySaleOrderPresenter(IInventoryLocSearchBySaleOrderView view) {
        this.view = view;
    }

    public void rfLogisticNoAllocNext() {
        if (TextUtils.isEmpty(view.getLoadingNo())) {
            view.showMsg("请扫描或输入装载号！");
            return;
        }
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("logisticNo", view.getLoadingNo());
        HttpRequest.postString(ApiServer.RfLogisticNoAllocNext, jsonObject)
                .subscribe(new BaseObserver<String>(view) {

                    @Override
                    protected void onSucceesBaseBean(String body) {
                        List<GetLocBySaleOrderEntity> list = JSON.parseArray(
                                JSON.parseObject(body).getString("rfAllocLogisticNoInfoResponse"), GetLocBySaleOrderEntity.class);
                        view.setDatas(list);
                    }
                });
    }

    public void rfLogisticNoAllocConfirm() {
        if (TextUtils.isEmpty(view.getLoadingNo())) {
            view.showMsg("请扫描或输入装载号！");
            return;
        }
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("logisticNo", view.getLoadingNo());
        HttpRequest.postString(ApiServer.RfLogisticNoAllocConfirm, jsonObject)
                .subscribe(new BaseObserver<String>(view) {
                    @Override
                    protected void onSucceesBaseBean(String body) {
                        view.cleanDatas();
                        view.showMsg(JSON.parseObject(body).getString("returnMessage"));
                    }

                });
    }
}
