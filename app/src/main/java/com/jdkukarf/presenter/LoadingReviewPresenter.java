package com.jdkukarf.presenter;

import android.text.TextUtils;

import com.alibaba.fastjson.JSONObject;
import com.jdkukarf.model.api.ApiServer;
import com.jdkukarf.model.util.Utils;
import com.jdkukarf.model.util.okgohttp.BaseObserver;
import com.jdkukarf.model.util.okgohttp.HttpRequest;
import com.jdkukarf.model.util.okgohttp.ResponseBaseBean;
import com.jdkukarf.view.ILoadingReviewView;

public class LoadingReviewPresenter extends BasePresenter {
    private ILoadingReviewView view;

    public LoadingReviewPresenter(ILoadingReviewView view) {
        this.view = view;
    }

    public void queryBySerialNo(String serialNo, String loadingNo) {
        if (TextUtils.isEmpty(loadingNo)) {
            view.showMsg("请扫描或输入装载号！");
            return;
        }
        if (TextUtils.isEmpty(serialNo)) {
            view.showMsg("请扫描或输入条码！");
            return;
        }
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("serialNo", Utils.getSerialNum(serialNo));
        jsonObject.put("skuCode", Utils.getProductCode(serialNo));
        jsonObject.put("loadingNo", loadingNo);
        jsonObject.put("qrCode", serialNo);

        HttpRequest.postString(ApiServer.rfQueryLoadingReview, jsonObject)
                .subscribe(new BaseObserver<String>(view) {

                    @Override
                    protected void onSucceesBaseBean(String body) {
                        JSONObject res = JSONObject.parseObject(body);
                        if (0 != res.getIntValue("returnCode")) {
                            view.failConfirm(res.getString("returnMessage"));
                            return;
                        }
                        view.playSuccessSound();
                        view.loadNoRequestFocus();
                    }

                    @Override
                    public void onError(Throwable e) {
                        super.onError(e);
                        view.playFailSound();
                    }

                    @Override
                    protected void onCodeError(ResponseBaseBean t) {
//                        super.onCodeError(t);
                        view.failConfirm(t.getReturnMessage());
                    }
                });
    }
}
