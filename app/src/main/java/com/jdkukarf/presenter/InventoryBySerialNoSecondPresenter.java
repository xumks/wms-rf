package com.jdkukarf.presenter;

import android.content.Context;
import android.content.DialogInterface;
import android.text.TextUtils;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.jdkukarf.R;
import com.jdkukarf.view.interfaces.AlertDialogListener;
import com.jdkukarf.model.api.ApiServer;
import com.jdkukarf.model.entity.TaskContSerialDetailEntity;
import com.jdkukarf.model.util.Utils;
import com.jdkukarf.model.util.okgohttp.BaseObserver;
import com.jdkukarf.model.util.okgohttp.HttpRequest;
import com.jdkukarf.view.IInventBySerialNoSecondView;

import java.util.List;

public class InventoryBySerialNoSecondPresenter extends BasePresenter implements AlertDialogListener {

    private String skuCode = "";                  //商品编码
    private IInventBySerialNoSecondView iInventBySerialNoSecondView;
    private JSONObject obj;
    private Context context;
    private Utils utils;

    public InventoryBySerialNoSecondPresenter(Context context, IInventBySerialNoSecondView iInventBySerialNoSecondView) {
        this.iInventBySerialNoSecondView = iInventBySerialNoSecondView;
        this.context = context;
        utils = new Utils();
        utils.setDialogListener(this);
    }

    public void confirmInventory() {
        String countNo = iInventBySerialNoSecondView.getCountNo();
        String locCode = iInventBySerialNoSecondView.getLocCode();
        List<TaskContSerialDetailEntity> serialDetail = iInventBySerialNoSecondView.getInventoryDetailList();
        //TODO 判断 serialDetail 是否盘点完成

        JSONObject jsonObject = new JSONObject();
        jsonObject.put("countNo", countNo);
        jsonObject.put("locCode", locCode);
        jsonObject.put("serialDetail", serialDetail);
        HttpRequest.postString(ApiServer.saveTaskCountSerial, jsonObject)
                .subscribe(new BaseObserver<String>(iInventBySerialNoSecondView) {

                    @Override
                    protected void onSucceesBaseBean(String body) {
                        iInventBySerialNoSecondView.finish();
                        //TODO 执行成功 清除数据? 返回初始页面?
                    }

                });
    }

    public void querySerialDetailList(String countNo, String locCode) {
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("countNo", countNo);
        jsonObject.put("locCode", locCode);
        HttpRequest.postString(ApiServer.queryTaskCountSerialDetail, jsonObject)
                .subscribe(new BaseObserver<String>(iInventBySerialNoSecondView) {

                    @Override
                    protected void onSucceesBaseBean(String body) {
                        //TODO 查询数据详情
                        iInventBySerialNoSecondView.setCountQty(JSON.parseObject(body).getString("countQty"));
                        List<TaskContSerialDetailEntity> setSerialDetailList = JSON.parseArray(
                                JSON.parseObject(body).getString("serialDetailResponse"), TaskContSerialDetailEntity.class);
                        iInventBySerialNoSecondView.setSerialDetailList(setSerialDetailList);

                    }
                });

    }

    public void checkSerialNo(String serialNo) {
        String countNo = iInventBySerialNoSecondView.getCountNo();
        String locCode = iInventBySerialNoSecondView.getLocCode();
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("countNo", countNo);
        jsonObject.put("skuCode", skuCode);
        jsonObject.put("localCode", locCode);
        jsonObject.put("serialNo", serialNo);
        HttpRequest.postString(ApiServer.checkInvSerial, jsonObject)
                .subscribe(new BaseObserver<String>(iInventBySerialNoSecondView) {

                    @Override
                    protected void onSucceesBaseBean(String body) {
                        JSONObject jsonObject = JSONObject.parseObject(body);
                        obj = jsonObject;
                        String returnMessage = jsonObject.getString("returnMessage");
                        String returnCode = jsonObject.getString("returnCode");
                        if (returnCode.equals("3")) { //盘盈
                            //TODO 匹配时是否会返回商品参数?
                            //需要将商品添加到已盘点的商品列表中
                            //需要显示盘盈按钮为可选可点击,但不实际触发事件,用于指示有商品盘盈
                            iInventBySerialNoSecondView.setBtn_profitEnabled(true);
                            Utils utils = new Utils();
                            utils.setDialogListener((AlertDialogListener) context);
                            utils.showAlertDialog(context, iInventBySerialNoSecondView.getMsg(R.string.info_text), iInventBySerialNoSecondView.getMsg(R.string.InventorySurplusConfirmation), iInventBySerialNoSecondView.getMsg(R.string.Is), iInventBySerialNoSecondView.getMsg(R.string.No), R.id.btn_confirmSerial);
//                            iInventBySerialNoSecondView.showMsg(returnMessage);
                        } else {
                            addData(jsonObject);
                            iInventBySerialNoSecondView.showMsg(returnMessage);
                        }
                        //不管什么情形有数据返回, 都添加到已盘数据,需要将商品添加到已盘点的商品列表中
                    }

                });

    }

    //添加数据
    public void addData(JSONObject jsonObject) {
        TaskContSerialDetailEntity entity = new TaskContSerialDetailEntity();
        String countResult = jsonObject.getString("countResult"); //盘点任务序列ID
        String def4 = jsonObject.getString("def4");           //货号
        String locCode = jsonObject.getString("locCode");     //库位
        String lotNum = jsonObject.getString("lotNum");       //批次号
        String ownerCode = jsonObject.getString("ownerCode");//货主编号
        String serialNo = jsonObject.getString("serialNo");  //序列号
        String skuCode = jsonObject.getString("skuCode");    //商品编号
        String traceId = jsonObject.getString("traceId");    //跟踪号

        if (TextUtils.isEmpty(countResult) && jsonObject.getString("returnCode").equals("3")) {
            countResult = "PROFIT";
        }
        entity.setCountResult(countResult);
        entity.setDef4(def4);
        if (TextUtils.isEmpty(locCode)) {
            locCode = iInventBySerialNoSecondView.getLocCode();
        }
        entity.setLocCode(locCode);
        entity.setLotNum(lotNum);
        entity.setOwnerCode(ownerCode);
        if (TextUtils.isEmpty(serialNo)) {
            serialNo = Utils.getSerialNum(iInventBySerialNoSecondView.getSerialNo());
        }
        entity.setSerialNo(serialNo);
        entity.setSkuCode(skuCode);
        if (TextUtils.isEmpty(traceId)) {
            traceId = "*";
        }
        entity.setTraceId(traceId);
        iInventBySerialNoSecondView.addToInventoryList(entity);
    }


    /**
     * 设置
     */
    public void setScanValue() {
        skuCode = Utils.getProductCode(iInventBySerialNoSecondView.getSerialNo());
    }

    @Override
    public void comfire(int id, DialogInterface dialog) {
        addData(obj);
        dialog.dismiss();
    }

    @Override
    public void cancle(int id, DialogInterface dialog) {
        dialog.dismiss();
    }
}
