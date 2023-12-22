package com.jdkukarf.presenter;

import static com.jdkukarf.ui.activity.workbench.picking.NumberPickingComfireActivity.TAG;

import android.text.TextUtils;
import android.util.Log;

import com.alibaba.fastjson.JSONObject;
import com.jdkukarf.R;
import com.jdkukarf.model.api.ApiServer;
import com.jdkukarf.model.entity.CommonResponseEntity;
import com.jdkukarf.model.util.okgohttp.BaseObserver;
import com.jdkukarf.model.util.okgohttp.HttpRequest;
import com.jdkukarf.model.util.okgohttp.ResponseBaseBean;
import com.jdkukarf.view.IPackagingReceiptView;

public class PackagingReceiptPresenter extends BasePresenter {

    private IPackagingReceiptView iPackagingReceiptView;

    public PackagingReceiptPresenter(IPackagingReceiptView iPackagingReceiptView) {
        this.iPackagingReceiptView = iPackagingReceiptView;
    }

    // 通过出库单号获取装载号
    public void getRfScanOutBillNo() {
        String outBillNo = iPackagingReceiptView.getOutBillNo();
        if (TextUtils.isEmpty(outBillNo)) {
            iPackagingReceiptView.showMsg(R.string.OutboundNumberCannotBeEmpty);
            return;
        }

        JSONObject jsonObject = new JSONObject();
        jsonObject.put("soNo", iPackagingReceiptView.getOutBillNo());//预约单号

        HttpRequest.postString(ApiServer.rfPkScanSoNo, jsonObject)
                .subscribe(new BaseObserver<String>(iPackagingReceiptView) {
                    @Override
                    protected void onSucceesBaseBean(String body) {
                        iPackagingReceiptView.setViewData(body);
                        iPackagingReceiptView.enableConfirmBtn();
                    }
                });
    }

    // 拣货回单,调用后台接口
    public void getRFLoadConfirm() {
        iPackagingReceiptView.disableConfirmBtn();
        // 校验前段数据是否符合要求
        String errMeg = iPackagingReceiptView.validViewData();
        if (!TextUtils.isEmpty(errMeg)) {
            iPackagingReceiptView.showMsg(errMeg);
            return;
        }

        // 提交
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("soNo", iPackagingReceiptView.getOutBillNo());
        jsonObject.put("logisticNo", iPackagingReceiptView.getLoadingNo());

        HttpRequest.postString(ApiServer.rfPkReceipt, jsonObject)
                .subscribe(new BaseObserver<String>(iPackagingReceiptView) {
                    @Override
                    protected void onSucceesBaseBean(String response) {
                        iPackagingReceiptView.showMsg(R.string.PickingReceiptSuccess);
                        iPackagingReceiptView.cleanView();
                    }

                    @Override
                    protected void onCodeError(ResponseBaseBean t) {
                        super.onCodeError(t);
                        iPackagingReceiptView.showMsg(R.string.PickingReceiptFailure+t.getReturnMessage());
                        Log.d(TAG, "调用接口失败" + t.getReturnMessage());
                        iPackagingReceiptView.enableConfirmBtn();
                    }
                });
    }
}
