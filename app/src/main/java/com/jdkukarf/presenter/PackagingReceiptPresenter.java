package com.jdkukarf.presenter;

import android.text.TextUtils;

import com.alibaba.fastjson.JSONObject;
import com.jdkukarf.model.api.ApiServer;
import com.jdkukarf.model.entity.CommonResponseEntity;
import com.jdkukarf.model.util.okgohttp.BaseObserver;
import com.jdkukarf.model.util.okgohttp.HttpRequest;
import com.jdkukarf.view.IPackagingReceiptView;

public class PackagingReceiptPresenter extends BasePresenter {

    private IPackagingReceiptView iPackagingReceiptView;

    public PackagingReceiptPresenter(IPackagingReceiptView iPackagingReceiptView) {
        this.iPackagingReceiptView = iPackagingReceiptView;
    }

    // 通过出库单号获取装载号
    public void getRfScanOutBillNo() {
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("appointNo", iPackagingReceiptView.getOutBillNo());//预约单号

        HttpRequest.postString(ApiServer.rfPkScanSoNo, jsonObject)
                .subscribe(new BaseObserver<String>(iPackagingReceiptView) {
                    @Override
                    protected void onSucceesBaseBean(String body) {
                        iPackagingReceiptView.setViewData(body);
                    }
                });
    }

    // 拣货回单,调用后台接口
    public void getRFLoadConfirm() {
        // 校验前段数据是否符合要求
        String errMeg = iPackagingReceiptView.validViewData();
        if (!TextUtils.isEmpty(errMeg)) {
            iPackagingReceiptView.showMsg(errMeg);
            return;
        }

        // 提交
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("soNo", iPackagingReceiptView.getOutBillNo());

        HttpRequest.postString(ApiServer.rfPkDistribute, jsonObject)
                .subscribe(new BaseObserver<String>(iPackagingReceiptView) {
                    @Override
                    protected void onSucceesBaseBean(String response) {
                        Boolean isSuccess = CommonResponseEntity.getResponseJson(response);
                        if(!isSuccess){
                            iPackagingReceiptView.showMsg("拣货回单失败！");
                        }

                        iPackagingReceiptView.showMsg("拣货回单成功！");
                        iPackagingReceiptView.cleanView();
                    }
                });
    }
}
