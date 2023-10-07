package com.jdkukarf.presenter;

import android.text.TextUtils;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.jdkukarf.R;
import com.jdkukarf.model.api.ApiServer;
import com.jdkukarf.model.entity.SerialDetailEntity;
import com.jdkukarf.model.util.Utils;
import com.jdkukarf.model.util.okgohttp.BaseObserver;
import com.jdkukarf.model.util.okgohttp.HttpRequest;
import com.jdkukarf.model.util.okgohttp.ResponseBaseBean;
import com.jdkukarf.view.ICancelSerialPickingView;

import java.util.List;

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
     * 扫描序列号
     */
    public void WMSRF_SERIAL_CANCEL_PICKING_SCAN() {
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("serialNo", Utils.getSerialNum(iCancelSerialPickingView.getSerialNumber())); //序列号
        jsonObject.put("workNo", Utils.getWorkCode(iCancelSerialPickingView.getSerialNumber()));    //工单号
        HttpRequest.postString(ApiServer.WMSRF_SERIAL_CANCEL_PICKING_SCAN, jsonObject)
                .subscribe(new BaseObserver<String>(iCancelSerialPickingView) {
                    @Override
                    protected void onSucceesBaseBean(String body) {
                        if (TextUtils.isEmpty(body)) {
                            iCancelSerialPickingView.showMsg(R.string.TheReturnedResultIsAbnormal);
                            return;
                        }
                        SerialDetailEntity serialDetailEntity = JSON.parseObject(body, SerialDetailEntity.class);
                        if (serialDetailEntity == null) {
                            iCancelSerialPickingView.showMsg(R.string.TheReturnedResultIsAbnormal);
                            return;
                        }
                        iCancelSerialPickingView.addAdapterData(serialDetailEntity);
                    }

                    @Override
                    public void onError(Throwable e) {
                        super.onError(e);
                        iCancelSerialPickingView.playErrorSoundPool();
                    }

                    @Override
                    protected void onCodeError(ResponseBaseBean t) {
                        super.onCodeError(t);
                        iCancelSerialPickingView.playErrorSoundPool();
                    }
                });
    }

    /**
     * 取消拣货
     */
    public void comfireCancelPicking() {
        List<Object> adapterData = iCancelSerialPickingView.getAdapterData();
        String locCode = iCancelSerialPickingView.getLocCode();

        if (TextUtils.isEmpty(locCode)) {
            iCancelSerialPickingView.showMsg(R.string.ShelfLocationCannotBeEmpty);
            return;
        }

        if (adapterData.size() == 0) {
            iCancelSerialPickingView.showMsg(R.string.SerialNumberListCannotBeEmpty);
            return;
        }
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("serialsDetails", adapterData);//序列号集合
        jsonObject.put("locCode", locCode);//序列号集合
        HttpRequest.postString(ApiServer.WMSRF_SERIAL_CANCEL_PICKING, jsonObject)
                .subscribe(new BaseObserver<String>(iCancelSerialPickingView) {

                    @Override
                    protected void onSucceesBaseBean(String body) {
                        JSONObject jsonObject = JSONObject.parseObject(body);
                        iCancelSerialPickingView.cleanData();
                        iCancelSerialPickingView.showMsg(R.string.TheCancellationWasSuccessful);
                    }

                    @Override
                    protected void onCodeError(ResponseBaseBean t) {
                        super.onCodeError(t);
                        iCancelSerialPickingView.playErrorSoundPool();
                    }
                });
    }
}
