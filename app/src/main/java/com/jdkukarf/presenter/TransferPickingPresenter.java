package com.jdkukarf.presenter;

import android.text.TextUtils;
import android.util.Log;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.TypeReference;
import com.jdkukarf.R;
import com.jdkukarf.model.api.ApiServer;
import com.jdkukarf.model.entity.CodeMaster;
import com.jdkukarf.model.entity.EscoEntity;
import com.jdkukarf.model.entity.ItemEntity;
import com.jdkukarf.model.util.Utils;
import com.jdkukarf.model.util.okgohttp.BaseObserver;
import com.jdkukarf.model.util.okgohttp.HttpRequest;
import com.jdkukarf.model.util.okgohttp.NormalObserver;
import com.jdkukarf.model.util.okgohttp.ResponseBaseBean;
import com.jdkukarf.view.ITransfersPickingActivityView;
import com.lzy.okgo.model.HttpParams;

import java.util.ArrayList;

import static com.jdkukarf.ui.activity.workbench.picking.NumberPickingComfireActivity.TAG;

/**
 * Description: 调拨装车
 *
 * @author yuxueqing
 * @date 2022-02-16 16:25
 */
public class TransferPickingPresenter extends BasePresenter {

    private ITransfersPickingActivityView iTransfersPickingActivityView;

    public TransferPickingPresenter(ITransfersPickingActivityView iTransfersPickingActivityView) {
        this.iTransfersPickingActivityView = iTransfersPickingActivityView;
    }

    private ArrayList<ItemEntity> EscoJsonToItemEntityList(ArrayList<EscoEntity> codeMasterList) {
        ArrayList<ItemEntity> itemEntityList = new ArrayList<>();
        if (codeMasterList != null && codeMasterList.size() > 0) {
            for (EscoEntity codeMaster : codeMasterList) {
                itemEntityList.add(new ItemEntity(codeMaster.getOrgId(),codeMaster.getEscoCompanyName(), codeMaster.getEscoCompanyNo()));
            }
        }
        return itemEntityList;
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


    // 调入基地 下拉框
    public void getBaseSelectBox() {
        HttpParams params = new HttpParams();
        HttpRequest.getString(ApiServer.RF_GET_BASE, params)
                .subscribe(new NormalObserver<String>(iTransfersPickingActivityView) {
                    @Override
                    protected void onSuccees(String body) {
                        if (TextUtils.isEmpty(body)) {
                            iTransfersPickingActivityView.showMsg(R.string.FailedToRetrieveBaseData);
                            return;
                        }
                        JSONObject a = JSONObject.parseObject(body);
                        ArrayList<EscoEntity> codeMasterList = JSON.parseObject(a.getString("message"), new TypeReference<ArrayList<EscoEntity>>() {
                        });
                        // 下拉框赋值
                        iTransfersPickingActivityView.initBaseSelectData(EscoJsonToItemEntityList(codeMasterList));

                        // 基地下拉框设置默认值
                        iTransfersPickingActivityView.setDefaultBase();
                    }

                    @Override
                    protected void onCodeError(ResponseBaseBean t) {
                        super.onCodeError(t);
                        iTransfersPickingActivityView.playErrorSoundPool();
                    }
                });
    }

    // 调入仓库 下拉框
    public void getWhSelectBox() {
        HttpParams params = new HttpParams();
        params.put("cfgKey", "SAP_WM_WH_DIC");
        HttpRequest.getString(ApiServer.SYS_CODE_MATER_URL, params)
                .subscribe(new NormalObserver<String>(iTransfersPickingActivityView) {
                    @Override
                    protected void onSuccees(String body) {
                        if (TextUtils.isEmpty(body)) {
                            iTransfersPickingActivityView.showMsg(R.string.FailedToRetrieveWarehouseData);
                            return;
                        }
                        ArrayList<CodeMaster> codeMasterList = JSON.parseObject(body, new TypeReference<ArrayList<CodeMaster>>() {
                        });
                        // 下拉框赋值
                        iTransfersPickingActivityView.initWhSelectData(tranJsonToItemEntityList(codeMasterList));
                    }

                    @Override
                    protected void onCodeError(ResponseBaseBean t) {
                        super.onCodeError(t);
                        iTransfersPickingActivityView.playErrorSoundPool();
                    }
                });
    }

    public void getWMSRF_PK_RFTransferPk(String isScan,String orgId,String whId,String pickingNum) {
        String currentSerialNumber = iTransfersPickingActivityView.getSerialNumber();
        if (TextUtils.isEmpty(pickingNum)) {
            iTransfersPickingActivityView.showMsg(R.string.EnterPickingQuantity);
            iTransfersPickingActivityView.playErrorSoundPool();
            return;
        }
        if (TextUtils.isEmpty(orgId)) {
            iTransfersPickingActivityView.showMsg(R.string.SelectHomeBase);
            iTransfersPickingActivityView.playErrorSoundPool();
            return;
        }
        if (TextUtils.isEmpty(whId)) {
            iTransfersPickingActivityView.showMsg(R.string.SelectWarehouse);
            iTransfersPickingActivityView.playErrorSoundPool();
            return;
        }
        if (TextUtils.isEmpty(currentSerialNumber)) {
            iTransfersPickingActivityView.showMsg(R.string.PleaseScanOrEnterSerialNumber);
            iTransfersPickingActivityView.playErrorSoundPool();
            return;
        }
        // 拣货数不能为空，或小于等于0
        if (TextUtils.isEmpty(pickingNum) || Double.parseDouble(pickingNum) <= 0) {
            iTransfersPickingActivityView.showMsg(R.string.EnterValidPickingQuantity);
            iTransfersPickingActivityView.playErrorSoundPool();
            return;
        }

        String moveInWhCode = iTransfersPickingActivityView.getMoveInWhCode();//调入仓库编码
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("isScan", isScan);// 通过扫描or点确认按钮
        jsonObject.put("qrCode", currentSerialNumber);//二维码
        jsonObject.put("serialNo", Utils.getSerialNum(currentSerialNumber));
        boolean isEqual = TextUtils.equals(currentSerialNumber, Utils.getProductCode(currentSerialNumber));
        jsonObject.put("skuCode", isEqual ? "" : Utils.getProductCode(currentSerialNumber));
        jsonObject.put("moveInWhCode", moveInWhCode);
        jsonObject.put("moveInOrgId", orgId);
        jsonObject.put("moveInProjectId", whId);
        jsonObject.put("qty", Double.parseDouble(pickingNum));//拣货数量
        jsonObject.put("modelNo",Utils.getModelNo(currentSerialNumber));
//        jsonObject.put("allocWh", isEqual ? "" : Utils.getProductCode(currentSerialNumber));
        HttpRequest.postString(ApiServer.RFTransferpk, jsonObject)
                .subscribe(new BaseObserver<String>(iTransfersPickingActivityView) {

                    @Override
                    protected void onSucceesBaseBean(String body) {
                        iTransfersPickingActivityView.scanSerialNext(body);
                    }

                    @Override
                    protected void onCodeError(ResponseBaseBean t) {
                        super.onCodeError(t);
                        iTransfersPickingActivityView.initView();
                        iTransfersPickingActivityView.playErrorSoundPool();
                    }

                    @Override
                    public void onError(Throwable e) {
                        super.onError(e);
                        iTransfersPickingActivityView.initView();
                        iTransfersPickingActivityView.playErrorSoundPool();
                    }
                });
    }
}
