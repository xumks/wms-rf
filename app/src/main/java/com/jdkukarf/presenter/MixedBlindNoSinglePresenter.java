package com.jdkukarf.presenter;

import android.text.TextUtils;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.jdkukarf.model.api.ApiServer;
import com.jdkukarf.model.entity.AsnHeardResponseEntity;
import com.jdkukarf.model.entity.QueryAllotSoEntity;
import com.jdkukarf.model.util.okgohttp.BaseObserver;
import com.jdkukarf.model.util.okgohttp.HttpRequest;
import com.jdkukarf.view.IMixedBlindNoSingleView;

/**
 * Created by Jimmy on 2019/1/17.
 */

public class MixedBlindNoSinglePresenter extends BasePresenter {
    
    private IMixedBlindNoSingleView iMixedBlindNoSingleView;

    public MixedBlindNoSinglePresenter(IMixedBlindNoSingleView iMixedBlindNoSingleView) {
        this.iMixedBlindNoSingleView = iMixedBlindNoSingleView;
    }
    
    public void getWMSRF_RC_QueryAllotSo(){

        if(TextUtils.isEmpty(iMixedBlindNoSingleView.getSoNo())){
            iMixedBlindNoSingleView.showMsg("请输入调拨出库单号！");
            return;
        }

        JSONObject jsonObject = new JSONObject();
        jsonObject.put("SoNo", iMixedBlindNoSingleView.getSoNo());// 调拨出库单号

        HttpRequest.postString(ApiServer.WMSRF_RC_QueryAllotSo, jsonObject)
                .subscribe(new BaseObserver<String>(iMixedBlindNoSingleView) {

                    @Override
                    protected void onSucceesBaseBean(String body) {
                        iMixedBlindNoSingleView.setWarehouseReceiptNoView(JSON.parseObject(body, QueryAllotSoEntity.class));
                    }
                });
    }

    public void getSaveAsnHeader(){

        if(TextUtils.isEmpty(iMixedBlindNoSingleView.getOwnerCode())){
            iMixedBlindNoSingleView.showMsg("请扫描或输入货主编码!");
            return;
        }

        if(!TextUtils.isEmpty(iMixedBlindNoSingleView.getSoNo())){
            if(TextUtils.isEmpty(iMixedBlindNoSingleView.getInOrganization())){
                iMixedBlindNoSingleView.showMsg("请输入调入组织");
                return;
            }
            if(TextUtils.isEmpty(iMixedBlindNoSingleView.getOutOrganization())){
                iMixedBlindNoSingleView.showMsg("请输入调出组织");
                return;
            }
            if(TextUtils.isEmpty(iMixedBlindNoSingleView.getU9WhCode())){
                iMixedBlindNoSingleView.showMsg("请输入调出存储地点");
                return;
            }
        }

        if(TextUtils.isEmpty(iMixedBlindNoSingleView.getAsnType())){
            iMixedBlindNoSingleView.showMsg("请先选择入库单类型！");
            return;
        }else if("AI".equals(iMixedBlindNoSingleView.getAsnType())){
            //调拨入库
            if(TextUtils.isEmpty(iMixedBlindNoSingleView.getOwnerCode())){
                iMixedBlindNoSingleView.showMsg("请扫描或输入货主编码!");
                return;
            }
            if(TextUtils.isEmpty(iMixedBlindNoSingleView.getDef8())){
                iMixedBlindNoSingleView.showMsg("请扫描或输入单据类型!");
                return;
            }
        }else if("OI".equals(iMixedBlindNoSingleView.getAsnType())){
            //杂收
            if(TextUtils.isEmpty(iMixedBlindNoSingleView.getDef8())){
                iMixedBlindNoSingleView.showMsg("请扫描或输入单据类型!");
                return;
            }
            if(TextUtils.isEmpty(iMixedBlindNoSingleView.getDepartment())){
                iMixedBlindNoSingleView.showMsg("请扫描或输入经手部门!");
                return;
            }
            if(iMixedBlindNoSingleView.getDocumentType().getIsNeed() == 1){
                if(TextUtils.isEmpty(iMixedBlindNoSingleView.getDef7())){
                    iMixedBlindNoSingleView.showMsg("请扫描或输入项目编码!");
                    return;
                }
            }
        }

        JSONObject jsonObject = new JSONObject();
        jsonObject.put("asnType", iMixedBlindNoSingleView.getAsnType());// 入库单类型
        jsonObject.put("ownerCode", iMixedBlindNoSingleView.getOwnerCode());// 货主编码
        jsonObject.put("department", iMixedBlindNoSingleView.getDepartment().split("/")[0]);// 经手部门
        jsonObject.put("def8", iMixedBlindNoSingleView.getDef8().split("/")[0]);// 单据类型编码
        jsonObject.put("def7", iMixedBlindNoSingleView.getDef7().split("/")[0]);// 项目编码
        jsonObject.put("AllotSoNo", iMixedBlindNoSingleView.getSoNo());// 调拨出库单号
        jsonObject.put("inOrganization", iMixedBlindNoSingleView.getInOrganization());// 调入组织
        jsonObject.put("outOrganization", iMixedBlindNoSingleView.getOutOrganization());// 调出组织
        jsonObject.put("u9WhCode", iMixedBlindNoSingleView.getU9WhCode());// 调出存储地点

        HttpRequest.postString(ApiServer.SaveAsnHeader, jsonObject)
                .subscribe(new BaseObserver<String>(iMixedBlindNoSingleView) {

                    @Override
                    protected void onSucceesBaseBean(String body) {
                        iMixedBlindNoSingleView.setAsnHeardView(JSON.parseObject(body, AsnHeardResponseEntity.class));
                    }
                });
    }
}
