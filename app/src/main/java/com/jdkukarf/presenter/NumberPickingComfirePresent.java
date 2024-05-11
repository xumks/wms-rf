
package com.jdkukarf.presenter;

import android.text.TextUtils;
import android.util.Log;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.jdkukarf.R;
import com.jdkukarf.model.api.ApiServer;
import com.jdkukarf.model.entity.SerialDetailRequest;
import com.jdkukarf.model.util.Utils;
import com.jdkukarf.model.util.okgohttp.BaseObserver;
import com.jdkukarf.model.util.okgohttp.HttpRequest;
import com.jdkukarf.model.util.okgohttp.ResponseBaseBean;
import com.jdkukarf.view.INumberPickingComfireView;

import java.util.Date;

import static com.jdkukarf.ui.activity.workbench.picking.NumberPickingComfireActivity.TAG;

/**
 * Created by 89005386 on 2019/1/7.
 */

public class NumberPickingComfirePresent extends BasePresenter {

    private INumberPickingComfireView iNumberPickingComfireView;

    public NumberPickingComfirePresent(INumberPickingComfireView iNumberPickingComfireView) {
        this.iNumberPickingComfireView = iNumberPickingComfireView;
    }

    //校验序列号是不是存在方法
    public void getWMSRF_PK_CheckSerialNo() {
        Log.d(TAG, iNumberPickingComfireView.getMsg(R.string.CallWMSRF_PK_CheckSerialNoInterface)+ iNumberPickingComfireView.getTime());
        String currentSerialNumber = iNumberPickingComfireView.getSerialNumber();
        if (TextUtils.isEmpty(currentSerialNumber)) {
            iNumberPickingComfireView.showMsg(R.string.PleaseScanOrEnterSerialNumber);
            return;
        }

        JSONObject jsonObject = new JSONObject();
        jsonObject.put("qrCode", currentSerialNumber);//二维码
        jsonObject.put("soNo", iNumberPickingComfireView.getSoNo());
        jsonObject.put("serailNo", Utils.getSerialNum(currentSerialNumber));
        boolean isEqual = TextUtils.equals(currentSerialNumber, Utils.getProductCode(currentSerialNumber));
        jsonObject.put("skuCode", isEqual ? "" : Utils.getProductCode(currentSerialNumber));
        // 仅记录扫描错误日志用,写死得原因在于,扫描得时候除了输入出库单号得情况下能拿到出库单类型,其它情况下取不到,此处设置个默认值
        jsonObject.put("orderType", "SO_SAP");
        // 记录日志用-新增得字段
        jsonObject.put("orderNo", iNumberPickingComfireView.getLogisticNo());
        Log.d(TAG, iNumberPickingComfireView.getMsg(R.string.CallWMSRF_PK_CheckSerialNoInterfaceWithOrderConversion) + iNumberPickingComfireView.getTime());
        HttpRequest.postString(ApiServer.WMSRF_PK_CheckSerialNo, jsonObject)
                .subscribe(new BaseObserver<String>(iNumberPickingComfireView) {

                    @Override
                    protected void onSucceesBaseBean(String body) {
                        Log.d(TAG, "调用WMSRF_PK_CheckSerialNo接口（成功）：" + iNumberPickingComfireView.getTime());
                        iNumberPickingComfireView.scanSerialDetailAll(body);
                    }

                    @Override
                    protected void onCodeError(ResponseBaseBean t) {
                        super.onCodeError(t);
                        Log.d(TAG, "调用WMSRF_PK_CheckSerialNo接口（失败）：" + iNumberPickingComfireView.getTime());
                        iNumberPickingComfireView.initView();
                        iNumberPickingComfireView.playErrorSoundPool();
                    }

                    @Override
                    public void onError(Throwable e) {
                        super.onError(e);
                        Log.d(TAG, "调用WMSRF_PK_CheckSerialNo接口（失败）：" + iNumberPickingComfireView.getTime());
                        iNumberPickingComfireView.initView();
                        iNumberPickingComfireView.playErrorSoundPool();
                    }
                });
    }

    public void getWMSRF_PK_GetInvBySerialNo(final SerialDetailRequest item) {
        Log.d(TAG, "调用WMSRF_PK_GetInvBySerialNo接口（调用接口）：" + iNumberPickingComfireView.getTime());
        String currentSerialNumber = iNumberPickingComfireView.getSerialNumber();
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("qrCode", currentSerialNumber);//二维码
        jsonObject.put("soNo", item.getSoNo());
        jsonObject.put("locCode", item.getLocCode());
        jsonObject.put("serailNo", Utils.getSerialNum(currentSerialNumber));
        jsonObject.put("skuCode", item.getSkuCode());
        jsonObject.put("traceId", item.getTraceId());
        jsonObject.put("allocId", item.getAllocId());
        jsonObject.put("logisticNo", iNumberPickingComfireView.getLogisticNo());
        jsonObject.put("trayCode", "");
        jsonObject.put("isTraying", "N");
        jsonObject.put("ownerCode", item.getOwnerCode());

        Log.d(TAG, "调用WMSRF_PK_GetInvBySerialNo接口（入参处理包含工单转换）：" + iNumberPickingComfireView.getTime());
        HttpRequest.postString(ApiServer.WMSRF_PK_GetInvBySerialNo, jsonObject)
                .subscribe(new BaseObserver<String>(iNumberPickingComfireView) {

                    @Override
                    protected void onSucceesBaseBean(String body) {
                        iNumberPickingComfireView.showMsg(R.string.PickSucceeded);
                        Log.d(TAG, "调用WMSRF_PK_GetInvBySerialNo接口（成功）：" + iNumberPickingComfireView.getTime());
                        item.setLocCode(JSON.parseObject(body).getString("locCode"));
                        item.setDef4(JSON.parseObject(body).getString("def4"));
                        item.setDef5(JSON.parseObject(body).getString("def5"));
                        iNumberPickingComfireView.setViewData(item);
                        iNumberPickingComfireView.setCounts(item);
                        iNumberPickingComfireView.requestFocus();
                        try {
                            iNumberPickingComfireView.print(JSON.parseObject(body).getString("printObject"));
                        } catch (Exception e) {
                            Log.e("打印报错",e.getMessage());
                        }
                    }

                    @Override
                    protected void onCodeError(ResponseBaseBean t) {
                        super.onCodeError(t);
                        Log.d(TAG, "调用WMSRF_PK_GetInvBySerialNo接口（失败）：" + iNumberPickingComfireView.getTime());
                        iNumberPickingComfireView.initView();
                        iNumberPickingComfireView.playErrorSoundPool();
                    }

                    @Override
                    public void onError(Throwable e) {
                        super.onError(e);
                        Log.d(TAG, "调用WMSRF_PK_GetInvBySerialNo接口（失败）：" + iNumberPickingComfireView.getTime());
                        iNumberPickingComfireView.initView();
                        iNumberPickingComfireView.playErrorSoundPool();
                    }
                });
    }

    public void getWMSRF_PK_UpdateSoSerial(final SerialDetailRequest item) {
        Log.d(TAG, "调用WMSRF_PK_UpdateSoSerial接口（调用接口）：" + iNumberPickingComfireView.getTime());
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("soNo", item.getSoNo());
        jsonObject.put("serailNo", Utils.getSerialNum(iNumberPickingComfireView.getSerialNumber()));
        jsonObject.put("skuCode", item.getSkuCode());
        jsonObject.put("allocId", item.getAllocId());
        jsonObject.put("logisticNo", iNumberPickingComfireView.getLogisticNo());
        jsonObject.put("trayCode", "");
        jsonObject.put("isTraying", "N");
        Log.d(TAG, "调用WMSRF_PK_UpdateSoSerial接口（入参处理包含工单转换）：" + iNumberPickingComfireView.getTime());
        HttpRequest.postString(ApiServer.WMSRF_PK_UpdateSoSerial, jsonObject)
                .subscribe(new BaseObserver<String>(iNumberPickingComfireView) {

                    @Override
                    protected void onSucceesBaseBean(String body) {
                        Log.d(TAG, "调用WMSRF_PK_UpdateSoSerial接口（成功）：" + iNumberPickingComfireView.getTime());
                        iNumberPickingComfireView.showMsg(R.string.PickSucceeded);
                        iNumberPickingComfireView.setViewData(item);
                        iNumberPickingComfireView.setCounts(item);
                        iNumberPickingComfireView.requestFocus();
                        try {
                            iNumberPickingComfireView.print(JSON.parseObject(body).getString("printObject"));
                        } catch (Exception e) {
                            Log.e("打印报错",e.getMessage());
                        }
                    }

                    @Override
                    protected void onCodeError(ResponseBaseBean t) {
                        super.onCodeError(t);
                        Log.d(TAG, "调用WMSRF_PK_UpdateSoSerial接口（失败）：" + iNumberPickingComfireView.getTime());
                        iNumberPickingComfireView.initView();
                        iNumberPickingComfireView.playErrorSoundPool();
                    }

                    @Override
                    public void onError(Throwable e) {
                        super.onError(e);
                        Log.d(TAG, "调用WMSRF_PK_UpdateSoSerial接口（失败）：" + iNumberPickingComfireView.getTime());
                        iNumberPickingComfireView.initView();
                        iNumberPickingComfireView.playErrorSoundPool();
                    }
                });
    }

    public void RfPrintLabelScanSerialNumber(){
        JSONObject params = new JSONObject();
        params.put("logisticNo", iNumberPickingComfireView.getLogisticNo());
        params.put("serialNumber", iNumberPickingComfireView.getSerialNumber());

        HttpRequest.postString(ApiServer.RfPrintLabelScanSerialNumberByPicking, params)
                .subscribe(new BaseObserver<String>(iNumberPickingComfireView) {

                    @Override
                    protected void onSucceesBaseBean(String body) {
                        iNumberPickingComfireView.setPrintData(body);
                        try {
                            iNumberPickingComfireView.printZZMB();
                        } catch (Exception e) {
                            Log.e("打印报错",e.getMessage());
                        }
                    }

                    @Override
                    protected void onCodeError(ResponseBaseBean t) {
                        super.onCodeError(t);
                    }

                    @Override
                    public void onError(Throwable e) {
                        super.onError(e);
                    }
                });
    }

    public void getRfSavePickLog(String soNo, String skuCode) {
        String currentSerialNumber = iNumberPickingComfireView.getSerialNumber();
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("qrCode", currentSerialNumber);//二维码
        jsonObject.put("soNo", soNo);
        jsonObject.put("serailNo", Utils.getSerialNum(currentSerialNumber));
        jsonObject.put("skuCode", skuCode);
        jsonObject.put("lotAtt05", Utils.getModelNo(currentSerialNumber));

        HttpRequest.postString(ApiServer.RfSavePickLog, jsonObject)
                .subscribe(new BaseObserver<String>(iNumberPickingComfireView) {

                    @Override
                    protected void onSucceesBaseBean(String body) {
                    }

                    @Override
                    protected void onCodeError(ResponseBaseBean t) {
                        super.onCodeError(t);
                        iNumberPickingComfireView.initView();
                        iNumberPickingComfireView.playErrorSoundPool();
                    }

                    @Override
                    public void onError(Throwable e) {
                        super.onError(e);
                        iNumberPickingComfireView.initView();
                        iNumberPickingComfireView.playErrorSoundPool();
                    }
                });
    }

    //确认方法
    public void getWMSRF_PK_SavePick_new(final boolean isConfirm) {

        if (isConfirm && iNumberPickingComfireView.getSerialDetail() == null) {
            iNumberPickingComfireView.showMsg(R.string.SelectItemsToPick);
            return;
        }

        if (isConfirm && TextUtils.isEmpty(iNumberPickingComfireView.getPickingNumber()) &&
                "N".equals(iNumberPickingComfireView.getSerialDetail().getIsSerial())) {
            iNumberPickingComfireView.showMsg(R.string.EnterPickingQuantity);
            return;
        }

        try {
            if (isConfirm && Double.parseDouble(iNumberPickingComfireView.getPickingNumber()) >
                    Double.parseDouble(iNumberPickingComfireView.getSerialDetail().getQtyUnpkEa())) {
                iNumberPickingComfireView.showMsg(R.string.PickingQuantityExceedsStock);
                return;
            }
        } catch (Exception e) {
            iNumberPickingComfireView.showMsg(R.string.PickingQuantityInputException);
            return;
        }

        JSONObject jsonObject = new JSONObject();
        jsonObject.put("logisticNo", iNumberPickingComfireView.getLogisticNo());
        if (isConfirm) {//确定--取序列号里面的出库单号
            jsonObject.put("soNo", iNumberPickingComfireView.getSerialDetail().getSoNo());
        } else {//结单--取上一个页面给的出库单号
            jsonObject.put("soNo", iNumberPickingComfireView.getSoNo());
        }
        if (isConfirm && "N".equals(iNumberPickingComfireView.getSerialDetail().getIsSerial())) {
            jsonObject.put("soNo", iNumberPickingComfireView.getSoNo());
            jsonObject.put("allocId", iNumberPickingComfireView.getSerialDetail().getAllocId());
            jsonObject.put("skuCode", iNumberPickingComfireView.getSerialDetail().getSkuCode());
            jsonObject.put("qty", iNumberPickingComfireView.getPickingNumber());
            jsonObject.put("modelNo",Utils.getModelNo(iNumberPickingComfireView.getSerialNumber()));
        }

        jsonObject.put("logisticNo", iNumberPickingComfireView.getLogisticNo());
        jsonObject.put("waveNo", iNumberPickingComfireView.getWaveNo());
        jsonObject.put("trayCode", "");
        jsonObject.put("isTraying", "N");

        HttpRequest.postString(ApiServer.WMSRF_PK_SavePick_new, jsonObject)
                .subscribe(new BaseObserver<String>(iNumberPickingComfireView) {

                    @Override
                    protected void onSucceesBaseBean(String body) {
                        System.out.println("WMSRF_PK_SavePick_new");
                        System.out.println(body);
                        if (isConfirm) {
                            iNumberPickingComfireView.setCounts(iNumberPickingComfireView.getSerialDetail());
                            iNumberPickingComfireView.initView();
                            try {
                                iNumberPickingComfireView.printNotSerial(JSON.parseObject(body).getString("printObject"));
                            } catch (Exception e) {
                                Log.e("打印报错",e.getMessage());
                            }
                        } else {
                            iNumberPickingComfireView.numberPickingSuccessfully();
                        }
                    }

                    @Override
                    protected void onCodeError(ResponseBaseBean t) {
                        super.onCodeError(t);
                        if (isConfirm) {
                            iNumberPickingComfireView.initView();
                            iNumberPickingComfireView.playErrorSoundPool();
                        }
                    }

                    @Override
                    public void onError(Throwable e) {
                        super.onError(e);
                        if (isConfirm) {
                            iNumberPickingComfireView.initView();
                            iNumberPickingComfireView.playErrorSoundPool();
                        }
                    }
                });
    }

}
