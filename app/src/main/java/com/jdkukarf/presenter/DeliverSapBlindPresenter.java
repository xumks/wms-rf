package com.jdkukarf.presenter;

import android.text.TextUtils;

import com.alibaba.fastjson.JSON;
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
import com.jdkukarf.view.IDeliverSapBlindView;
import com.lzy.okgo.model.HttpParams;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Created by Jimmy on 2019/3/28.
 */

public class DeliverSapBlindPresenter extends BasePresenter {

    private IDeliverSapBlindView iDeliverSapBlindView;

    public DeliverSapBlindPresenter(IDeliverSapBlindView iDeliverBlindView) {
        this.iDeliverSapBlindView = iDeliverBlindView;
    }

    public void getRfCreateBlindShips() {

        if(TextUtils.isEmpty(iDeliverSapBlindView.getSoType())){
            iDeliverSapBlindView.showMsg(R.string.UpperCamelCase);
            iDeliverSapBlindView.playErrorSoundPool();
            return;
        }
        if(TextUtils.isEmpty(iDeliverSapBlindView.getSubOrderType())){
            iDeliverSapBlindView.showMsg(R.string.SelectChildOrderTypeFirst);
            iDeliverSapBlindView.playErrorSoundPool();
            return;
        }

//        if("AO".equals(iDeliverSapBlindView.getSoType() ) && TextUtils.isEmpty(iDeliverSapBlindView.getDef1())){
//            iDeliverSapBlindView.showMsg(R.string.OutboundTransferMustSelectDestinationWarehouse);
//            iDeliverSapBlindView.playErrorSoundPool();
//            return;
//        }
//
//        if("AO".equals(iDeliverSapBlindView.getSoType() ) && TextUtils.isEmpty(iDeliverSapBlindView.getDefCombobox1())){
//            iDeliverSapBlindView.showMsg(R.string.OutboundTransferMustSelectDocumentType);
//            iDeliverSapBlindView.playErrorSoundPool();
//            return;
//        }
//
//        if("OO".equals(iDeliverSapBlindView.getSoType() ) && TextUtils.isEmpty(iDeliverSapBlindView.getDefCombobox2())){
//            iDeliverSapBlindView.showMsg("调拨出库必须选择经手部门");
//            iDeliverSapBlindView.playErrorSoundPool();
//            return;
//        }
//
//        if("OO".equals(iDeliverSapBlindView.getSoType() ) && TextUtils.isEmpty(iDeliverSapBlindView.getDefCombobox1())){
//            iDeliverSapBlindView.showMsg(R.string.OutboundTransferMustSelectDocumentType);
//            iDeliverSapBlindView.playErrorSoundPool();
//            return;
//        }

//        if ("OO".equals(iDeliverSapBlindView.getSoType())){
//
////            if(TextUtils.isEmpty(iDeliverSapBlindView.getMoveOutWhCode())){
////                iDeliverSapBlindView.showMsg("请选择调出仓库");
////            }
//
//            if(TextUtils.isEmpty(iDeliverSapBlindView.getMoveInWhCode())){
//                iDeliverSapBlindView.showMsg(R.string.PleaseSelectTheReceivingWarehouse);
//                return;
//            }
//        }

        //库间调拨
        if ("AO_TRAN_SAP".equals(iDeliverSapBlindView.getSubOrderType())){
            if(TextUtils.isEmpty(iDeliverSapBlindView.getMoveInWhCode())){
                iDeliverSapBlindView.showMsg(R.string.PleaseSelectTheReceivingWarehouse);
                return;
            }
        }

        //杂发
        if("OO".equals(iDeliverSapBlindView.getSoType()) && TextUtils.isEmpty(iDeliverSapBlindView.getCostCenter())){
            iDeliverSapBlindView.showMsg(R.string.SelectCostCenter);
            return;
        }

        //返工、报废
        if ("OO_FG_SAP".equals(iDeliverSapBlindView.getSubOrderType()) || "OO_BF_SAP".equals(iDeliverSapBlindView.getSubOrderType())){
            if (TextUtils.isEmpty(iDeliverSapBlindView.getMoveType())){
                iDeliverSapBlindView.showMsg(R.string.PleaseFillInMoveReason);
                return;
            }
        }

        JSONObject jsonObject = new JSONObject();
        jsonObject.put("soType", iDeliverSapBlindView.getSubOrderType()); //订单类型
        jsonObject.put("def3", ""); //调入货主
        jsonObject.put("def1", iDeliverSapBlindView.getMoveInWhCode()); //调入仓库
        jsonObject.put("vehicleNo", iDeliverSapBlindView.getVehicleNo()); //车牌号
        jsonObject.put("defCombobox1", iDeliverSapBlindView.getDefCombobox1().split("/")[0]); //单据类型
        jsonObject.put("defCombobox2", iDeliverSapBlindView.getDefCombobox2().split("/")[0]); //经手部门
        jsonObject.put("defCombobox3", iDeliverSapBlindView.getDefCombobox3().split("/")[0]); //项目
        jsonObject.put("subOrderType",iDeliverSapBlindView.getSubOrderType());
        jsonObject.put("costCenterCode",iDeliverSapBlindView.getCostCenter());
        jsonObject.put("mobileReason",iDeliverSapBlindView.getMoveType());
        jsonObject.put("transferredWh",iDeliverSapBlindView.getMoveOutWhCode());//  调出仓库

        // 如果是外贸仓，移动原因必填
        this.checkParamWhenIsWm(jsonObject);
//        iDeliverSapBlindView.startDeliverBlindDetail(jsonObject.toJSONString().trim());
    }

    /**
     * 如果是外贸仓，移动原因必填
     *checkParamWhenIsWm
     * @param params
     */
    private void checkParamWhenIsWm(JSONObject params) {

        HttpRequest.postString(ApiServer.checkParamWhenIsWm, params)
                .subscribe(new BaseObserver<String>(iDeliverSapBlindView) {
                    @Override
                    protected void onSucceesBaseBean(String body) {
                        iDeliverSapBlindView.startDeliverBlindDetail(params.toJSONString().trim());
                    }

                    @Override
                    protected void onCodeError(ResponseBaseBean t) {
                        super.onCodeError(t);
                        iDeliverSapBlindView.playErrorSoundPool();
                    }

                    @Override
                    public void onError(Throwable e) {
                        super.onError(e);
                        iDeliverSapBlindView.playErrorSoundPool();
                    }
                });
    }


    public void getSysDicInfo(String cfgKey){

        HttpParams params = new HttpParams();
        params.put("cfgKey", cfgKey);

        List<String> soTypes = Arrays.asList("AO_KZZCK_SAP", "AO_DELIVERY", "AO_TRAN_SAP_NM", "AO_PREPOSE","AO_KJDDB");

        HttpRequest.getString(ApiServer.SYS_CODE_MATER_URL, params)
                .subscribe(new NormalObserver<String>(iDeliverSapBlindView) {

                    @Override
                    protected void onSuccees(String body) {

                        ArrayList<CodeMaster> codeMasterList = JSON.parseObject(body,new TypeReference<ArrayList<CodeMaster>>(){});

                        ArrayList<CodeMaster> newCodeMasterList = new ArrayList<>();

                        // 2021-12-31 yuxueqing  -------start
                        // 去除'跨组织调出'选项
                        // 去除物流前置计划3中订单类型  2022-04-12
                        // 去除跨基地调拨 2022-07-23 yuxueqing
                        if("SYS_WM_SO_TYPE".equals(cfgKey)){
                            for (int i = 0; i < codeMasterList.size(); i++) {
                                if(!TextUtils.isEmpty(codeMasterList.get(i).getCode()) && !soTypes.contains(codeMasterList.get(i).getCode())){
                                    newCodeMasterList.add(codeMasterList.get(i));
                                }
                            }
                        }else{
                            newCodeMasterList = codeMasterList;
                        }
                        // 去除'跨组织调出'选项     -------end

                        iDeliverSapBlindView.initSelectData(cfgKey, tranJsonToItemEntityList(newCodeMasterList));
                    }

                    @Override
                    protected void onCodeError(ResponseBaseBean t) {
                        super.onCodeError(t);
                        iDeliverSapBlindView.playErrorSoundPool();
                    }
                });

    }

    public ArrayList<ItemEntity> filterItemEntityList(ArrayList<ItemEntity> origItemEntityList, String prefix){

        if (!TextUtils.isEmpty(prefix) && origItemEntityList.size() > 0){

            ArrayList<ItemEntity> filterItemEntityList = new ArrayList<>();

            for (ItemEntity codeMaster: origItemEntityList) {

                if (codeMaster.getCode().indexOf(prefix) != -1){
                    filterItemEntityList.add(codeMaster);
                }

            }

            return filterItemEntityList;
        }else
            return origItemEntityList;

    }

    private ArrayList<ItemEntity> tranJsonToItemEntityList(ArrayList<CodeMaster> codeMasterList){

        ArrayList<ItemEntity> itemEntityList = new ArrayList<>();

        if (codeMasterList.size() > 0){

            for (CodeMaster codeMaster: codeMasterList) {
                itemEntityList.add(new ItemEntity(codeMaster.getName(), codeMaster.getCode()));
            }
        }

        return itemEntityList;

    }

    // 调入基地 下拉框
    public void getBaseSelectBox() {
        HttpParams params = new HttpParams();

        HttpRequest.getString(ApiServer.RF_GET_BASE, params)
                .subscribe(new NormalObserver<String>(iDeliverSapBlindView) {

                    @Override
                    protected void onSuccees(String body) {
                        if (TextUtils.isEmpty(body)) {
                            iDeliverSapBlindView.showMsg(R.string.FailedToRetrieveBaseData);
                            return;
                        }

                        JSONObject bodyJsonObject = JSON.parseObject(body);
                        Boolean isSuccess = bodyJsonObject.getBoolean("isSuccess");
                        if (!isSuccess) {
                            iDeliverSapBlindView.showMsg(R.string.FailedToRetrieveBaseData);
                            return;
                        }

                        ArrayList<EsCompany> baseList = JSON.parseObject(bodyJsonObject.getString("message"), new TypeReference<ArrayList<EsCompany>>() {
                        });

                        // 下拉框赋值
                        iDeliverSapBlindView.initBaseSelectData(baseList);

                        // 基地下拉框设置默认值
                        iDeliverSapBlindView.setDefaultBase();
                    }

                    @Override
                    protected void onCodeError(ResponseBaseBean t) {
                        super.onCodeError(t);
                        iDeliverSapBlindView.playErrorSoundPool();
                    }
                });
    }

    // 调入仓库 下拉框
    public void getWhSelectBox() {
        HttpParams params = new HttpParams();
        params.put("cfgKey", "SAP_WM_WH_DIC");

        HttpRequest.getString(ApiServer.SYS_CODE_MATER_URL, params)
                .subscribe(new NormalObserver<String>(iDeliverSapBlindView) {

                    @Override
                    protected void onSuccees(String body) {
                        if (TextUtils.isEmpty(body)) {
                            iDeliverSapBlindView.showMsg(R.string.FailedToRetrieveWarehouseData);
                            return;
                        }
                        ArrayList<CodeMaster> codeMasterList = JSON.parseObject(body, new TypeReference<ArrayList<CodeMaster>>() {
                        });

                        // 下拉框赋值
//                        iDeliverSapBlindView.initWhSelectData(tranJsonToItemEntityList(codeMasterList));
                    }

                    @Override
                    protected void onCodeError(ResponseBaseBean t) {
                        super.onCodeError(t);
                        iDeliverSapBlindView.playErrorSoundPool();
                    }
                });
    }
}
