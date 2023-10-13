package com.jdkukarf.presenter;

import android.content.Context;
import android.view.View;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.TypeReference;
import com.jdkukarf.R;
import com.jdkukarf.global.Constants;
import com.jdkukarf.model.api.ApiServer;
import com.jdkukarf.model.entity.CodeMaster;
import com.jdkukarf.model.entity.DataEntity;
import com.jdkukarf.model.entity.GetQcQualityControlTreeParentIdEntity;
import com.jdkukarf.model.entity.ItemEntity;
import com.jdkukarf.model.entity.QcScanSerialNumberEntity;
import com.jdkukarf.model.entity.UserWareHousesEntity;
import com.jdkukarf.model.util.Utils;
import com.jdkukarf.model.util.okgohttp.BaseObserver;
import com.jdkukarf.model.util.okgohttp.HttpRequest;
import com.jdkukarf.model.util.okgohttp.NormalObserver;
import com.jdkukarf.model.util.okgohttp.ResponseBaseBean;
import com.jdkukarf.view.IQcQualityTestingView;
import com.lzy.okgo.model.HttpParams;

import java.util.ArrayList;
import java.util.List;

public class QcQualityTestingPresenter extends BasePresenter {
    private IQcQualityTestingView iQcQualityTestingView;

    public QcQualityTestingPresenter(IQcQualityTestingView iQcQualityTestingView) {
        this.iQcQualityTestingView = iQcQualityTestingView;
    }

    /**
     * 获取发生仓库
     *
     * @param context
     */
    public void getWarehouse(Context context) {
        List<ItemEntity> itemEntities = new ArrayList<ItemEntity>();

        DataEntity dataEntity = JSON.parseObject(Utils.getStringValue(context, Constants.USER), DataEntity.class);
        for (UserWareHousesEntity item : dataEntity.getUserWareHouses()) {
            itemEntities.add(new ItemEntity(item.getWareHouseName(), item.getWareHouseCode()));
        }

        iQcQualityTestingView.showListSelectDialog(itemEntities, iQcQualityTestingView.getMsg(R.string.WarehouseIncidentOccurred));
    }

    /**
     * 扫描序列号
     */
    public void rfQcScanSerialNumber() {
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("happenWarehouse", iQcQualityTestingView.getWareHouse());//发生仓库
        jsonObject.put("serialNumber", iQcQualityTestingView.getSerialNumber());//序列号

        HttpRequest.postString(ApiServer.rfQcScanSerialNumber, jsonObject)
                .subscribe(new BaseObserver<String>(iQcQualityTestingView) {

                    @Override
                    protected void onSucceesBaseBean(String body) {
                        QcScanSerialNumberEntity entity = JSONObject.parseObject(body, QcScanSerialNumberEntity.class);
                        iQcQualityTestingView.addSerialNumber(entity);
                    }

                });
    }

    /**
     * 获取质检类型
     */
    public void getQualityTestingType() {
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("qualityControlTreeParentId", "1");

        List<ItemEntity> itemEntities = new ArrayList<ItemEntity>();
        HttpRequest.postString(ApiServer.getQcQualityControlTreeParentId, jsonObject)
                .subscribe(new NormalObserver<String>(iQcQualityTestingView) {
                    @Override
                    protected void onSuccees(String result) {
                        List<GetQcQualityControlTreeParentIdEntity> datas = JSONObject.parseArray(result, GetQcQualityControlTreeParentIdEntity.class);
                        for (int pos = 0; pos < datas.size(); pos++) {
                            GetQcQualityControlTreeParentIdEntity data = datas.get(pos);
                            itemEntities.add(new ItemEntity(data.getQualityControlTreeId() + "", data.getQualityControlTreeName(), data.getCoding()));
                        }
                        iQcQualityTestingView.showListSelectDialog(itemEntities, iQcQualityTestingView.getMsg(R.string.QualityInspectionType));
                    }

                    @Override
                    public void onError(Throwable e) {
                        super.onError(e);
                    }
                });
    }

    /**
     * 获取缺陷代码、质检细则
     */
    public void getQcQualityControlTreeParentId() {

        JSONObject jsonObject = new JSONObject();
        jsonObject.put("coding", iQcQualityTestingView.getQualityControlTreeId());//缺陷编码

        HttpRequest.postString(ApiServer.getQualityControlTreeId, jsonObject)
                .subscribe(new NormalObserver<String>(iQcQualityTestingView) {

                    @Override
                    protected void onSuccees(String body) {
                        List<GetQcQualityControlTreeParentIdEntity> getQcQualityControlTreeParentIdEntitys = JSON.parseArray(body, GetQcQualityControlTreeParentIdEntity.class);

                        if (getQcQualityControlTreeParentIdEntitys.size() == 1) {
                            iQcQualityTestingView.setWrongCodeEnable(false, getQcQualityControlTreeParentIdEntitys.get(0));
                        } else if (getQcQualityControlTreeParentIdEntitys.size() > 1) {
                            iQcQualityTestingView.gotoSelectWrongCode();
                        }
                    }

                    @Override
                    protected void onCodeError(ResponseBaseBean t) {
                        super.onCodeError(t);
                    }
                });

    }

    /**
     * 获取质检结果、不良责任方
     */
    public void getCodeMaster(String key) {
        HttpParams params = new HttpParams();
        params.put("cfgKey", key);

        HttpRequest.getString(ApiServer.SYS_CODE_MATER_URL, params)
                .subscribe(new NormalObserver<String>(iQcQualityTestingView) {

                    @Override
                    protected void onSuccees(String body) {
                        List<ItemEntity> itemEntities = new ArrayList<ItemEntity>();

                        List<CodeMaster> codeMasterList = JSON.parseArray(body, CodeMaster.class);

                        for (CodeMaster item : codeMasterList) {
                            itemEntities.add(new ItemEntity(item.getName(), item.getCode()));
                        }

                        switch (key) {
                            case "QC_RESULT"://质检结果
                                iQcQualityTestingView.showListSelectDialog(itemEntities, iQcQualityTestingView.getMsg(R.string.QualityInspectionResult));
                                break;
                            case "RESPONSIBLE"://不良责任方
                                iQcQualityTestingView.showListSelectDialog(itemEntities, iQcQualityTestingView.getMsg(R.string.DefectiveParty));
                                break;

                        }
                    }

                    @Override
                    protected void onCodeError(ResponseBaseBean t) {
                        super.onCodeError(t);
                    }
                });
    }

    public void rfQcInspectionConfirm() {
        if (null == iQcQualityTestingView.getRequest()) {
            return;
        }
        HttpRequest.postString(ApiServer.rfQcInspectionConfirm, JSON.parseObject(JSON.toJSONString(iQcQualityTestingView.getRequest())))
                .subscribe(new BaseObserver<String>(iQcQualityTestingView) {

                    @Override
                    protected void onSucceesBaseBean(String body) {
                        iQcQualityTestingView.cleanDatas();
                        iQcQualityTestingView.showMsg(R.string.OperationSuccessful);
                    }

                });
    }
}
