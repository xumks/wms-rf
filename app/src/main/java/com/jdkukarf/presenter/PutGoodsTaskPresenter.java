package com.jdkukarf.presenter;

import android.text.TextUtils;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.jdkukarf.R;
import com.jdkukarf.global.App;
import com.jdkukarf.model.api.ApiServer;
import com.jdkukarf.model.entity.ItemPutGoodsGoEntity;
import com.jdkukarf.model.util.okgohttp.BaseObserver;
import com.jdkukarf.model.util.okgohttp.HttpRequest;
import com.jdkukarf.model.util.okgohttp.ResponseBaseBean;
import com.jdkukarf.view.IAGVInterfaceView;
import com.jdkukarf.view.IPutGoodsTaskView;
import com.lzy.okgo.model.HttpParams;

import java.lang.reflect.Type;

import java.util.ArrayList;
import java.util.List;

public class PutGoodsTaskPresenter extends BasePresenter {

    private IPutGoodsTaskView iPutGoodsTaskView;
    private String tracyCodeByRequest = "";

    public PutGoodsTaskPresenter(IPutGoodsTaskView iPutGoodsTaskView) {
        this.iPutGoodsTaskView = iPutGoodsTaskView;
        this.tracyCodeByRequest = "";
    }

    public void loadData(IPutGoodsTaskView iPutGoodsTaskView) {
        String palletCode = iPutGoodsTaskView.getPalletCode();

        if (TextUtils.isEmpty(palletCode)) {
            iPutGoodsTaskView.showMsg(R.string.InvalidBookingNumber);
            return;
        }

        String loadPort = iPutGoodsTaskView.getLoadPort();

        if (TextUtils.isEmpty(loadPort)) {
            iPutGoodsTaskView.showMsg(R.string.InvalidLoadingDock);
            return;
        }

        JSONObject jsonObject = new JSONObject();
        jsonObject.put("appointNo", palletCode);
        jsonObject.put("loadPort", loadPort);


        HttpRequest.postString(ApiServer.WMSRF_GD_CheckLoadOrder, jsonObject)
                .subscribe(new BaseObserver<String>(iPutGoodsTaskView) {

                    @Override
                    protected void onSucceesBaseBean(String body) {

                        if (App.isDebug) {
//                            body = "{\"loadOrderBeans\":[{\"adjustOrder\":10,\"appointNo\":\"137400130593\",\"cdcmType\":\"产成品-沙发-0\",\"ebcdNameCn\":\"A沙发\",\"loadPort\":\"WH0310\",\"logisticNo\":\"922022201401\",\"traceId\":\"T0200000030\"},{\"adjustOrder\":10,\"appointNo\":\"137400130593\",\"cdcmType\":\"产成品-沙发-0\",\"ebcdNameCn\":\"A沙发\",\"loadPort\":\"WH0310\",\"logisticNo\":\"922022201401\",\"traceId\":\"T0200000030\"},{\"adjustOrder\":10,\"appointNo\":\"137400130593\",\"cdcmType\":\"产成品-沙发-0\",\"ebcdNameCn\":\"A沙发\",\"loadPort\":\"WH0310\",\"logisticNo\":\"922022201401\",\"traceId\":\"T0200000030\"},{\"adjustOrder\":10,\"appointNo\":\"137400130593\",\"cdcmType\":\"产成品-沙发-0\",\"ebcdNameCn\":\"A沙发\",\"loadPort\":\"WH0310\",\"logisticNo\":\"922022201401\",\"traceId\":\"T0200000030\"},{\"adjustOrder\":10,\"appointNo\":\"137400130593\",\"cdcmType\":\"产成品-沙发-0\",\"ebcdNameCn\":\"A沙发\",\"loadPort\":\"WH0310\",\"logisticNo\":\"922022201401\",\"traceId\":\"T0200000030\"},{\"adjustOrder\":10,\"appointNo\":\"137400130593\",\"cdcmType\":\"产成品-沙发-0\",\"ebcdNameCn\":\"A沙发\",\"loadPort\":\"WH0310\",\"logisticNo\":\"922022201401\",\"traceId\":\"T0200000030\"},{\"adjustOrder\":10,\"appointNo\":\"137400130593\",\"cdcmType\":\"产成品-沙发-0\",\"ebcdNameCn\":\"A沙发\",\"loadPort\":\"WH0310\",\"logisticNo\":\"922022201401\",\"traceId\":\"T0200000030\"},{\"adjustOrder\":10,\"appointNo\":\"137400130593\",\"cdcmType\":\"产成品-沙发-0\",\"ebcdNameCn\":\"A沙发\",\"loadPort\":\"WH0310\",\"logisticNo\":\"922022201401\",\"traceId\":\"T0200000030\"},{\"adjustOrder\":10,\"appointNo\":\"137400130593\",\"cdcmType\":\"产成品-沙发-0\",\"ebcdNameCn\":\"A沙发\",\"loadPort\":\"WH0310\",\"logisticNo\":\"922022201401\",\"traceId\":\"T0200000030\"},{\"adjustOrder\":10,\"appointNo\":\"137400130593\",\"cdcmType\":\"产成品-沙发-0\",\"ebcdNameCn\":\"A沙发\",\"loadPort\":\"WH0310\",\"logisticNo\":\"922022201401\",\"traceId\":\"T0200000030\"},{\"adjustOrder\":10,\"appointNo\":\"137400130593\",\"cdcmType\":\"产成品-沙发-0\",\"ebcdNameCn\":\"A沙发\",\"loadPort\":\"WH0310\",\"logisticNo\":\"922022201401\",\"traceId\":\"T0200000030\"},{\"adjustOrder\":10,\"appointNo\":\"137400130593\",\"cdcmType\":\"产成品-沙发-0\",\"ebcdNameCn\":\"A沙发\",\"loadPort\":\"WH0310\",\"logisticNo\":\"922022201401\",\"traceId\":\"T0200000030\"},{\"adjustOrder\":10,\"appointNo\":\"137400130593\",\"cdcmType\":\"产成品-沙发-0\",\"ebcdNameCn\":\"A沙发\",\"loadPort\":\"WH0310\",\"logisticNo\":\"922022201401\",\"traceId\":\"T0200000030\"},{\"adjustOrder\":10,\"appointNo\":\"137400130593\",\"cdcmType\":\"产成品-沙发-0\",\"ebcdNameCn\":\"A沙发\",\"loadPort\":\"WH0310\",\"logisticNo\":\"922022201401\",\"traceId\":\"T0200000030\"},{\"adjustOrder\":10,\"appointNo\":\"137400130593\",\"cdcmType\":\"产成品-沙发-0\",\"ebcdNameCn\":\"A沙发\",\"loadPort\":\"WH0310\",\"logisticNo\":\"922022201401\",\"traceId\":\"T0200000030\"},{\"adjustOrder\":10,\"appointNo\":\"137400130593\",\"cdcmType\":\"产成品-沙发-0\",\"ebcdNameCn\":\"A沙发\",\"loadPort\":\"WH0310\",\"logisticNo\":\"922022201401\",\"traceId\":\"T0200000030\"},{\"adjustOrder\":10,\"appointNo\":\"137400130593\",\"cdcmType\":\"产成品-沙发-0\",\"ebcdNameCn\":\"A沙发\",\"loadPort\":\"WH0310\",\"logisticNo\":\"922022201401\",\"traceId\":\"T0200000030\"},{\"adjustOrder\":10,\"appointNo\":\"137400130593\",\"cdcmType\":\"产成品-沙发-0\",\"ebcdNameCn\":\"A沙发\",\"loadPort\":\"WH0310\",\"logisticNo\":\"922022201401\",\"traceId\":\"T0200000030\"},{\"adjustOrder\":10,\"appointNo\":\"137400130593\",\"cdcmType\":\"产成品-沙发-0\",\"ebcdNameCn\":\"A沙发\",\"loadPort\":\"WH0310\",\"logisticNo\":\"922022201401\",\"traceId\":\"T0200000030\"},{\"adjustOrder\":20,\"appointNo\":\"137400130593\",\"cdcmType\":\"配套产品-单椅\",\"ebcdNameCn\":\"配套产品-单椅\",\"loadPort\":\"WH0310\",\"logisticNo\":\"922022201401\",\"traceId\":\"T0200000030\"}],\"plNum\":1,\"qtyPkEa\":0,\"returnCode\":0,\"returnMessage\":\"操作成功\",\"vehicleNo\":\"浙A4F168\"}";
                        }
                        String returnCode = JSON.parseObject(body).getString("returnCode");
                        String returnMessage = JSON.parseObject(body).getString("returnMessage");

                        String plNum = JSON.parseObject(body).getString("plNum");
                        String qtyPkEa = JSON.parseObject(body).getString("qtyPkEa");
                        String vehicleNo = JSON.parseObject(body).getString("vehicleNo");

                        iPutGoodsTaskView.setPlNum(Integer.parseInt(plNum));
                        iPutGoodsTaskView.setQtyPkEa(Integer.parseInt(qtyPkEa));
                        iPutGoodsTaskView.setVehicleNo(vehicleNo);

                        String sLoadOrderBeans = JSON.parseObject(body).getString("loadOrderBeans");


                        Gson gson = new Gson();
                        Type type = (Type) new TypeToken<List<ItemPutGoodsGoEntity>>() {
                        }.getType();
                        List<ItemPutGoodsGoEntity> itemPutGoodsGoEntityList = gson.fromJson(sLoadOrderBeans, type);


                        iPutGoodsTaskView.setItemPutGoodsGoEntities(itemPutGoodsGoEntityList);

//                        loadData(iPutGoodsTaskView);

                        if(itemPutGoodsGoEntityList !=null && itemPutGoodsGoEntityList.isEmpty())
                        {
                            iPutGoodsTaskView.showMsg(R.string.EmptyLoadingData);
                            iPutGoodsTaskView.finish();
                        }
                        else {
                            iPutGoodsTaskView.showMsg(returnMessage);
                        }


                    }

                    @Override
                    protected void onCodeError(ResponseBaseBean t) {
                        super.onCodeError(t);
                    }
                });

    }

    private int judgeSuccess(JSONObject jsonObject, JSONArray jsonArray) {
        if (null == jsonArray || jsonArray.size() == 0) {
            return 0;
        } else {
            return 1;
        }

    }

    public void createTask(IPutGoodsTaskView iPutGoodsTaskView, boolean isSerialNo, boolean isJump) {

        String palletCode = iPutGoodsTaskView.getPalletCode();
        if (TextUtils.isEmpty(palletCode) && !isSerialNo) {
            iPutGoodsTaskView.showMsg(R.string.InvalidBookingNumber);
            return;
        }

        List<ItemPutGoodsGoEntity> itemPutGoodsGoEntities = iPutGoodsTaskView.getItemPutGoodsGoEntities();
        List<ItemPutGoodsGoEntity> itemSelect = new ArrayList<>();


        for (ItemPutGoodsGoEntity item : itemPutGoodsGoEntities) {
            if (item.getiSel() == 1) {
                itemSelect.add(item);
            }
        }

        JSONObject jsonObject = new JSONObject();
        jsonObject.put("appointNo", palletCode);
        jsonObject.put("loadOrderBeans", itemSelect);
        jsonObject.put("loadPort", iPutGoodsTaskView.getLoadPort());

        HttpRequest.postString(ApiServer.WMSRF_GD_ConfirmGD, jsonObject)
                .subscribe(new BaseObserver<String>(iPutGoodsTaskView) {

                    @Override
                    protected void onSucceesBaseBean(String body) {
                        String returnCode = JSON.parseObject(body).getString("returnCode");
                        String returnMessage = JSON.parseObject(body).getString("returnMessage");

                        iPutGoodsTaskView.showMsg(returnMessage);

                        iPutGoodsTaskView.finish();
                    }

                    @Override
                    protected void onCodeError(ResponseBaseBean t) {
                        super.onCodeError(t);
                    }
                });

    }


}
