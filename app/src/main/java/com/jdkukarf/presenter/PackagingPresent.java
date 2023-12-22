package com.jdkukarf.presenter;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.jdkukarf.R;
import com.jdkukarf.model.api.ApiServer;
import com.jdkukarf.model.entity.AdvAsndetailsEntity;
import com.jdkukarf.model.util.okgohttp.BaseObserver;
import com.jdkukarf.model.util.okgohttp.HttpRequest;
import com.jdkukarf.model.util.okgohttp.ResponseBaseBean;
import com.jdkukarf.view.IPackagingView;

import java.util.ArrayList;
import java.util.List;

/**
 * Created by Jimmy on 2019/7/26.
 */

public class PackagingPresent extends BasePresenter {

    private IPackagingView iPackagingView;
    List<AdvAsndetailsEntity> noScanQty;
    List<AdvAsndetailsEntity> scanQty;

    public PackagingPresent(IPackagingView iPackagingView) {
        this.iPackagingView = iPackagingView;
    }

    public void getWMSRF_RC_CreateTraceIdByAsnNo() {
        //蓝牙打印使用的是关箱时获取的箱号，这个接口暂时不用

        JSONObject jsonObject = new JSONObject();
        jsonObject.put("logisticNo", iPackagingView.getLogisticNo());

        HttpRequest.postString(ApiServer.RfGetTraceId, jsonObject)
                .subscribe(new BaseObserver<String>(iPackagingView) {

                    @Override
                    protected void onSucceesBaseBean(String body) {
                        //跟踪单号
                        iPackagingView.setTraceId(JSON.parseObject(body).getString("traceId"));
                        iPackagingView.initBluetoothDevice();
                    }

                });

    }

    public void getRfUpdateTraceId() {

        if (iPackagingView.getAdapterData().size() == 0) {
            iPackagingView.showMsg(R.string.PleaseScanTheProductFirst);
            return;
        }

        JSONArray jsonArray = new JSONArray();
        noScanQty = new ArrayList<>();//未扫描商品列表
        scanQty = new ArrayList<>();//已扫描商品列表
        //将原始数据拆分成两个列表
        for (AdvAsndetailsEntity item : iPackagingView.getAdvAsndetails()) {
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
        jsonObject.put("logisticNo", iPackagingView.getLogisticNo());//装载号
        jsonObject.put("traceId", iPackagingView.getTraceId());//箱号
        jsonObject.put("soPackDetailsResponses", jsonArray);//商品明细

        HttpRequest.postString(ApiServer.RfUpdateTraceId, jsonObject)
                .subscribe(new BaseObserver<String>(iPackagingView) {

                    @Override
                    protected void onSucceesBaseBean(String body) {
                        iPackagingView.setTraceId(JSON.parseObject(body).getString("traceId"));
                        recoveryData();
                        iPackagingView.showMsg(R.string.SuccessfulBoxClosure);
                        iPackagingView.initBluetoothDevice();
                        iPackagingView.setBtnEnable(false);
                    }

                    @Override
                    public void onError(Throwable e) {
                        super.onError(e);
                        recoveryData();
                        iPackagingView.setBtnEnable(true);
                    }

                    @Override
                    protected void onCodeError(ResponseBaseBean t) {
                        super.onCodeError(t);
                        recoveryData();
                        iPackagingView.setBtnEnable(true);
                    }
                });

    }

    public void recoveryData(){
        for (AdvAsndetailsEntity item : iPackagingView.getAdvAsndetails()) {
            if (item.getAddQty() != 0) {
                item.setQty(item.getQty() - item.getAddQty());
                item.setAddQty(0);
            }
        }
    }

    public void getRfPackScanSkuCode() {

        JSONObject jsonObject = new JSONObject();
        jsonObject.put("logisticNo", iPackagingView.getLogisticNo());//装载号
        jsonObject.put("qcCode", iPackagingView.getSerialNumber());//商品二维码

        HttpRequest.postString(ApiServer.RfPackScanSkuCode, jsonObject)
                .subscribe(new BaseObserver<String>(iPackagingView) {

                    @Override
                    protected void onSucceesBaseBean(String body) {
                        iPackagingView.setDataView(body);
                    }

                    @Override
                    protected void onCodeError(ResponseBaseBean t) {
                        super.onCodeError(t);
                        iPackagingView.cleanDataView();
                    }
                });

    }

    public void getRfPackCancelByTraceId() {

        JSONObject jsonObject = new JSONObject();
        jsonObject.put("logisticNo", iPackagingView.getLogisticNo());//装载号
        jsonObject.put("traceId", iPackagingView.getTraceId());//箱号

        HttpRequest.postString(ApiServer.RfPackCancelByTraceId, jsonObject)
                .subscribe(new BaseObserver<String>(iPackagingView) {

                    @Override
                    protected void onSucceesBaseBean(String body) {
                        iPackagingView.showMsg(R.string.CancelPackingSuccess);
                        iPackagingView.cleanDataView();
                    }

                });

    }
}
