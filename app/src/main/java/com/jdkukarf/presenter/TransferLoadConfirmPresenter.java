package com.jdkukarf.presenter;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.jdkukarf.model.api.ApiServer;
import com.jdkukarf.model.entity.SerialDetailNewEntity;
import com.jdkukarf.model.util.ResultUtils;
import com.jdkukarf.model.util.okgohttp.BaseObserver;
import com.jdkukarf.model.util.okgohttp.HttpRequest;
import com.jdkukarf.model.util.okgohttp.ResponseBaseBean;
import com.jdkukarf.view.ITransferLoadConfirmView;
import com.jdkukarf.view.ITransferLoadConfirmView;

/**
 * Description: 调拨装车确认
 *
 * @author yuxueqing
 * @date 2022-02-16 16:25
 */
public class TransferLoadConfirmPresenter extends BasePresenter {

    private ITransferLoadConfirmView iTransferLoadConfirmView;

    public TransferLoadConfirmPresenter(ITransferLoadConfirmView iTransferLoadConfirmView) {
        this.iTransferLoadConfirmView = iTransferLoadConfirmView;
    }

    // 检查序列号
    public void checkSerialNo(Boolean addFlag) {
        // addFlag为true证明是点确认按钮进入的，否则为扫序列号进入
        if (addFlag == true) {
            addFlag = true;
        } else {
            addFlag = false;
        }
        JSONObject jsonObject = new JSONObject();
        String serialNumber = iTransferLoadConfirmView.getSerialNumber();//序列号框内容
        String ldNo = iTransferLoadConfirmView.getLdNo();//调出装车单号
        String logisticsNo = iTransferLoadConfirmView.getEdLogisticsNo();//装载号

        jsonObject.put("qrCode", serialNumber);
        jsonObject.put("ldNo", ldNo);
        jsonObject.put("logisticsNo", logisticsNo);
        jsonObject.put("addFlag", addFlag);

        HttpRequest.postString(ApiServer.transferLoadCheckSerial, jsonObject)
                .subscribe(new BaseObserver<String>(iTransferLoadConfirmView) {
                    @Override
                    protected void onSucceesBaseBean(String body) {
                        String resultData = ResultUtils.getResultData(body);
                        SerialDetailNewEntity serialDetailEntity = JSON.parseObject(resultData, SerialDetailNewEntity.class);
                        // 如果时序列号直接向适配器中插入数据，否则等待‘确认’后再插入
                        if (serialDetailEntity != null && serialDetailEntity.isSerial()) {
                            iTransferLoadConfirmView.addAdapterData(serialDetailEntity);
                        } else {// 非序列号管理产品，等待‘确认’后再插入
                            iTransferLoadConfirmView.enableQtyAndConfirm();
                        }
                    }

                    @Override
                    protected void onCodeError(ResponseBaseBean t) {
                        super.onCodeError(t);
                        iTransferLoadConfirmView.playErrorSoundPool();
                    }

                    @Override
                    public void onError(Throwable e) {
                        super.onError(e);
                        iTransferLoadConfirmView.playErrorSoundPool();
                    }
                });
    }

    // 通过主键删除调拨装车序列号表数据
    public void removeTransferLoadSerialByPk(Long jobId, int position) {
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("jobId", jobId);

        HttpRequest.postString(ApiServer.removeTransferLoadSerialByPk, jsonObject)
                .subscribe(new BaseObserver<String>(iTransferLoadConfirmView) {
                    @Override
                    protected void onSucceesBaseBean(String body) {
                        iTransferLoadConfirmView.showMsg("序列号移除成功");
                        iTransferLoadConfirmView.removeAdaptData(position);
                    }

                    @Override
                    protected void onCodeError(ResponseBaseBean t) {
                        super.onCodeError(t);
                        iTransferLoadConfirmView.playErrorSoundPool();
                    }

                    @Override
                    public void onError(Throwable e) {
                        super.onError(e);
                        iTransferLoadConfirmView.playErrorSoundPool();
                    }
                });
    }
}
