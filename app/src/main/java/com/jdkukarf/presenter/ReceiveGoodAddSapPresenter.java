package com.jdkukarf.presenter;

import android.app.Activity;
import android.text.TextUtils;
import android.view.View;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.jdkukarf.R;
import com.jdkukarf.model.api.ApiServer;
import com.jdkukarf.model.entity.ReceiveGoodEntity;
import com.jdkukarf.model.entity.SerialDetailEntity;
import com.jdkukarf.model.util.Utils;
import com.jdkukarf.model.util.okgohttp.BaseObserver;
import com.jdkukarf.model.util.okgohttp.HttpRequest;
import com.jdkukarf.model.util.okgohttp.ResponseBaseBean;
import com.jdkukarf.ui.activity.workbench.goods.ReceiveGoodActivity;
import com.jdkukarf.ui.activity.workbench.goods.ReceiveGoodSapActivity;
import com.jdkukarf.view.IReceiveGoodAddSapView;

import java.util.HashMap;
import java.util.Map;

import static com.jdkukarf.ui.activity.workbench.goods.ReceiveGoodSapActivity.CODE_500;

/**
 * Created by 89005386 on 2019/1/2.
 * 序列号加入业务处理层
 */

public class ReceiveGoodAddSapPresenter extends BasePresenter {

    private IReceiveGoodAddSapView iReceiveGoodAddSapView;
    private ReceiveGoodEntity entity;
    private int type;
    private Map<String, String> map;

    private ReceiveGoodEntity tempEntity;

    public ReceiveGoodAddSapPresenter(IReceiveGoodAddSapView iReceiveGoodAddSapView) {
        this.iReceiveGoodAddSapView = iReceiveGoodAddSapView;
        map = new HashMap<>();
        tempEntity = new ReceiveGoodEntity();
    }

    //通过传递的code值判断页面标题
    public String setToolBarTitle(Activity activity, String key) {
        type = Integer.parseInt(activity.getIntent().getStringExtra(key));
        String data = activity.getIntent().getStringExtra(ReceiveGoodSapActivity.RECEIVE_ENTITY);
        entity = JSON.parseObject(data, ReceiveGoodEntity.class);
        iReceiveGoodAddSapView.setPalletText(R.string.warehouseBill);
        iReceiveGoodAddSapView.setCountText(R.string.palletCount);
        iReceiveGoodAddSapView.setReceiptNoFocusable(false);              //模式下不可编辑
        iReceiveGoodAddSapView.setPalletFocusable(false);              //模式下不可编辑
        iReceiveGoodAddSapView.setReceiptNo(entity.getReceiptNo());       //送货单号
        iReceiveGoodAddSapView.setPallet(entity.getAsnNo());       //入库单号
        iReceiveGoodAddSapView.setCheckBoxVisibility(View.VISIBLE);

        //是否扫描托盘码收货
        if(TextUtils.equals("Y",entity.getIsScanPallet())){
            iReceiveGoodAddSapView.setTrackNoFocusable(true);
            iReceiveGoodAddSapView.setScanPallet(entity.getIsScanPallet());
            iReceiveGoodAddSapView.getTrackNoFocused();
        }else{
            //跟踪号
            iReceiveGoodAddSapView.setTrackNo(entity.getTraceId());
            //正常模式下不可编辑
            iReceiveGoodAddSapView.setTrackNoFocusable(false);
        }
        return activity.getResources().getString(R.string.num_receive);
    }

    //通过识别托盘查询跟踪单号 hasFocus是获取到焦点
    public void queryTrackNo(boolean hasFocus) {
        if (!hasFocus) {
            if (TextUtils.isEmpty(iReceiveGoodAddSapView.getPallet())) {
                iReceiveGoodAddSapView.showMsg(R.string.TrayRecognitionEmpty);
                return;
            }
            if (entity != null && TextUtils.isEmpty(entity.getAsnNo())) {
                iReceiveGoodAddSapView.showMsg(R.string.WarehouseReceiptNumberNotEmpty);
                return;
            }
            JSONObject jsonObject = new JSONObject();
            jsonObject.put("asnNo", entity.getAsnNo());//入库单号
            jsonObject.put("serialNo", iReceiveGoodAddSapView.getPallet());        //识别托盘
            HttpRequest.postString(ApiServer.WMSRF_RC_QuerytraceIdByAsnNoAndSerialNo, jsonObject)
                    .subscribe(new BaseObserver<String>(iReceiveGoodAddSapView) {

                        @Override
                        protected void onSucceesBaseBean(String body) {
                            JSONObject jsonObject = JSON.parseObject(body);
                            SerialDetailEntity entity = JSONObject.parseObject(
                                    jsonObject.getString("serialDetail"), SerialDetailEntity.class);
                            entity.setTraceId(entity.getTraceId()); //跟踪号
                            iReceiveGoodAddSapView.setTrackNo(entity.getTraceId());
                            iReceiveGoodAddSapView.showMsg(JSON.parseObject(body).getString("returnMessage"));
                        }


                        @Override
                        protected void onCodeError(ResponseBaseBean t) {
                            iReceiveGoodAddSapView.setPallet("");
                            iReceiveGoodAddSapView.showMsg(R.string.PleaseScanBarcodeOfGeneratedPallet);
                        }
                    });

        }
    }

    public void getWMSRF_RC_QuerySerialByAsnNoAndSerialNo(int type) {
        //序列号收集加入方法
        String productNo = map.get("skuCode");        //商品编码
        JSONObject jsonObject = new JSONObject();
        if (type == ReceiveGoodSapActivity.CODE_100) {
            jsonObject.put("asnNo", entity.getAsnNo()); //入库单号
            jsonObject.put("flage", "N");
        } else if (type == ReceiveGoodSapActivity.CODE_200) {
            jsonObject.put("asnNo", entity.getAsnNo()); //入库单号
            jsonObject.put("flage", "Y");
        } else if (type == ReceiveGoodSapActivity.CODE_300) {
            jsonObject.put("asnNo", iReceiveGoodAddSapView.getPallet()); //入库单号
            jsonObject.put("flage", "N");
        }
        jsonObject.put("serialNo", Utils.getSerialNum(iReceiveGoodAddSapView.getSerialNumber()));//序列号
        jsonObject.put("isMix", "CheckQty");
        jsonObject.put("skuCode", productNo);                    //商品编码
        HttpRequest.postString(ApiServer.WMSRF_RC_QuerySerialByAsnNoAndSerialNo, jsonObject)
                .subscribe(new BaseObserver<String>(iReceiveGoodAddSapView) {

                    @Override
                    protected void onSucceesBaseBean(String body) {
                        JSONObject jsonObject = JSONObject.parseObject(body);
                        SerialDetailEntity entity = JSONObject.parseObject(jsonObject.getString("serialDetail"), SerialDetailEntity.class);
                        entity.setTraceId(iReceiveGoodAddSapView.getTrackNo());             //跟踪号
                        if (entity.getWeight() == null || String.valueOf(entity.getWeight()) == "") {
                            entity.setWeight(Double.parseDouble("0.0"));
                        }
                        if (type == ReceiveGoodSapActivity.CODE_300) {      //序列采集
                            entity.setProjectId("1");
                        }
                        entity.setWeight(Double.parseDouble((String.valueOf(entity.getWeight()) == "") ? "0.0" : String.valueOf(entity.getWeight())));
                        entity.setLotNum(TextUtils.isEmpty(Utils.getLotNum(iReceiveGoodAddSapView.getSerialNumber())) ? entity.getLotNum() : Utils.getLotNum(iReceiveGoodAddSapView.getSerialNumber()));
                        entity.setModelNo(TextUtils.isEmpty(Utils.getModelNo(iReceiveGoodAddSapView.getSerialNumber())) ? entity.getModelNo() : Utils.getModelNo(iReceiveGoodAddSapView.getSerialNumber()));
                        iReceiveGoodAddSapView.setAdapter(entity);
                    }

                    @Override
                    protected void onCodeError(ResponseBaseBean t) {
                        super.onCodeError(t);
                        iReceiveGoodAddSapView.playErrorSoundPool();
                    }
                });
    }


    /**
     * 提交方法(改造后)
     */
    public void submit(int type) {
        switch (type) {
            case ReceiveGoodActivity.CODE_100:
                addOrCollectionComfire(type);
                break;
            case ReceiveGoodActivity.CODE_300:
                judgeSkuCodeCommon(type);
                break;
            case ReceiveGoodActivity.CODE_200:
                delComfire();
                break;
        }
    }

    /**
     * 当前托盘中（跟踪号）存在不同的商品（子件SKU）
     * asnNo ;  //单号
     * flage ;    //固定”Y”
     * traceId ;   //不传
     * serialNos ;  //取扫描序列号的list集合
     */

    public void judgeSkuCodeCommon(int type) {
        if (iReceiveGoodAddSapView.getAdapterData().size() == 0) {
            iReceiveGoodAddSapView.showMsg(R.string.SerialNumberListCannotBeEmpty);
            return;
        }
        JSONObject jsonObject = new JSONObject();
        if (type != ReceiveGoodActivity.CODE_300) {
            return;
        } else {
            jsonObject.put("asnNo", entity.getAsnNo());                  //入库单号
        }
        jsonObject.put("flage", "Y");
        jsonObject.put("traceId", "");
        jsonObject.put("serialNos", iReceiveGoodAddSapView.getAdapterData());
        HttpRequest.postString(ApiServer.WMSRF_RC_TraceIDValidate, jsonObject)
                .subscribe(new BaseObserver<String>(iReceiveGoodAddSapView) {

                    @Override
                    protected void onSucceesBaseBean(String body) {
                        addOrCollectionComfire(type);
                    }

                    @Override
                    protected void onCodeError(ResponseBaseBean t) {
                        if (t.getReturnCode() == 2) {
                            iReceiveGoodAddSapView.showAddConfirmDialog();
                        }
                    }
                });
    }

    /**
     * 序列号确认方法(序列号加入和收集方法)
     * asnNo ;  //单号
     * flage ;    //固定”Y”
     * traceId ;   //不传
     * serialNos ;  //取扫描序列号的list集合
     */

    public void addOrCollectionComfire(int type) {
        if (iReceiveGoodAddSapView.getAdapterData().size() == 0) {
            iReceiveGoodAddSapView.showMsg(R.string.SerialNumberListCannotBeEmpty);
            return;
        }
        JSONObject jsonObject = new JSONObject();
        if (type == ReceiveGoodSapActivity.CODE_100) {
            jsonObject.put("asnNo", entity.getAsnNo());                  //入库单号
        } else if (type == ReceiveGoodSapActivity.CODE_300) {
            jsonObject.put("asnNo", iReceiveGoodAddSapView.getPallet()); //入库单号
        }
        jsonObject.put("flage", "Y");
        jsonObject.put("traceId", "");
        jsonObject.put("serialNos", iReceiveGoodAddSapView.getAdapterData());
        jsonObject.put("scanPallet", entity.getIsScanPallet());
        HttpRequest.postString(ApiServer.WMSRF_RC_CreateSerialByAsnNoAndSerialNo, jsonObject)
                .subscribe(new BaseObserver<String>(iReceiveGoodAddSapView) {

                    @Override
                    protected void onSucceesBaseBean(String body) {
                        //扫描托盘码收货，不自动填充跟踪号
                        if(TextUtils.equals("Y",entity.getIsScanPallet())){
                            iReceiveGoodAddSapView.setTrackNo("");
                        }else{
                            iReceiveGoodAddSapView.setTrackNo(JSON.parseObject(body).getString("traceId"));//新的跟踪单号
                        }
                        iReceiveGoodAddSapView.showMsg(JSON.parseObject(body).getString("returnMessage"));
                        iReceiveGoodAddSapView.clearAdapter();//清除界面数据

                    }

                });
    }

    /**
     * 序列号剔除确认方法
     */
    public void delComfire() {
        if (iReceiveGoodAddSapView.getAdapterData().size() == 0) {
            iReceiveGoodAddSapView.showMsg(R.string.SerialNumberListCannotBeEmpty);
            return;
        }

        JSONArray jsonArray = new JSONArray();
        for (Object item : iReceiveGoodAddSapView.getAdapterData()) {
            if (item instanceof SerialDetailEntity) {
                jsonArray.add(((SerialDetailEntity) item).getSerialNo());
            }
        }

        JSONObject jsonObject = new JSONObject();
        jsonObject.put("asnNo", entity.getAsnNo()); //入库单号
        jsonObject.put("serialNos", jsonArray);        //序列号列表
        HttpRequest.postString(ApiServer.WMSRF_RC_RemoveSerialByAsnNoAndSerialNo, jsonObject)
                .subscribe(new BaseObserver<String>(iReceiveGoodAddSapView) {

                    @Override
                    protected void onSucceesBaseBean(String body) {
                        iReceiveGoodAddSapView.showMsg(JSON.parseObject(body).getString("returnMessage"));
                        iReceiveGoodAddSapView.clearAdapter();      //清除界面数据
                    }

                });

    }

    /***
     *序列号收集收货确认
     */
    public void receiveSubmit(int type) {
        String trackNo = entity.getAsnNo();
        if (TextUtils.isEmpty(trackNo)) {
            iReceiveGoodAddSapView.showMsg(R.string.WarehouseReceiptNumberNotEmpty);
            return;
        }
        JSONObject jsonObject = new JSONObject();
        if (type == ReceiveGoodSapActivity.CODE_100 || type == ReceiveGoodSapActivity.CODE_200) {
            jsonObject.put("asnNo", entity.getAsnNo()); //入库单号
        } else if (type == ReceiveGoodSapActivity.CODE_300) {
            jsonObject.put("asnNo", iReceiveGoodAddSapView.getPallet()); //入库单号
        }
        HttpRequest.postString(ApiServer.WMSRF_RC_RecevingByAsnNo, jsonObject)
                .subscribe(new BaseObserver<String>(iReceiveGoodAddSapView) {

                    @Override
                    protected void onSucceesBaseBean(String body) {
                        iReceiveGoodAddSapView.showMsg(JSON.parseObject(body).getString("returnMessage"));
                    }

                });
    }


    /**
     * 设置扫描值到editText上（改造后）
     */
    public void setScanValue(int type) {
        if (type == ReceiveGoodSapActivity.CODE_100) {
            if (iReceiveGoodAddSapView.getPalletFocused()) {
                iReceiveGoodAddSapView.setPallet(Utils.getSerialNum(iReceiveGoodAddSapView.getPallet()));
                queryTrackNo(false);
                iReceiveGoodAddSapView.requestFocus();
            } else if (iReceiveGoodAddSapView.getSerialNumberFocused()) {
                boolean isEqual = TextUtils.equals(iReceiveGoodAddSapView.getSerialNumber(), Utils.getProductCode(iReceiveGoodAddSapView.getSerialNumber()));
                map.put("skuCode", isEqual ? "" : Utils.getProductCode(iReceiveGoodAddSapView.getSerialNumber()));
                iReceiveGoodAddSapView.setAdapterData();           //采集方法序列号添加方法
            }
        } else if (type == ReceiveGoodSapActivity.CODE_200 || type == ReceiveGoodSapActivity.CODE_300) {
            if (iReceiveGoodAddSapView.getSerialNumberFocused()) {
                boolean isEqual = TextUtils.equals(iReceiveGoodAddSapView.getSerialNumber(), Utils.getProductCode(iReceiveGoodAddSapView.getSerialNumber()));
                map.put("skuCode", isEqual ? "" : Utils.getProductCode(iReceiveGoodAddSapView.getSerialNumber()));
                iReceiveGoodAddSapView.setAdapterData();           //采集方法序列号添加方法
            }
        }
    }

    /**
     * 通过送货单查询出库单号
     */
    public void queryWarehouseBill(final int code) {
        // 非空检查
//        if (TextUtils.isEmpty(iReceiveGoodAddSapView.getPallet())) {
//            iReceiveGoodAddSapView.showMsg(R.string.WarehouseReceiptNotEmpty);
//            return;
//        }

        if (TextUtils.isEmpty(iReceiveGoodAddSapView.getReceiptNo())) {
            iReceiveGoodAddSapView.showMsg(R.string.DeliveryOrderNumberNotEmpty);
            return;
        }

        JSONObject jsonObject = new JSONObject();

        jsonObject.put("logisticNo", iReceiveGoodAddSapView.getReceiptNo());//送货单号
        jsonObject.put("asnNo", "");//入库单
//        jsonObject.put("logisticNo", "");//送货单号
//        jsonObject.put("asnNo", iReceiveGoodAddSapView.getPallet());//入库单
        jsonObject.put("status ", "00");               //过滤状态，固定00
        HttpRequest.postString(ApiServer.WMSRF_RC_QueryAsnHeaderByLogisticNo, jsonObject)
                .subscribe(new BaseObserver<String>(iReceiveGoodAddSapView) {

                    @Override
                    protected void onSucceesBaseBean(String body) {
                        if (code != 400) {
                            startActivity(code);
                        }
                    }

                    @Override
                    protected void onCodeError(ResponseBaseBean t) {
                        super.onCodeError(t);
                    }
                });
    }

    /**
     * 跳转至序列号收集页面
     */
    public void startActivity(final int code) {
        JSONObject jsonObject = new JSONObject();
        HttpRequest.postString(ApiServer.WMSRF_RC_CreateTraceIdByAsnNo, jsonObject)
                .subscribe(new BaseObserver<String>(iReceiveGoodAddSapView) {

                    @Override
                    protected void onSucceesBaseBean(String body) {
                        JSONObject jsonObject = JSONObject.parseObject(body);
                        String traceId = jsonObject.getString("traceId");//跟踪单号
                        String isScanPallet = jsonObject.getString("isScanPallet");//是否扫描托盘码
                        String wareHouseBill = iReceiveGoodAddSapView.getPallet();//入库单号
                        tempEntity.setAsnNo(wareHouseBill);
                        tempEntity.setTraceId(traceId);
                        tempEntity.setIsScanPallet(isScanPallet);
                        iReceiveGoodAddSapView.startActivity(code);
                    }

                });

    }

    public ReceiveGoodEntity getTempEntity() {
        return tempEntity;
    }

    /**
     * 通过送货单查询已收、未收
     */
    public void getScannedAndUnRcvQty() {
        if (TextUtils.isEmpty(iReceiveGoodAddSapView.getReceiptNo())) {
            iReceiveGoodAddSapView.showMsg(R.string.DeliveryOrderNumberNotEmpty);
            return;
        }

        JSONObject jsonObject = new JSONObject();

        jsonObject.put("logisticNo", iReceiveGoodAddSapView.getReceiptNo());//送货单号
        HttpRequest.postString(ApiServer.GetScannedAndUnRcvQty, jsonObject)
                .subscribe(new BaseObserver<String>(iReceiveGoodAddSapView) {

                    @Override
                    protected void onSucceesBaseBean(String body) {
                        switch (type){

                        }
                        JSONObject jsonObject = JSONObject.parseObject(body);
                        iReceiveGoodAddSapView.showScannedAndUnRcvQty(jsonObject.getString("scanedQty"),jsonObject.getString("unRcvQty"));
                    }

                    @Override
                    protected void onCodeError(ResponseBaseBean t) {
                        super.onCodeError(t);
                    }
                });
    }
}
