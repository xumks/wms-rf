package com.jdkukarf.presenter;

import android.app.Activity;
import android.text.TextUtils;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.jdkukarf.R;
import com.jdkukarf.model.api.ApiServer;
import com.jdkukarf.model.entity.SerialDetailEntity;
import com.jdkukarf.model.util.Utils;
import com.jdkukarf.model.util.okgohttp.BaseObserver;
import com.jdkukarf.model.util.okgohttp.HttpRequest;
import com.jdkukarf.model.util.okgohttp.ResponseBaseBean;
import com.jdkukarf.ui.activity.workbench.stock.PalletChangeActivity;
import com.jdkukarf.view.IPalletChangeAddView;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 商品加入业务处理层
 */

public class PalletChangeAddPresenter extends BasePresenter {

    private IPalletChangeAddView iPalletChangeAddView;
    private int type;
    private String trayCode;
    private String logisticNo;
    private List<String> serailNos;

    public PalletChangeAddPresenter(IPalletChangeAddView iPalletChangeAddView) {
        this.iPalletChangeAddView = iPalletChangeAddView;
    }

    //通过传递的code值判断页面标题
    public String setToolBarTitle(Activity activity, String key) {
        type = Integer.parseInt(activity.getIntent().getStringExtra(key));
        trayCode = activity.getIntent().getStringExtra("trayCode");
        logisticNo = activity.getIntent().getStringExtra("logisticNo");
        iPalletChangeAddView.setLoadingNo(logisticNo);
        iPalletChangeAddView.setPalletCode(trayCode);
        serailNos = new ArrayList<>();
        switch (type) {
            case PalletChangeActivity.CODE_100: {
                return activity.getResources().getString(R.string.joinGoods);
            }
            case PalletChangeActivity.CODE_200: {
                iPalletChangeAddView.setCountText(R.string.delCount);
                return activity.getResources().getString(R.string.remove_goods);
            }
            default:
                return "";
        }
    }

    public void checkTraying() {
        //序列号收集加入方法
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("serailNo", iPalletChangeAddView.getSerialNumber());//序列号
        jsonObject.put("trayCode", trayCode); //托盘码
        jsonObject.put("logisticNo", logisticNo); //装载号

        if (type == PalletChangeActivity.CODE_100) {
            jsonObject.put("operation", "add");
        } else if (type == PalletChangeActivity.CODE_200) {
            jsonObject.put("operation", "remove");
        }

        HttpRequest.postString(ApiServer.WMSRF_DC_CheckTraying, jsonObject)
                .subscribe(new BaseObserver<String>(iPalletChangeAddView) {

                    @Override
                    protected void onSucceesBaseBean(String body) {
                        JSONObject jsonObject = JSONObject.parseObject(body);
                        serailNos.add(jsonObject.getString("realSerailNo"));
                        iPalletChangeAddView.setAdapter(jsonObject.getString("realSerailNo"));
                    }

                    @Override
                    protected void onCodeError(ResponseBaseBean t) {
                        super.onCodeError(t);
                        iPalletChangeAddView.playErrorSoundPool();
                    }
                });
    }

    /**
     * 提交方法
     */
    public void submit() {
        switch (type) {
            case PalletChangeActivity.CODE_100:
                addOrCollectionComfire();
                break;
            case PalletChangeActivity.CODE_200:
                delComfire();
                break;
        }
    }

    /**
     * 序列号确认方法(序列号加入和收集方法)
     * asnNo ;  //单号
     * flage ;    //固定”Y”
     * traceId ;   //不传
     * serialNos ;  //取扫描序列号的list集合
     */

    public void addOrCollectionComfire() {
        if (iPalletChangeAddView.getAdapterData().size() == 0) {
            iPalletChangeAddView.showMsg(R.string.SerialNumberListCannotBeEmpty);
            return;
        }
        JSONArray jsonArray = new JSONArray();
        for (Object item : iPalletChangeAddView.getAdapterData()) {
            if (item instanceof String) {
                jsonArray.add(item);
            }
        }

        JSONObject jsonObject = new JSONObject();
        jsonObject.put("logisticNo", logisticNo); //装载号
        jsonObject.put("trayCode", trayCode);//托盘码
        jsonObject.put("serailNos", jsonArray);
        HttpRequest.postString(ApiServer.WMSRF_DC_updateTraceId, jsonObject)
                .subscribe(new BaseObserver<String>(iPalletChangeAddView) {

                    @Override
                    protected void onSucceesBaseBean(String body) {
                        iPalletChangeAddView.showMsg(JSON.parseObject(body).getString("returnMessage"));
                        iPalletChangeAddView.clearAdapter();//清除界面数据
                    }

                });
    }

    /**
     * 序列号剔除确认方法
     */
    public void delComfire() {
        if (iPalletChangeAddView.getAdapterData().size() == 0) {
            iPalletChangeAddView.showMsg(R.string.SerialNumberListCannotBeEmpty);
            return;
        }

        JSONArray jsonArray = new JSONArray();
        for (Object item : iPalletChangeAddView.getAdapterData()) {
            if (item instanceof String) {
                jsonArray.add(item);
            }
        }

        JSONObject jsonObject = new JSONObject();
        jsonObject.put("logisticNo", logisticNo); //装载号
        jsonObject.put("trayCode", trayCode);//托盘码
        jsonObject.put("serailNos", jsonArray);        //序列号列表
        HttpRequest.postString(ApiServer.WMSRF_DC_clearTraceId, jsonObject)
                .subscribe(new BaseObserver<String>(iPalletChangeAddView) {

                    @Override
                    protected void onSucceesBaseBean(String body) {
                        iPalletChangeAddView.showMsg(JSON.parseObject(body).getString("returnMessage"));
                        iPalletChangeAddView.clearAdapter();      //清除界面数据
                    }

                });

    }

    /**
     * 设置扫描值到editText上
     */
    public void setScanValue() {
        if (type == PalletChangeActivity.CODE_100 || type == PalletChangeActivity.CODE_200) {
            if (iPalletChangeAddView.getSerialNumberFocused()) {
                iPalletChangeAddView.setAdapterData();           //采集方法序列号添加方法
            }
        }
    }

}
