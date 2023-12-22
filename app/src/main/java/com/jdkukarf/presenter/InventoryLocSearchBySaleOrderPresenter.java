package com.jdkukarf.presenter;

import android.text.TextUtils;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.jdkukarf.model.api.ApiServer;
import com.jdkukarf.model.entity.GetLocBySaleOrderEntity;
import com.jdkukarf.model.util.Utils;
import com.jdkukarf.model.util.okgohttp.BaseObserver;
import com.jdkukarf.model.util.okgohttp.HttpRequest;
import com.jdkukarf.model.util.okgohttp.ResponseBaseBean;
import com.jdkukarf.view.IInventoryLocSearchBySaleOrderView;

import java.util.ArrayList;
import java.util.List;

public class InventoryLocSearchBySaleOrderPresenter extends BasePresenter {
    private IInventoryLocSearchBySaleOrderView view;

    public InventoryLocSearchBySaleOrderPresenter(IInventoryLocSearchBySaleOrderView view) {
        this.view = view;
    }

    public void rfQueryLocBySaleOrder(String serialNo) {
        if (TextUtils.isEmpty(serialNo)) {
            view.showMsg("请扫描或输入条码！");
            return;
        }
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("serialNo", Utils.getSerialNum(serialNo));
        jsonObject.put("workNo", Utils.getWorkCode(serialNo));

        HttpRequest.postString(ApiServer.rfQueryLocBySaleOrder, jsonObject)
                .subscribe(new BaseObserver<String>(view) {

                    @Override
                    protected void onSucceesBaseBean(String body) {
                        JSONObject res = JSONObject.parseObject(body);
                        if (0 != res.getIntValue("returnCode")) {
                            view.showMsg(res.getString("returnMessage"));
                            view.cleanDatas();
                            return;
                        }
                        List<GetLocBySaleOrderEntity> list = JSON.parseArray(
                                JSON.parseObject(body).getString("returnData"), GetLocBySaleOrderEntity.class);
                        if (list != null && list.size() > 0) {
                            view.setDatas(list);
                        } else {
                            view.cleanDatas();
                        }
                    }

                    @Override
                    public void onError(Throwable e) {
                        super.onError(e);
                        view.cleanDatas();
                    }

                    @Override
                    protected void onCodeError(ResponseBaseBean t) {
                        super.onCodeError(t);
                        view.cleanDatas();
                    }
                });
    }
}
