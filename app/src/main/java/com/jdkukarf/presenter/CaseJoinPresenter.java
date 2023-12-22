package com.jdkukarf.presenter;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.jdkukarf.R;
import com.jdkukarf.model.api.ApiServer;
import com.jdkukarf.model.entity.AdvAsndetailsEntity;
import com.jdkukarf.model.util.okgohttp.BaseObserver;
import com.jdkukarf.model.util.okgohttp.HttpRequest;
import com.jdkukarf.model.util.okgohttp.ResponseBaseBean;
import com.jdkukarf.view.ICaseJoinView;

import java.util.ArrayList;
import java.util.List;

/**
 * Created by Jimmy on 2019/7/25.
 */

public class CaseJoinPresenter extends BasePresenter {

    private ICaseJoinView iCaseJoinView;
    List<AdvAsndetailsEntity> noScanQty;
    List<AdvAsndetailsEntity> scanQty;

    public CaseJoinPresenter(ICaseJoinView iCaseJoinView) {
        this.iCaseJoinView = iCaseJoinView;
    }

    public void getRfCreatePreReceive() {

        if (iCaseJoinView.getAdapterData().size() == 0) {
            iCaseJoinView.showMsg(R.string.PleaseScanTheProductFirst);
            return;
        }

        JSONArray jsonArray = new JSONArray();
        noScanQty = new ArrayList<>();//未扫描商品列表
        scanQty = new ArrayList<>();//已扫描商品列表
        //将原始数据拆分成两个列表
        for (AdvAsndetailsEntity item : iCaseJoinView.getAdvAsndetails()) {
            if (item.getScanQty() == 0) {
                noScanQty.add(item);
            } else {
                scanQty.add(item);
            }
        }
        //循环未扫描的商品，判断是否存在已扫描的，如果存在，则合并到已扫描的列表中
        for (AdvAsndetailsEntity noItem : noScanQty) {
            for (AdvAsndetailsEntity item : scanQty) {
                if (item.getSkuCode().equals(noItem.getSkuCode())) {
                    item.setQty(item.getQty() + noItem.getQty());
                    item.setAddQty(noItem.getQty());
                    break;
                }
            }
        }
        jsonArray.addAll(scanQty);

        JSONObject jsonObject = new JSONObject();
        jsonObject.put("asnNo", iCaseJoinView.getAsnNo());//入库单号
        jsonObject.put("ownerCode", iCaseJoinView.getOwnerCode());//货主编码
        jsonObject.put("advAsndetailsResponses", jsonArray);//商品明细

        HttpRequest.postString(ApiServer.RfCreatePreReceive, jsonObject)
                .subscribe(new BaseObserver<String>(iCaseJoinView) {

                    @Override
                    protected void onSucceesBaseBean(String body) {
                        iCaseJoinView.caseJoinSuccessfully();
                    }

                    @Override
                    public void onError(Throwable e) {
                        super.onError(e);
                        for (AdvAsndetailsEntity item : iCaseJoinView.getAdvAsndetails()) {
                            if (item.getAddQty() != 0) {
                                item.setQty(item.getQty() - item.getAddQty());
                            }
                        }
                    }

                    @Override
                    protected void onCodeError(ResponseBaseBean t) {
                        super.onCodeError(t);
                        for (AdvAsndetailsEntity item : iCaseJoinView.getAdvAsndetails()) {
                            if (item.getAddQty() != 0) {
                                item.setQty(item.getQty() - item.getAddQty());
                            }
                        }
                    }
                });

    }
}
