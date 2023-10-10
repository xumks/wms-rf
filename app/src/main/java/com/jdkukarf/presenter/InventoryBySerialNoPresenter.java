package com.jdkukarf.presenter;

import android.text.TextUtils;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.jdkukarf.R;
import com.jdkukarf.model.api.ApiServer;
import com.jdkukarf.model.entity.TaskContSerialDetailEntity;
import com.jdkukarf.model.util.okgohttp.BaseObserver;
import com.jdkukarf.model.util.okgohttp.HttpRequest;
import com.jdkukarf.view.IInventBySerialNoView;

import java.util.List;

public class InventoryBySerialNoPresenter extends BasePresenter {

    private IInventBySerialNoView iInventBySerialNoView;

    public InventoryBySerialNoPresenter(IInventBySerialNoView iInventBySerialNoView) {
        this.iInventBySerialNoView = iInventBySerialNoView;
    }

    public void confirmTracking() {
        if (TextUtils.isEmpty(iInventBySerialNoView.getCountNo())) {
            iInventBySerialNoView.showMsg(R.string.EnterInventoryOrderNumber);
            return;
        }
        if (TextUtils.isEmpty(iInventBySerialNoView.getLocCode())) {
            iInventBySerialNoView.showMsg(R.string.EnterLocationNumber);
            return;
        }
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("countNo", iInventBySerialNoView.getCountNo());
        jsonObject.put("locCode", iInventBySerialNoView.getLocCode());
        HttpRequest.postString(ApiServer.queryTaskCountSerialDetail, jsonObject)
                .subscribe(new BaseObserver<String>(iInventBySerialNoView) {
                    @Override
                    protected void onSucceesBaseBean(String body) {
                        List<TaskContSerialDetailEntity> setSerialDetailList = JSON.parseArray(
                                JSON.parseObject(body).getString("serialDetailResponse"), TaskContSerialDetailEntity.class);
                        if (setSerialDetailList.size() > 0) {
                            iInventBySerialNoView.nextStep();
                        } else {
                            iInventBySerialNoView.showMsg(R.string.NoRecordsFound);
                        }
                    }

                });

    }

}
