package com.jdkukarf.presenter;

import android.text.TextUtils;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.TypeReference;
import com.jdkukarf.R;
import com.jdkukarf.model.api.ApiServer;
import com.jdkukarf.model.entity.CodeMaster;
import com.jdkukarf.model.entity.EsCompany;
import com.jdkukarf.model.entity.ItemEntity;
import com.jdkukarf.model.entity.SerialDetailNewEntity;
import com.jdkukarf.model.util.ResultUtils;
import com.jdkukarf.model.util.okgohttp.BaseObserver;
import com.jdkukarf.model.util.okgohttp.HttpRequest;
import com.jdkukarf.model.util.okgohttp.NormalObserver;
import com.jdkukarf.model.util.okgohttp.ResponseBaseBean;
import com.jdkukarf.view.ITransferLoadConfirmView;
import com.lzy.okgo.model.HttpParams;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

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

    // 调入基地 下拉框
    public void getBaseSelectBox() {
        HttpParams params = new HttpParams();

        HttpRequest.getString(ApiServer.RF_GET_BASE, params)
                .subscribe(new NormalObserver<String>(iTransferLoadConfirmView) {

                    @Override
                    protected void onSuccees(String body) {
                        if (TextUtils.isEmpty(body)) {
                            iTransferLoadConfirmView.showMsg(R.string.FailedToRetrieveBaseData);
                            return;
                        }

                        JSONObject bodyJsonObject = JSON.parseObject(body);
                        Boolean isSuccess = bodyJsonObject.getBoolean("isSuccess");
                        if (!isSuccess) {
                            iTransferLoadConfirmView.showMsg(R.string.FailedToRetrieveBaseData);
                            return;
                        }

                        ArrayList<EsCompany> baseList = JSON.parseObject(bodyJsonObject.getString("message"), new TypeReference<ArrayList<EsCompany>>() {
                        });

                        // 下拉框赋值
                        iTransferLoadConfirmView.initBaseSelectData(baseList);

                        // 基地下拉框设置默认值
                        iTransferLoadConfirmView.setDefaultBase();
                    }

                    @Override
                    protected void onCodeError(ResponseBaseBean t) {
                        super.onCodeError(t);
                        iTransferLoadConfirmView.playErrorSoundPool();
                    }
                });
    }

    // 调入仓库 下拉框
    public void getWhSelectBox() {
        HttpParams params = new HttpParams();
        params.put("cfgKey", "SAP_WM_WH_DIC");

        HttpRequest.getString(ApiServer.SYS_CODE_MATER_URL, params)
                .subscribe(new NormalObserver<String>(iTransferLoadConfirmView) {

                    @Override
                    protected void onSuccees(String body) {
                        if (TextUtils.isEmpty(body)) {
                            iTransferLoadConfirmView.showMsg(R.string.FailedToRetrieveWarehouseData);
                            return;
                        }
                        ArrayList<CodeMaster> codeMasterList = JSON.parseObject(body, new TypeReference<ArrayList<CodeMaster>>() {
                        });

                        // 下拉框赋值
                        iTransferLoadConfirmView.initWhSelectData(tranJsonToItemEntityList(codeMasterList));
                    }

                    @Override
                    protected void onCodeError(ResponseBaseBean t) {
                        super.onCodeError(t);
                        iTransferLoadConfirmView.playErrorSoundPool();
                    }
                });
    }

    private ArrayList<ItemEntity> tranJsonToItemEntityList(ArrayList<CodeMaster> codeMasterList) {
        ArrayList<ItemEntity> itemEntityList = new ArrayList<>();
        if (codeMasterList != null && codeMasterList.size() > 0) {
            for (CodeMaster codeMaster : codeMasterList) {
                itemEntityList.add(new ItemEntity(codeMaster.getName(), codeMaster.getCode()));
            }
        }

        return itemEntityList;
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
        Integer qty = iTransferLoadConfirmView.getQty();//数量
        String trayNo = iTransferLoadConfirmView.getTrayNo();//托盘码
        String baseId = iTransferLoadConfirmView.getBaseId();//基地
        String whId = iTransferLoadConfirmView.getWhId();//仓库

        jsonObject.put("qrCode", serialNumber);
        jsonObject.put("ldNo", ldNo);
        jsonObject.put("logisticsNo", logisticsNo);
        jsonObject.put("qty", qty);
        jsonObject.put("addFlag", addFlag);
        jsonObject.put("trayNo", trayNo);
        jsonObject.put("baseId", baseId);
        jsonObject.put("whId", whId);

        Boolean finalAddFlag = addFlag;
        HttpRequest.postString(ApiServer.transferLoadCheckSerial, jsonObject)
                .subscribe(new BaseObserver<String>(iTransferLoadConfirmView) {
                    @Override
                    protected void onSucceesBaseBean(String body) {
                        iTransferLoadConfirmView.requestFocus();

                        String resultData = ResultUtils.getResultData(body);

                        List<JSONObject> list = JSON.parseObject(resultData, List.class);
                        for (JSONObject item : list) {
                            Boolean isSerial = item.getBoolean("isSerial");

                            SerialDetailNewEntity serialDetailEntity = JSON.parseObject(item.getString("saveDataResult"), SerialDetailNewEntity.class);
                            serialDetailEntity.setSerial(isSerial);
                            // 如果是序列号管理直接向适配器中插入数据，否则等待‘确认’后再插入
                            if (isSerial) {
                                iTransferLoadConfirmView.addAdapterData(serialDetailEntity);
                            } else {// 非序列号管理产品，等待‘确认’后再插入
                                iTransferLoadConfirmView.addAdapterDataManual(serialDetailEntity, finalAddFlag);
                            }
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
    public void removeTransferLoadSerialByPk(SerialDetailNewEntity data, int position) {
        long jobId = data.getJobId();

        JSONObject jsonObject = new JSONObject();
        jsonObject.put("jobId", jobId);

        HttpRequest.postString(ApiServer.removeTransferLoadSerialByPk, jsonObject)
                .subscribe(new BaseObserver<String>(iTransferLoadConfirmView) {
                    @Override
                    protected void onSucceesBaseBean(String body) {
                        iTransferLoadConfirmView.requestFocus();
                        iTransferLoadConfirmView.showMsg(R.string.TheSerialNumberHasBeenSuccessfullyRemoved);
                        iTransferLoadConfirmView.removeAdaptData(position);

                        String traceId = data.getTraceId();

                        iTransferLoadConfirmView.removeTrayAdaptDataByIds(traceId,false);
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

    /**
     * 确认装车
     */
    public void confirmLd() {
        JSONObject jsonObject = new JSONObject();
        String ldNo = iTransferLoadConfirmView.getLdNo();//调出装车单号
        jsonObject.put("ldNo", ldNo);

        HttpRequest.postString(ApiServer.confirmTransferLd, jsonObject)
                .subscribe(new BaseObserver<String>(iTransferLoadConfirmView) {
                    @Override
                    protected void onSucceesBaseBean(String body) {
                        iTransferLoadConfirmView.toLastPage();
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

    /**
     * 删除托盘信息
     *
     * @param data
     * @param position
     * @author yuxueqing
     * @date 2022-04-05
     */
    public void removeTrayInfoSerialByTrayNo(SerialDetailNewEntity data, int position) {
        String ldNo = iTransferLoadConfirmView.getLdNo();//调出装车单号
        String trayNo = data.getTraceId();
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("trayNo", trayNo);
        jsonObject.put("ldNo", ldNo);

        HttpRequest.postString(ApiServer.removeTransferLoadSerialByTrayNo, jsonObject)
                .subscribe(new BaseObserver<String>(iTransferLoadConfirmView) {
                    @Override
                    protected void onSucceesBaseBean(String body) {
                        iTransferLoadConfirmView.showMsg(R.string.TheSerialNumberHasBeenSuccessfullyRemoved);

                        iTransferLoadConfirmView.removeSkuAdaptData(data.getTraceId());
                        iTransferLoadConfirmView.removeTrayAdaptData(position);
                        iTransferLoadConfirmView.requestFocus();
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
