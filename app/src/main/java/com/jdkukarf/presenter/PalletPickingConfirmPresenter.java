
package com.jdkukarf.presenter;

import android.text.TextUtils;
import android.util.Log;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.jdkukarf.R;
import com.jdkukarf.model.api.ApiServer;
import com.jdkukarf.model.entity.SerialDetailRequest;
import com.jdkukarf.model.entity.StockLabelPrintEntity;
import com.jdkukarf.model.util.Utils;
import com.jdkukarf.model.util.okgohttp.BaseObserver;
import com.jdkukarf.model.util.okgohttp.HttpRequest;
import com.jdkukarf.model.util.okgohttp.ResponseBaseBean;
import com.jdkukarf.view.IPalletPickingConfirmView;

import static com.jdkukarf.ui.activity.workbench.picking.NumberPickingComfireActivity.TAG;

import java.util.List;

/**
 * Created by 89005386 on 2019/1/7.
 */

public class PalletPickingConfirmPresenter extends BasePresenter {

    private IPalletPickingConfirmView iPalletPickingConfirmView;

    public PalletPickingConfirmPresenter(IPalletPickingConfirmView iPalletPickingConfirmView) {
        this.iPalletPickingConfirmView = iPalletPickingConfirmView;
    }

    //校验序列号是不是存在方法
    public void getWMSRF_PK_CheckSerialNo() {
        Log.d(TAG, "调用WMSRF_PK_CheckSerialNo接口（调用接口）：" + iPalletPickingConfirmView.getTime());
        String currentSerialNumber = iPalletPickingConfirmView.getSerialNumber();
        if(TextUtils.isEmpty(currentSerialNumber)){
            iPalletPickingConfirmView.showMsg(R.string.PleaseScanOrEnterSerialNumber);
            return;
        }

        JSONObject jsonObject = new JSONObject();
        jsonObject.put("qrCode", currentSerialNumber);//二维码
        jsonObject.put("soNo", iPalletPickingConfirmView.getSoNo());
        jsonObject.put("serailNo", Utils.getSerialNum(currentSerialNumber));
        boolean isEqual = TextUtils.equals(currentSerialNumber, Utils.getProductCode(currentSerialNumber));
        jsonObject.put("skuCode", isEqual ? "" : Utils.getProductCode(currentSerialNumber));
        Log.d(TAG, "调用WMSRF_PK_CheckSerialNo接口（入参处理包含工单转换）：" + iPalletPickingConfirmView.getTime());
        HttpRequest.postString(ApiServer.WMSRF_PK_CheckSerialNo, jsonObject)
                .subscribe(new BaseObserver<String>(iPalletPickingConfirmView) {

                    @Override
                    protected void onSucceesBaseBean(String body) {
                        Log.d(TAG, "调用WMSRF_PK_CheckSerialNo接口（成功）：" + iPalletPickingConfirmView.getTime());
//                        iPalletPickingConfirmView.scanSerialDetail( JSON.parseObject(body).getString("skuCode"));
                        iPalletPickingConfirmView.scanSerialDetailAll(body);
                    }

                    @Override
                    protected void onCodeError(ResponseBaseBean t) {
                        super.onCodeError(t);
                        Log.d(TAG, "调用WMSRF_PK_CheckSerialNo接口（失败）：" + iPalletPickingConfirmView.getTime());
                        iPalletPickingConfirmView.initView();
                        iPalletPickingConfirmView.playErrorSoundPool();
                    }

                    @Override
                    public void onError(Throwable e) {
                        super.onError(e);
                        Log.d(TAG, "调用WMSRF_PK_CheckSerialNo接口（失败）：" + iPalletPickingConfirmView.getTime());
                        iPalletPickingConfirmView.initView();
                        iPalletPickingConfirmView.playErrorSoundPool();
                    }
                });
    }

    public void getWMSRF_PK_GetInvBySerialNo(final SerialDetailRequest item) {
        Log.d(TAG, "调用WMSRF_PK_GetInvBySerialNo接口（调用接口）：" + iPalletPickingConfirmView.getTime());
        String currentSerialNumber = iPalletPickingConfirmView.getSerialNumber();
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("qrCode", currentSerialNumber);//二维码
        jsonObject.put("soNo", item.getSoNo());
        jsonObject.put("locCode", item.getLocCode());
        jsonObject.put("serailNo", Utils.getSerialNum(currentSerialNumber));
        jsonObject.put("skuCode", item.getSkuCode());
        jsonObject.put("traceId", item.getTraceId());
        jsonObject.put("allocId", item.getAllocId());
        jsonObject.put("logisticNo", iPalletPickingConfirmView.getLogisticNo());
        jsonObject.put("trayCode", iPalletPickingConfirmView.getTrayCode());
        jsonObject.put("waveNo", iPalletPickingConfirmView.getWaveNo());
        jsonObject.put("isTraying", "Y");
        jsonObject.put("ownerCode", item.getOwnerCode());

        Log.d(TAG, "调用WMSRF_PK_GetInvBySerialNo接口（入参处理包含工单转换）：" + iPalletPickingConfirmView.getTime());
        HttpRequest.postString(ApiServer.WMSRF_PK_ScanSerialNoAutoConfirm, jsonObject)
                .subscribe(new BaseObserver<String>(iPalletPickingConfirmView) {

                    @Override
                    protected void onSucceesBaseBean(String body) {
                        iPalletPickingConfirmView.showMsg(R.string.PickSucceeded);
                        Log.d(TAG,"调用WMSRF_PK_ScanSerialNoAutoConfirm接口（成功）："+iPalletPickingConfirmView.getTime());
                        item.setLocCode(JSON.parseObject(body).getString("locCode"));
                        item.setDef4(JSON.parseObject(body).getString("def4"));
                        item.setDef5(JSON.parseObject(body).getString("def5"));
                        iPalletPickingConfirmView.setViewData(item);
                        iPalletPickingConfirmView.setCounts(item);
                        iPalletPickingConfirmView.setPallets(JSON.parseObject(body).getString("qtypkPl"));
                        iPalletPickingConfirmView.requestFocus();
                        try {
                            iPalletPickingConfirmView.print(JSON.parseObject(body).getString("printObject"));
                        } catch (Exception e) {
                            Log.e("打印报错", e.getMessage());
                        }
                    }

                    @Override
                    protected void onCodeError(ResponseBaseBean t) {
                        super.onCodeError(t);
                        Log.d(TAG, "调用WMSRF_PK_ScanSerialNoAutoConfirm接口（失败）：" + iPalletPickingConfirmView.getTime());
                        iPalletPickingConfirmView.initView();
                        iPalletPickingConfirmView.playErrorSoundPool();
                    }

                    @Override
                    public void onError(Throwable e) {
                        super.onError(e);
                        Log.d(TAG, "调用WMSRF_PK_ScanSerialNoAutoConfirm接口（失败）：" + iPalletPickingConfirmView.getTime());
                        iPalletPickingConfirmView.initView();
                        iPalletPickingConfirmView.playErrorSoundPool();
                    }
                });
    }

    public void getWMSRF_PK_UpdateSoSerial(final SerialDetailRequest item) {
        Log.d(TAG, "调用WMSRF_PK_UpdateSoSerial接口（调用接口）：" + iPalletPickingConfirmView.getTime());
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("soNo", item.getSoNo());
        jsonObject.put("serailNo", Utils.getSerialNum(iPalletPickingConfirmView.getSerialNumber()));
        jsonObject.put("skuCode", item.getSkuCode());
        jsonObject.put("allocId", item.getAllocId());
        jsonObject.put("logisticNo", iPalletPickingConfirmView.getLogisticNo());
        jsonObject.put("trayCode", iPalletPickingConfirmView.getTrayCode());
        jsonObject.put("isTraying", "Y");
        Log.d(TAG, "调用WMSRF_PK_UpdateSoSerial接口（入参处理包含工单转换）：" + iPalletPickingConfirmView.getTime());
        HttpRequest.postString(ApiServer.WMSRF_PK_UpdateSoSerial, jsonObject)
                .subscribe(new BaseObserver<String>(iPalletPickingConfirmView) {

                    @Override
                    protected void onSucceesBaseBean(String body) {
                        Log.d(TAG,"调用WMSRF_PK_UpdateSoSerial接口（成功）："+iPalletPickingConfirmView.getTime());
                        iPalletPickingConfirmView.showMsg(R.string.PickSucceeded);
                        iPalletPickingConfirmView.setViewData(item);
                        iPalletPickingConfirmView.setCounts(item);
                        iPalletPickingConfirmView.requestFocus();
                        try {
                            iPalletPickingConfirmView.print(JSON.parseObject(body).getString("printObject"));
                        } catch (Exception e) {
                            Log.e("打印报错",e.getMessage());
                        }
                    }

                    @Override
                    protected void onCodeError(ResponseBaseBean t) {
                        super.onCodeError(t);
                        Log.d(TAG,"调用WMSRF_PK_UpdateSoSerial接口（失败）："+iPalletPickingConfirmView.getTime());
                        iPalletPickingConfirmView.initView();
                        iPalletPickingConfirmView.playErrorSoundPool();
                    }

                    @Override
                    public void onError(Throwable e) {
                        super.onError(e);
                        Log.d(TAG,"调用WMSRF_PK_UpdateSoSerial接口（失败）："+iPalletPickingConfirmView.getTime());
                        iPalletPickingConfirmView.initView();
                        iPalletPickingConfirmView.playErrorSoundPool();
                    }
                });
    }

    public void getRfSavePickLog(String soNo, String skuCode) {
        String currentSerialNumber = iPalletPickingConfirmView.getSerialNumber();
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("qrCode", currentSerialNumber);//二维码
        jsonObject.put("soNo", soNo);
        jsonObject.put("serailNo", Utils.getSerialNum(currentSerialNumber));
        jsonObject.put("skuCode", skuCode);
        jsonObject.put("lotAtt05", Utils.getModelNo(currentSerialNumber));

        HttpRequest.postString(ApiServer.RfSavePickLog, jsonObject)
                .subscribe(new BaseObserver<String>(iPalletPickingConfirmView) {

                    @Override
                    protected void onSucceesBaseBean(String body) {
                    }

                    @Override
                    protected void onCodeError(ResponseBaseBean t) {
                        super.onCodeError(t);
                        iPalletPickingConfirmView.initView();
                        iPalletPickingConfirmView.playErrorSoundPool();
                    }

                    @Override
                    public void onError(Throwable e) {
                        super.onError(e);
                        iPalletPickingConfirmView.initView();
                        iPalletPickingConfirmView.playErrorSoundPool();
                    }
                });
    }

    //确认方法
    public void getWMSRF_PK_SavePick_new(final boolean isConfirm) {

        if(isConfirm && iPalletPickingConfirmView.getSerialDetail() == null){
            iPalletPickingConfirmView.showMsg(R.string.SelectItemsToPick);
            return;
        }

        if(isConfirm && TextUtils.isEmpty(iPalletPickingConfirmView.getNumberShort()) &&
                "N".equals(iPalletPickingConfirmView.getSerialDetail().getIsSerial())){
            iPalletPickingConfirmView.showMsg(R.string.EnterPickingQuantity);
            return;
        }

        try {
            if(isConfirm && Double.parseDouble(iPalletPickingConfirmView.getNumberShort()) >
                    Double.parseDouble(iPalletPickingConfirmView.getSerialDetail().getQtyUnpkEa())){
                iPalletPickingConfirmView.showMsg(R.string.PickingQuantityExceedsStock);
                return;
            }
        }catch (Exception e){
            iPalletPickingConfirmView.showMsg(R.string.PickingQuantityInputException);
            return;
        }

        JSONObject jsonObject = new JSONObject();
        jsonObject.put("logisticNo", iPalletPickingConfirmView.getLogisticNo());
        if (isConfirm) {//确定--取序列号里面的出库单号
            jsonObject.put("soNo", iPalletPickingConfirmView.getSerialDetail().getSoNo());
        } else {//结单--取上一个页面给的出库单号
            jsonObject.put("soNo", iPalletPickingConfirmView.getSoNo());
        }
        if (isConfirm && "N".equals(iPalletPickingConfirmView.getSerialDetail().getIsSerial())) {
            jsonObject.put("soNo", iPalletPickingConfirmView.getSoNo());
            jsonObject.put("allocId", iPalletPickingConfirmView.getSerialDetail().getAllocId());
            jsonObject.put("skuCode", iPalletPickingConfirmView.getSerialDetail().getSkuCode());
            jsonObject.put("qty", iPalletPickingConfirmView.getNumberShort());
            jsonObject.put("modelNo", Utils.getModelNo(iPalletPickingConfirmView.getSerialNumber()));
        }

        jsonObject.put("logisticNo", iPalletPickingConfirmView.getLogisticNo());
        jsonObject.put("waveNo", iPalletPickingConfirmView.getWaveNo());
        jsonObject.put("trayCode", iPalletPickingConfirmView.getTrayCode());
        jsonObject.put("isTraying", "Y");

        HttpRequest.postString(ApiServer.WMSRF_PK_SavePick_new, jsonObject)
                .subscribe(new BaseObserver<String>(iPalletPickingConfirmView) {

                    @Override
                    protected void onSucceesBaseBean(String body) {
                        if (isConfirm) {
                            iPalletPickingConfirmView.setCounts(iPalletPickingConfirmView.getSerialDetail());
                            iPalletPickingConfirmView.setPallets(JSON.parseObject(body).getString("qtypkPl"));
                            iPalletPickingConfirmView.initView();
                            try {
                                iPalletPickingConfirmView.printNotSerial(JSON.parseObject(body).getString("printObject"));
                            } catch (Exception e) {
                                Log.e("打印报错", e.getMessage());
                            }
                        } else {
                            iPalletPickingConfirmView.numberPickingSuccessfully();
                        }
                    }

                    @Override
                    protected void onCodeError(ResponseBaseBean t) {
                        super.onCodeError(t);
                        if (isConfirm) {
                            iPalletPickingConfirmView.initView();
                            iPalletPickingConfirmView.playErrorSoundPool();
                        }
                    }

                    @Override
                    public void onError(Throwable e) {
                        super.onError(e);
                        if (isConfirm) {
                            iPalletPickingConfirmView.initView();
                            iPalletPickingConfirmView.playErrorSoundPool();
                        }
                    }
                });
    }

    //校验托盘码是不是存在方法
    public void checkTrayCode() {
        String trayCode = iPalletPickingConfirmView.getTrayCode();
        if (TextUtils.isEmpty(trayCode)) {
            iPalletPickingConfirmView.showMsg(R.string.ScanOrEnterTrayCode);
            return;
        }

        JSONObject jsonObject = new JSONObject();
        jsonObject.put("logisticNo", iPalletPickingConfirmView.getLogisticNo());//装载号
        jsonObject.put("trayCode", iPalletPickingConfirmView.getTrayCode());//托盘码
        HttpRequest.postString(ApiServer.WMSRF_TL_CheckTrayCode, jsonObject)
                .subscribe(new BaseObserver<String>(iPalletPickingConfirmView) {

                    @Override
                    protected void onSucceesBaseBean(String body) {
                        iPalletPickingConfirmView.focus(false);
                    }

                    @Override
                    protected void onCodeError(ResponseBaseBean t) {
                        super.onCodeError(t);
                        iPalletPickingConfirmView.focus(true);
                        iPalletPickingConfirmView.initView();
                        iPalletPickingConfirmView.playErrorSoundPool();
                    }

                    @Override
                    public void onError(Throwable e) {
                        super.onError(e);
                        iPalletPickingConfirmView.focus(true);
                        iPalletPickingConfirmView.initView();
                        iPalletPickingConfirmView.playErrorSoundPool();
                    }
                });
    }

    /**
     * 托盘绑定
     */
    public void trayBinding() {
        JSONObject jsonObject = new JSONObject();

        HttpRequest.postString(ApiServer.WMSRF_TrayBinding, jsonObject)
                .subscribe(new BaseObserver<String>(iPalletPickingConfirmView) {

                    @Override
                    protected void onSucceesBaseBean(String body) {
                        JSONObject object = JSON.parseObject(body);

                        iPalletPickingConfirmView.setTrayCode(object.getString("traceId"));
                        // 清除扫的序列号信息
                        iPalletPickingConfirmView.clearScanInfo();
                    }

                    @Override
                    protected void onCodeError(ResponseBaseBean t) {
                        super.onCodeError(t);
                        ;
                        iPalletPickingConfirmView.playErrorSoundPool();
                    }

                    @Override
                    public void onError(Throwable e) {
                        super.onError(e);
                        iPalletPickingConfirmView.playErrorSoundPool();
                    }
                });
    }

    public void queryDetailStock(String trayCode) {
        String logisticNo = iPalletPickingConfirmView.getLogisticNo();
        if (TextUtils.isEmpty(trayCode)) {
            iPalletPickingConfirmView.showMsg("托盘码为空！");
            return;
        }

        JSONObject jsonObject = new JSONObject();
        jsonObject.put("trayCode", trayCode);
        HttpRequest.postString(ApiServer.WMSRF_DC_queryDetailStock, jsonObject)
                .subscribe(new BaseObserver<String>(iPalletPickingConfirmView) {

                    @Override
                    protected void onSucceesBaseBean(String body) {
                        JSONObject object = JSON.parseObject(body);
                        String qtyAll = String.valueOf(object.getDouble("qtyAll"));
                        stockLabelPrint(logisticNo, trayCode, qtyAll);
                    }

                    @Override
                    public void onError(Throwable e) {
                        super.onError(e);
                    }

                    @Override
                    protected void onCodeError(ResponseBaseBean t) {
                        super.onCodeError(t);
                    }
                });
    }

    public void stockLabelPrint(String logisticNo, String trayCode, String qtyAll) {
        if (TextUtils.isEmpty(qtyAll)) {
            iPalletPickingConfirmView.showMsg("包装件数为空！");
            return;
        }

        JSONObject jsonObject = new JSONObject();
        jsonObject.put("logisticNo", logisticNo);
        jsonObject.put("trayCode", trayCode);
        jsonObject.put("qtyAll", qtyAll);
        HttpRequest.postString(ApiServer.WMSRF_DC_StockLabelPrint, jsonObject).subscribe(new BaseObserver<String>(iPalletPickingConfirmView) {

            @Override
            protected void onSucceesBaseBean(String body) {
                List<StockLabelPrintEntity.DetailListBean> detailListBeans = JSONArray.parseArray(JSON.parseObject(body).getString("detailList"), StockLabelPrintEntity.DetailListBean.class);
                if (null == detailListBeans || detailListBeans.size() == 0) {
                    iPalletPickingConfirmView.showMsg("打印数据为空，请检查！");
                    return;
                }
                for (StockLabelPrintEntity.DetailListBean item : detailListBeans) {
                    iPalletPickingConfirmView.printStockLabel(item);
                }
            }
        });
    }
}
