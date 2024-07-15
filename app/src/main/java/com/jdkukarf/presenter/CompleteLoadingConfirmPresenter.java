package com.jdkukarf.presenter;

import android.text.TextUtils;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.jdkukarf.R;
import com.jdkukarf.model.api.ApiServer;
import com.jdkukarf.model.entity.SerialDetailNewEntity;
import com.jdkukarf.model.util.ResultUtils;
import com.jdkukarf.model.util.okgohttp.BaseObserver;
import com.jdkukarf.model.util.okgohttp.HttpRequest;
import com.jdkukarf.model.util.okgohttp.ResponseBaseBean;
import com.jdkukarf.view.ICompleteLoadConfirmView;

/**
 * 装车完工确认
 */
public class CompleteLoadingConfirmPresenter extends BasePresenter {

    private ICompleteLoadConfirmView iCompleteLoadConfirmView;

    public CompleteLoadingConfirmPresenter(ICompleteLoadConfirmView iCompleteLoadConfirmView) {
        this.iCompleteLoadConfirmView = iCompleteLoadConfirmView;
    }

    // 检查序列号,扫描数量不能超过序列号档案的完工数
    public void checkSerialNo() {
        iCompleteLoadConfirmView.requestSerialNumFocus();

        JSONObject jsonObject = new JSONObject();
        String serialNumber = iCompleteLoadConfirmView.getSerialNumber();
        String loadNo = iCompleteLoadConfirmView.getLoadNo();
        jsonObject.put("qrCode", serialNumber);
        jsonObject.put("loadNo", loadNo);

        HttpRequest.postString(ApiServer.ciLoadCheckSerial, jsonObject)
                .subscribe(new BaseObserver<String>(iCompleteLoadConfirmView) {
                    @Override
                    protected void onSucceesBaseBean(String body) {
                        iCompleteLoadConfirmView.requestSerialNumFocus();

                        String resultData = ResultUtils.getResultData(body);
                        String resultMsg = ResultUtils.getResultMsg(body);
                        if (!TextUtils.isEmpty(resultMsg)) {
                            iCompleteLoadConfirmView.showMsg(resultMsg);
                        }
                        SerialDetailNewEntity serialDetailEntity = JSON.parseObject(resultData, SerialDetailNewEntity.class);
                        iCompleteLoadConfirmView.addAdapterData(serialDetailEntity);
                        iCompleteLoadConfirmView.setLoadNo(serialDetailEntity.getLoadNo());
                        iCompleteLoadConfirmView.playSuccessfulSoundPool();
                    }

                    @Override
                    protected void onCodeError(ResponseBaseBean t) {
                        super.onCodeError(t);
                        iCompleteLoadConfirmView.playErrorSoundPool();
                    }

                    @Override
                    public void onError(Throwable e) {
                        super.onError(e);
                        iCompleteLoadConfirmView.playErrorSoundPool();
                    }
                });
    }

    // 通过主键删除移动序列号表数据
    public void removeMoveSerialByPk(Long jobId, int position) {
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("jobId", jobId);

        HttpRequest.postString(ApiServer.removeLoadSerialByPk, jsonObject)
                .subscribe(new BaseObserver<String>(iCompleteLoadConfirmView) {
                    @Override
                    protected void onSucceesBaseBean(String body) {
                        iCompleteLoadConfirmView.showMsg(R.string.TheSerialNumberHasBeenSuccessfullyRemoved);
                        iCompleteLoadConfirmView.removeAdaptData(position);
                    }

                    @Override
                    protected void onCodeError(ResponseBaseBean t) {
                        super.onCodeError(t);
                        iCompleteLoadConfirmView.playErrorSoundPool();
                    }

                    @Override
                    public void onError(Throwable e) {
                        super.onError(e);
                        iCompleteLoadConfirmView.playErrorSoundPool();
                    }
                });
    }

    /**
     * 装车确认
     */
    public void comfireReceive() {
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("loadNo", iCompleteLoadConfirmView.getLoadNo());

        HttpRequest.postString(ApiServer.comfireReceive, jsonObject)
                .subscribe(new BaseObserver<String>(iCompleteLoadConfirmView) {
                    @Override
                    protected void onSucceesBaseBean(String body) {
                        iCompleteLoadConfirmView.goToLastPage();
                    }

                    @Override
                    protected void onCodeError(ResponseBaseBean t) {
                        super.onCodeError(t);
                        iCompleteLoadConfirmView.playErrorSoundPool();
                    }

                    @Override
                    public void onError(Throwable e) {
                        super.onError(e);
                        iCompleteLoadConfirmView.playErrorSoundPool();
                    }
                });
    }

    /**
     * 如果没有没有扫码明细，则删除完工装车头信息
     */
    public void deleteHeaderIfNoScanData() {
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("loadNo", iCompleteLoadConfirmView.getLoadNo());

        HttpRequest.postString(ApiServer.deleteHeaderIfNoScanData, jsonObject)
                .subscribe(new BaseObserver<String>(iCompleteLoadConfirmView) {
                    @Override
                    protected void onSucceesBaseBean(String body) {
                    }

                    @Override
                    protected void onCodeError(ResponseBaseBean t) {
                    }

                    @Override
                    public void onError(Throwable e) {
                    }
                });
    }
}
