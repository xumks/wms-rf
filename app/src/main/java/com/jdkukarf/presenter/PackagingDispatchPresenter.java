package com.jdkukarf.presenter;

import static com.jdkukarf.ui.activity.workbench.picking.NumberPickingComfireActivity.TAG;

import android.text.TextUtils;
import android.util.Log;
import android.view.View;

import com.alibaba.fastjson.JSONObject;
import com.jdkukarf.R;
import com.jdkukarf.model.api.ApiServer;
import com.jdkukarf.model.entity.CommonResponseEntity;
import com.jdkukarf.model.util.okgohttp.BaseObserver;
import com.jdkukarf.model.util.okgohttp.HttpRequest;
import com.jdkukarf.model.util.okgohttp.ResponseBaseBean;
import com.jdkukarf.view.IPackagingDispatchView;

public class PackagingDispatchPresenter extends BasePresenter {

    private IPackagingDispatchView iPackagingDispatchView;

    public PackagingDispatchPresenter(IPackagingDispatchView iPackagingDispatchView) {
        this.iPackagingDispatchView = iPackagingDispatchView;
    }

    // 通过出库单号获取装载号
    public void getRfScanOutBillNo() {
        String outBillNo = iPackagingDispatchView.getOutBillNo();
        if (TextUtils.isEmpty(outBillNo)) {
            iPackagingDispatchView.showMsg(R.string.OutboundNumberCannotBeEmpty);
            return;
        }

        JSONObject jsonObject = new JSONObject();
        jsonObject.put("soNo", outBillNo);//预约单号

        HttpRequest.postString(ApiServer.rfPkScanSoNo, jsonObject)
                .subscribe(new BaseObserver<String>(iPackagingDispatchView) {
                    @Override
                    protected void onSucceesBaseBean(String body) {
                        System.out.println(body);
                        iPackagingDispatchView.setViewData(body);
                        iPackagingDispatchView.enableConfirmBtn();
                    }
                });
    }

    // 开始拣货,调用后台接口
    public void getRFLoadConfirm() {
        iPackagingDispatchView.disableConfirmBtn();

        // 校验前段数据是否符合要求
        String errMeg = iPackagingDispatchView.validViewData();
        if (!TextUtils.isEmpty(errMeg)) {
            iPackagingDispatchView.showMsg(errMeg);
            return;
        }

        // 提交
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("soNo", iPackagingDispatchView.getOutBillNo());
        jsonObject.put("logisticNo", iPackagingDispatchView.getLoadingNo());
        jsonObject.put("pickOp", iPackagingDispatchView.getEmployeeNo());

        HttpRequest.postString(ApiServer.rfPkDistribute, jsonObject)
                .subscribe(new BaseObserver<String>(iPackagingDispatchView) {
                    @Override
                    protected void onSucceesBaseBean(String response) {
                        iPackagingDispatchView.showMsg(R.string.PickingDispatchSuccess);
                        iPackagingDispatchView.cleanView();
                    }

                    @Override
                    protected void onCodeError(ResponseBaseBean t) {
                        super.onCodeError(t);
                        iPackagingDispatchView.showMsg(R.string.PickingDispatchFailure+t.getReturnMessage());
                        Log.d(TAG, "调用接口失败" + t.getReturnMessage());
                        iPackagingDispatchView.enableConfirmBtn();
                    }
                });
    }
}
