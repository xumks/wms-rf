package com.jdkukarf.presenter;

import android.text.TextUtils;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.TypeReference;
import com.jdkukarf.R;
import com.jdkukarf.model.api.ApiServer;
import com.jdkukarf.model.entity.AsnHeardResponseEntity;
import com.jdkukarf.model.entity.CodeMaster;
import com.jdkukarf.model.entity.ItemEntity;
import com.jdkukarf.model.entity.QueryAllotSoEntity;
import com.jdkukarf.model.util.okgohttp.BaseObserver;
import com.jdkukarf.model.util.okgohttp.HttpRequest;
import com.jdkukarf.model.util.okgohttp.NormalObserver;
import com.jdkukarf.model.util.okgohttp.ResponseBaseBean;
import com.jdkukarf.view.IMixedSapBlindNoSingleView;
import com.lzy.okgo.model.HttpParams;

import java.util.ArrayList;

/**
 * Created by Jimmy on 2019/1/17.
 */

public class MixedSapBlindNoSinglePresenter extends BasePresenter {

    private IMixedSapBlindNoSingleView iMixedSapBlindNoSingleView;

    public MixedSapBlindNoSinglePresenter(IMixedSapBlindNoSingleView iMixedBlindNoSingleView) {
        this.iMixedSapBlindNoSingleView = iMixedBlindNoSingleView;
    }

    public void getWMSRF_RC_QueryAllotSo() {

        if (TextUtils.isEmpty(iMixedSapBlindNoSingleView.getSoNo())) {
            iMixedSapBlindNoSingleView.showMsg(R.string.EnterTransferOutOrderNumber);
            return;
        }

        JSONObject jsonObject = new JSONObject();
        jsonObject.put("SoNo", iMixedSapBlindNoSingleView.getSoNo());// 调拨出库单号

        HttpRequest.postString(ApiServer.WMSRF_RC_QueryAllotSo, jsonObject)
                .subscribe(new BaseObserver<String>(iMixedSapBlindNoSingleView) {

                    @Override
                    protected void onSucceesBaseBean(String body) {
                        iMixedSapBlindNoSingleView.setWarehouseReceiptNoView(JSON.parseObject(body, QueryAllotSoEntity.class));
                    }
                });
    }

    public void getSaveAsnHeader() {

//        if(TextUtils.isEmpty(iMixedSapBlindNoSingleView.getOwnerCode())){
//            iMixedSapBlindNoSingleView.showMsg(R.string.ScanOrEnterOwnerCode);
//            return;
//        }

//        if(!TextUtils.isEmpty(iMixedSapBlindNoSingleView.getSoNo())){
//            if(TextUtils.isEmpty(iMixedSapBlindNoSingleView.getInOrganization())){
//                iMixedSapBlindNoSingleView.showMsg(R.string.EnterTransferInOrganization);
//                return;
//            }
//            if(TextUtils.isEmpty(iMixedSapBlindNoSingleView.getOutOrganization())){
//                iMixedSapBlindNoSingleView.showMsg(R.string.EnterTransferOutOrganization);
//                return;
//            }
//            if(TextUtils.isEmpty(iMixedSapBlindNoSingleView.getU9WhCode())){
//                iMixedSapBlindNoSingleView.showMsg(R.string.EnterTransferOutStorageLocation);
//                return;
//            }
//        }
//
//        if(TextUtils.isEmpty(iMixedSapBlindNoSingleView.getAsnType())){
//            iMixedSapBlindNoSingleView.showMsg(R.string.SelectReceiptTypeFirst);
//            return;
//        }else if("AI".equals(iMixedSapBlindNoSingleView.getAsnType())){
//            //调拨入库
//            if(TextUtils.isEmpty(iMixedSapBlindNoSingleView.getOwnerCode())){
//                iMixedSapBlindNoSingleView.showMsg(R.string.ScanOrEnterOwnerCode);
//                return;
//            }
//            if(TextUtils.isEmpty(iMixedSapBlindNoSingleView.getDef8())){
//                iMixedSapBlindNoSingleView.showMsg(R.string.ScanOrEnterDocumentType);
//                return;
//            }
//        }else if("OI".equals(iMixedSapBlindNoSingleView.getAsnType())){
//            //杂收
//            if(TextUtils.isEmpty(iMixedSapBlindNoSingleView.getDef8())){
//                iMixedSapBlindNoSingleView.showMsg(R.string.ScanOrEnterDocumentType);
//                return;
//            }
//            if(TextUtils.isEmpty(iMixedSapBlindNoSingleView.getDepartment())){
//                iMixedSapBlindNoSingleView.showMsg(R.string.ScanOrEnterHandlingDepartment);
//                return;
//            }
//            if(iMixedSapBlindNoSingleView.getDocumentType().getIsNeed() == 1){
//                if(TextUtils.isEmpty(iMixedSapBlindNoSingleView.getDef7())){
//                    iMixedSapBlindNoSingleView.showMsg(R.string.ScanOrEnterProjectCode);
//                    return;
//                }
//            }
//
//        }

        if (TextUtils.isEmpty(iMixedSapBlindNoSingleView.getAsnType())) {
            iMixedSapBlindNoSingleView.showMsg(R.string.SelectReceiptTypeFirst);
            return;
        }

        if (TextUtils.isEmpty(iMixedSapBlindNoSingleView.getOrderSubType())) {
            iMixedSapBlindNoSingleView.showMsg(R.string.SelectChildOrderTypeFirst);
            return;
        }

        if (TextUtils.isEmpty(iMixedSapBlindNoSingleView.getOwnerCode())) {
            iMixedSapBlindNoSingleView.showMsg(R.string.ScanOrEnterOwnerCode);
            return;
        }

        if (iMixedSapBlindNoSingleView.getOrderSubType() != null && iMixedSapBlindNoSingleView.getOrderSubType().contains("OI")) {
            if (TextUtils.isEmpty(iMixedSapBlindNoSingleView.getCostCenter())) {
                iMixedSapBlindNoSingleView.showMsg(R.string.SelectCostCenter);
                return;
            }

        }

        JSONObject jsonObject = new JSONObject();
        jsonObject.put("asnType", iMixedSapBlindNoSingleView.getOrderSubType());// 入库单类型
        jsonObject.put("ownerCode", iMixedSapBlindNoSingleView.getOwnerCode());// 货主编码
        jsonObject.put("department", iMixedSapBlindNoSingleView.getDepartment().split("/")[0]);// 经手部门
        jsonObject.put("def8", iMixedSapBlindNoSingleView.getDef8().split("/")[0]);// 单据类型编码
        jsonObject.put("def7", iMixedSapBlindNoSingleView.getDef7().split("/")[0]);// 项目编码
        jsonObject.put("AllotSoNo", iMixedSapBlindNoSingleView.getSoNo());// 调拨出库单号
        jsonObject.put("inOrganization", iMixedSapBlindNoSingleView.getInOrganization());// 调入组织
        jsonObject.put("outOrganization", iMixedSapBlindNoSingleView.getOutOrganization());// 调出组织
        jsonObject.put("u9WhCode", iMixedSapBlindNoSingleView.getU9WhCode());// 调出存储地点
        jsonObject.put("orderSubType", iMixedSapBlindNoSingleView.getOrderSubType());
        jsonObject.put("costCenterCode", iMixedSapBlindNoSingleView.getCostCenter());
        jsonObject.put("moveType", iMixedSapBlindNoSingleView.getMoveType());

        HttpRequest.postString(ApiServer.SaveAsnHeaderFromSap, jsonObject)
                .subscribe(new BaseObserver<String>(iMixedSapBlindNoSingleView) {

                    @Override
                    protected void onSucceesBaseBean(String body) {
                        iMixedSapBlindNoSingleView.setAsnHeardView(JSON.parseObject(body, AsnHeardResponseEntity.class));
                    }
                });
    }


    public void getSysDicInfo(String cfgKey) {

        HttpParams params = new HttpParams();
        params.put("cfgKey", cfgKey);

        HttpRequest.getString(ApiServer.SYS_CODE_MATER_URL, params)
                .subscribe(new NormalObserver<String>(iMixedSapBlindNoSingleView) {

                    @Override
                    protected void onSuccees(String body) {

                        ArrayList<CodeMaster> codeMasterList = JSON.parseObject(body, new TypeReference<ArrayList<CodeMaster>>() {
                        });

                        iMixedSapBlindNoSingleView.initSelectData(cfgKey, tranJsonToItemEntityList(codeMasterList));
                    }

                    @Override
                    protected void onCodeError(ResponseBaseBean t) {
                        super.onCodeError(t);
//                        iMixedSapBlindNoSingleView.playErrorSoundPool();
                    }
                });

    }

    public ArrayList<ItemEntity> filterItemEntityList(ArrayList<ItemEntity> origItemEntityList, String prefix) {

        if (!TextUtils.isEmpty(prefix) && origItemEntityList.size() > 0) {

            ArrayList<ItemEntity> filterItemEntityList = new ArrayList<>();

            for (ItemEntity codeMaster : origItemEntityList) {

                if (codeMaster.getCode().indexOf(prefix) != -1) {
                    filterItemEntityList.add(codeMaster);
                }

            }

            return filterItemEntityList;
        } else
            return origItemEntityList;

    }

    private ArrayList<ItemEntity> tranJsonToItemEntityList(ArrayList<CodeMaster> codeMasterList) {

        ArrayList<ItemEntity> itemEntityList = new ArrayList<>();

        if (codeMasterList.size() > 0) {

            for (CodeMaster codeMaster : codeMasterList) {
                itemEntityList.add(new ItemEntity(codeMaster.getName(), codeMaster.getCode()));
            }
        }

        return itemEntityList;

    }
}
