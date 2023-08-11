package com.jdkukarf.presenter;

import com.alibaba.fastjson.JSONObject;
import com.jdkukarf.model.api.ApiServer;
import com.jdkukarf.model.util.okgohttp.BaseObserver;
import com.jdkukarf.model.util.okgohttp.HttpRequest;
import com.jdkukarf.model.util.okgohttp.ResponseBaseBean;
import com.jdkukarf.view.ICancelSerialPickingView;

/**
 * 序列号取消拣货
 * created by yuxueqing on 2023-08-10
 */
public class CancelSerialPickingPresent extends BasePresenter {

    private ICancelSerialPickingView iCancelSerialPickingView;

    public CancelSerialPickingPresent(ICancelSerialPickingView iCancelSerialPickingView) {
        this.iCancelSerialPickingView = iCancelSerialPickingView;
    }

    /**
     * 取消拣货
     */
    public void comfireCancelPicking() {
        if (iCancelSerialPickingView.getAdapterData().size() == 0) {
            iCancelSerialPickingView.showMsg("序列号列表不能为空");
            return;
        }
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("serialsDetails", iCancelSerialPickingView.getAdapterData());//序列号集合
        HttpRequest.postString(ApiServer.WMSRF_RC_SAP_RecevingBySerials, jsonObject)
                .subscribe(new BaseObserver<String>(iCancelSerialPickingView) {

                    @Override
                    protected void onSucceesBaseBean(String body) {
                        JSONObject jsonObject = JSONObject.parseObject(body);
                        iCancelSerialPickingView.showMsg("取消成功");
                        iCancelSerialPickingView.setViewEnabled(false);
                    }

                    @Override
                    protected void onCodeError(ResponseBaseBean t) {
                        super.onCodeError(t);
                        iCancelSerialPickingView.playErrorSoundPool();
                    }
                });
    }
}
