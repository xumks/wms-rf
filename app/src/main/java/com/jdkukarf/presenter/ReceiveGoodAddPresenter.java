package com.jdkukarf.presenter;

import android.app.Activity;
import android.text.TextUtils;
import android.view.View;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.JSON;
import com.jdkukarf.R;
import com.jdkukarf.model.api.ApiServer;
import com.jdkukarf.model.entity.ReceiveGoodEntity;
import com.jdkukarf.model.entity.SerialDetailEntity;
import com.jdkukarf.model.util.Utils;
import com.jdkukarf.model.util.okgohttp.BaseObserver;
import com.jdkukarf.model.util.okgohttp.HttpRequest;
import com.jdkukarf.model.util.okgohttp.ResponseBaseBean;
import com.jdkukarf.ui.activity.workbench.goods.ReceiveGoodActivity;
import com.jdkukarf.view.IReceiveGoodAddView;

import java.util.HashMap;
import java.util.Map;

/**
 * Created by 89005386 on 2019/1/2.
 * 序列号加入业务处理层
 */

public class ReceiveGoodAddPresenter extends BasePresenter {

    private IReceiveGoodAddView iReceiveGoodAddView;
    private ReceiveGoodEntity entity;
    private int type;
    private Map<String, String> map;

    public ReceiveGoodAddPresenter(IReceiveGoodAddView iReceiveGoodAddView) {
        this.iReceiveGoodAddView = iReceiveGoodAddView;
        map = new HashMap<>();
    }

    //通过传递的code值判断页面标题
    public String setToolBarTitle(Activity activity, String key) {
        type = Integer.parseInt(activity.getIntent().getStringExtra(key));
        String data = activity.getIntent().getStringExtra(ReceiveGoodActivity.RECEIVE_ENTITY);
        entity = JSON.parseObject(data, ReceiveGoodEntity.class);
        switch (type) {
            case ReceiveGoodActivity.CODE_100: {
                iReceiveGoodAddView.setTrackNoFocusable(false);
                return activity.getResources().getString(R.string.num_add);
            }
            case ReceiveGoodActivity.CODE_200: {
                iReceiveGoodAddView.setPalletLayoutVisibility(View.GONE);
                iReceiveGoodAddView.setTrackNoLayoutVisibility(View.GONE);
                iReceiveGoodAddView.setCountText(R.string.delCount);
                return activity.getResources().getString(R.string.num_remove);
            }
            case ReceiveGoodActivity.CODE_300: {
                iReceiveGoodAddView.setPalletText(R.string.warehouseBill);
                iReceiveGoodAddView.setCountText(R.string.palletCount);
                iReceiveGoodAddView.setPalletFocusable(false);              //采集模式下不可编辑
                iReceiveGoodAddView.setPallet(entity.getAsnNo());       //入库单号

                // 是否扫描托盘码参数为Y，跟踪号可输入
                if(TextUtils.equals("Y",entity.getIsScanPallet())){
                    iReceiveGoodAddView.setTrackNoFocusable(true);
                    iReceiveGoodAddView.getTrackNoFocused();
                    iReceiveGoodAddView.setScanPallet(entity.getIsScanPallet());
                }else{
                    iReceiveGoodAddView.setTrackNoFocusable(false);             //采集模式下不可编辑
                    iReceiveGoodAddView.setTrackNo(entity.getTraceId());    //跟踪号
                }
                iReceiveGoodAddView.setCheckBoxVisibility(View.VISIBLE);
                return activity.getResources().getString(R.string.num_collection);
            }
            default:
                return "";
        }
    }

    //通过识别托盘查询跟踪单号 hasFocus是获取到焦点
    public void queryTrackNo(boolean hasFocus) {
        if (!hasFocus) {
            if (TextUtils.isEmpty(iReceiveGoodAddView.getPallet())) {
                iReceiveGoodAddView.showMsg(R.string.TrayRecognitionEmpty);
                return;
            }
            if (entity != null && TextUtils.isEmpty(entity.getAsnNo())) {
                iReceiveGoodAddView.showMsg(R.string.WarehouseReceiptNumberNotEmpty);
                return;
            }
            JSONObject jsonObject = new JSONObject();
            jsonObject.put("asnNo", entity.getAsnNo());//入库单号
            jsonObject.put("serialNo", iReceiveGoodAddView.getPallet());        //识别托盘
            HttpRequest.postString(ApiServer.WMSRF_RC_QuerytraceIdByAsnNoAndSerialNo, jsonObject)
                    .subscribe(new BaseObserver<String>(iReceiveGoodAddView) {

                        @Override
                        protected void onSucceesBaseBean(String body) {
                            JSONObject jsonObject = JSON.parseObject(body);
                            SerialDetailEntity entity = JSONObject.parseObject(
                                    jsonObject.getString("serialDetail"), SerialDetailEntity.class);
                            entity.setTraceId(entity.getTraceId()); //跟踪号
                            iReceiveGoodAddView.setTrackNo(entity.getTraceId());
                            iReceiveGoodAddView.showMsg(JSON.parseObject(body).getString("returnMessage"));
                        }


                        @Override
                        protected void onCodeError(ResponseBaseBean t) {
                            iReceiveGoodAddView.setPallet("");
                            iReceiveGoodAddView.showMsg(R.string.PleaseScanBarcodeOfGeneratedPallet);
                        }
                    });

        }
    }

    public void getWMSRF_RC_QuerySerialByAsnNoAndSerialNo() {
        //序列号收集加入方法
        String productNo = map.get("skuCode");        //商品编码
        JSONObject jsonObject = new JSONObject();
        if (type == ReceiveGoodActivity.CODE_100) {
            jsonObject.put("asnNo", entity.getAsnNo()); //入库单号
            jsonObject.put("flage", "N");
        } else if (type == ReceiveGoodActivity.CODE_200) {
            jsonObject.put("asnNo", entity.getAsnNo()); //入库单号
            jsonObject.put("flage", "Y");
        } else if (type == ReceiveGoodActivity.CODE_300) {
            jsonObject.put("asnNo", iReceiveGoodAddView.getPallet()); //入库单号
            jsonObject.put("flage", "N");
        }
        jsonObject.put("serialNo", Utils.getSerialNum(iReceiveGoodAddView.getSerialNumber()));//序列号
        jsonObject.put("isMix", "CheckQty");
        jsonObject.put("skuCode", productNo);                    //商品编码
        HttpRequest.postString(ApiServer.WMSRF_RC_QuerySerialByAsnNoAndSerialNo, jsonObject)
                .subscribe(new BaseObserver<String>(iReceiveGoodAddView) {

                    @Override
                    protected void onSucceesBaseBean(String body) {
                        JSONObject jsonObject = JSONObject.parseObject(body);
                        SerialDetailEntity entity = JSONObject.parseObject(jsonObject.getString("serialDetail"), SerialDetailEntity.class);
                        entity.setTraceId(iReceiveGoodAddView.getTrackNo());             //跟踪号
                        if (entity.getWeight() == null || String.valueOf(entity.getWeight()) == "") {
                            entity.setWeight(Double.parseDouble("0.0"));
                        }
                        if (type == ReceiveGoodActivity.CODE_300) {      //序列采集
                            entity.setProjectId("1");
                        }
                        entity.setWeight(Double.parseDouble((String.valueOf(entity.getWeight()) == "") ? "0.0" : String.valueOf(entity.getWeight())));
                        entity.setLotNum(TextUtils.isEmpty(Utils.getLotNum(iReceiveGoodAddView.getSerialNumber())) ? entity.getLotNum() : Utils.getLotNum(iReceiveGoodAddView.getSerialNumber()));
                        entity.setModelNo(TextUtils.isEmpty(Utils.getModelNo(iReceiveGoodAddView.getSerialNumber())) ? entity.getModelNo() : Utils.getModelNo(iReceiveGoodAddView.getSerialNumber()));
                        iReceiveGoodAddView.setAdapter(entity);
                    }

                    @Override
                    protected void onCodeError(ResponseBaseBean t) {
                        super.onCodeError(t);
                        iReceiveGoodAddView.playErrorSoundPool();
                    }
                });
    }

    /**
     * 提交方法
     */
    public void submit() {
        switch (type) {
            case ReceiveGoodActivity.CODE_100:
                addOrCollectionComfire();
                break;
            case ReceiveGoodActivity.CODE_300:
                judgeSkuCodeCommon();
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

    public void judgeSkuCodeCommon() {
        if (iReceiveGoodAddView.getAdapterData().size() == 0) {
            iReceiveGoodAddView.showMsg(R.string.SerialNumberListCannotBeEmpty);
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
        jsonObject.put("serialNos", iReceiveGoodAddView.getAdapterData());
        HttpRequest.postString(ApiServer.WMSRF_RC_TraceIDValidate, jsonObject)
                .subscribe(new BaseObserver<String>(iReceiveGoodAddView) {

                    @Override
                    protected void onSucceesBaseBean(String body) {
                        addOrCollectionComfire();
                    }

                    @Override
                    protected void onCodeError(ResponseBaseBean t) {
                        if (t.getReturnCode()==2){
                            iReceiveGoodAddView.showAddConfirmDialog();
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

    public void addOrCollectionComfire() {
        if (iReceiveGoodAddView.getAdapterData().size() == 0) {
            iReceiveGoodAddView.showMsg(R.string.SerialNumberListCannotBeEmpty);
            return;
        }
        JSONObject jsonObject = new JSONObject();
        if (type == ReceiveGoodActivity.CODE_100) {
            jsonObject.put("asnNo", entity.getAsnNo());                  //入库单号
        } else if (type == ReceiveGoodActivity.CODE_300) {
            jsonObject.put("asnNo", iReceiveGoodAddView.getPallet()); //入库单号
        }
        jsonObject.put("flage", "Y");
        jsonObject.put("traceId", "");
        jsonObject.put("serialNos", iReceiveGoodAddView.getAdapterData());
        jsonObject.put("scanPallet", entity.getIsScanPallet());
        HttpRequest.postString(ApiServer.WMSRF_RC_CreateSerialByAsnNoAndSerialNo, jsonObject)
                .subscribe(new BaseObserver<String>(iReceiveGoodAddView) {

                    @Override
                    protected void onSucceesBaseBean(String body) {
                        //扫描托盘码收货，不自动填充跟踪号
                        if(TextUtils.equals("Y",entity.getIsScanPallet())){
                            iReceiveGoodAddView.setTrackNo("");
                        }else{
                            iReceiveGoodAddView.setTrackNo(JSON.parseObject(body).getString("traceId"));//新的跟踪单号
                        }
                        iReceiveGoodAddView.showMsg(JSON.parseObject(body).getString("returnMessage"));
                        iReceiveGoodAddView.clearAdapter();//清除界面数据
                    }

                });
    }

    /**
     * 序列号剔除确认方法
     */
    public void delComfire() {
        if (iReceiveGoodAddView.getAdapterData().size() == 0) {
            iReceiveGoodAddView.showMsg(R.string.SerialNumberListCannotBeEmpty);
            return;
        }

        JSONArray jsonArray = new JSONArray();
        for (Object item : iReceiveGoodAddView.getAdapterData()) {
            if (item instanceof SerialDetailEntity) {
                jsonArray.add(((SerialDetailEntity) item).getSerialNo());
            }
        }

        JSONObject jsonObject = new JSONObject();
        jsonObject.put("asnNo", entity.getAsnNo()); //入库单号
        jsonObject.put("serialNos", jsonArray);        //序列号列表
        HttpRequest.postString(ApiServer.WMSRF_RC_RemoveSerialByAsnNoAndSerialNo, jsonObject)
                .subscribe(new BaseObserver<String>(iReceiveGoodAddView) {

                    @Override
                    protected void onSucceesBaseBean(String body) {
                        iReceiveGoodAddView.showMsg(JSON.parseObject(body).getString("returnMessage"));
                        iReceiveGoodAddView.clearAdapter();      //清除界面数据
                    }

                });

    }

    /***
     *序列号收集收货确认
     */
    public void receiveSubmit() {
        String trackNo = entity.getAsnNo();
        if (TextUtils.isEmpty(trackNo)) {
            iReceiveGoodAddView.showMsg(R.string.WarehouseReceiptNumberNotEmpty);
            return;
        }
        JSONObject jsonObject = new JSONObject();
        if (type == ReceiveGoodActivity.CODE_100 || type == ReceiveGoodActivity.CODE_200) {
            jsonObject.put("asnNo", entity.getAsnNo()); //入库单号
        } else if (type == ReceiveGoodActivity.CODE_300) {
            jsonObject.put("asnNo", iReceiveGoodAddView.getPallet()); //入库单号
        }
        HttpRequest.postString(ApiServer.WMSRF_RC_RecevingByAsnNo, jsonObject)
                .subscribe(new BaseObserver<String>(iReceiveGoodAddView) {

                    @Override
                    protected void onSucceesBaseBean(String body) {
                        iReceiveGoodAddView.showMsg(JSON.parseObject(body).getString("returnMessage"));
                    }

                });
    }

    /**
     * 设置扫描值到editText上
     */
    public void setScanValue() {
        if (type == ReceiveGoodActivity.CODE_100) {
            if (iReceiveGoodAddView.getPalletFocused()) {
                iReceiveGoodAddView.setPallet(Utils.getSerialNum(iReceiveGoodAddView.getPallet()));
                queryTrackNo(false);
                iReceiveGoodAddView.requestFocus();
            } else if (iReceiveGoodAddView.getSerialNumberFocused()) {
                boolean isEqual = TextUtils.equals(iReceiveGoodAddView.getSerialNumber(), Utils.getProductCode(iReceiveGoodAddView.getSerialNumber()));
                map.put("skuCode", isEqual ? "" : Utils.getProductCode(iReceiveGoodAddView.getSerialNumber()));
                iReceiveGoodAddView.setAdapterData();           //采集方法序列号添加方法
            }
        } else if (type == ReceiveGoodActivity.CODE_200 || type == ReceiveGoodActivity.CODE_300) {
            if (iReceiveGoodAddView.getSerialNumberFocused()) {
                boolean isEqual = TextUtils.equals(iReceiveGoodAddView.getSerialNumber(), Utils.getProductCode(iReceiveGoodAddView.getSerialNumber()));
                map.put("skuCode", isEqual ? "" : Utils.getProductCode(iReceiveGoodAddView.getSerialNumber()));
                iReceiveGoodAddView.setAdapterData();           //采集方法序列号添加方法
            }
        }
    }

    /**
     * 通过送货单查询已收、未收
     */
    public void getScannedAndUnRcvQty(String logisticNo) {
        if (TextUtils.isEmpty(logisticNo)) {
            iReceiveGoodAddView.showMsg(R.string.DeliveryOrderNumberNotEmpty);
            return;
        }

        JSONObject jsonObject = new JSONObject();

        jsonObject.put("logisticNo", logisticNo);//送货单号
        HttpRequest.postString(ApiServer.GetScannedAndUnRcvQty, jsonObject)
                .subscribe(new BaseObserver<String>(iReceiveGoodAddView) {

                    @Override
                    protected void onSucceesBaseBean(String body) {
                        JSONObject jsonObject = JSONObject.parseObject(body);
                        iReceiveGoodAddView.showScannedAndUnRcvQty(jsonObject.getString("scanedQty"),jsonObject.getString("unRcvQty"));
                    }

                    @Override
                    protected void onCodeError(ResponseBaseBean t) {
                        super.onCodeError(t);
                    }
                });
    }
}
