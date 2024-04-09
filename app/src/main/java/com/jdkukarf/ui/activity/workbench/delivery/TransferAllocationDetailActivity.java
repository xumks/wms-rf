package com.jdkukarf.ui.activity.workbench.delivery;

import android.annotation.SuppressLint;
import android.text.TextUtils;
import android.view.KeyEvent;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.Button;
import android.widget.TextView;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.jakewharton.rxbinding2.view.RxView;
import com.jdkukarf.R;
import com.jdkukarf.global.Constants;
import com.jdkukarf.model.base.BaseActivity;
import com.jdkukarf.model.entity.DataEntity;
import com.jdkukarf.model.util.Utils;
import com.jdkukarf.presenter.TransferAllocationDetailPresenter;
import com.jdkukarf.ui.activity.workbench.allocation.TransferAllocationSelectActivity;
import com.jdkukarf.view.ITransferAllocationDetailView;
import com.jdkukarf.widget.CleanEditText;

import java.util.concurrent.TimeUnit;

import butterknife.BindView;
import butterknife.OnClick;
import io.reactivex.functions.Consumer;

public class TransferAllocationDetailActivity extends BaseActivity implements ITransferAllocationDetailView {

    @BindView(R.id.tv_loadingNo)
    TextView tv_loadingNo;//装载号
    @BindView(R.id.serialNo)
    CleanEditText serialNo; //序列号
    @BindView(R.id.query)
    Button query;//查看按钮
    @BindView(R.id.tv_item)
    TextView tv_item; //是否套件
    @BindView(R.id.tv_item_no)
    TextView tv_item_no; //套件数量
    @BindView(R.id.tv_sku_code)
    TextView tv_sku_code; //料号
    @BindView(R.id.tv_loc_code)
    TextView tv_loc_code; //库位
    @BindView(R.id.tv_designation)
    TextView tv_designation; //番号
    @BindView(R.id.tv_specs)
    TextView tv_specs; //规格
    @BindView(R.id.tv_skuNo)
    TextView tv_skuNo; //货号
    @BindView(R.id.tv_match)
    TextView tv_match; //是否匹配
    @BindView(R.id.btn_confirm)
    Button btn_confirm;

    @BindView(R.id.tv_item_scan_no)
    TextView tv_item_scan_no; //已扫描数

    private String logisticNo;
    private JSONObject data = null;

    private TransferAllocationDetailPresenter transferAllocationDetailPresenter;
    @Override
    protected int initContentView() {
        return R.layout.activity_transfer_allocation_detail;
    }

    @Override
    protected void initView() {
        setToolBarTitle(getString(R.string.InboundAllocation));

        logisticNo = getIntent().getStringExtra("logisticNo");
        tv_loadingNo.setText(logisticNo);
    }

    @Override
    protected void initData() {
        transferAllocationDetailPresenter = new TransferAllocationDetailPresenter(this);
    }

    @SuppressLint("CheckResult")
    @Override
    protected void setListener() {
        RxView.clicks(btn_confirm)
                .throttleFirst(1, TimeUnit.SECONDS)
                .subscribe(new Consumer<Object>() {
                    @Override
                    public void accept(Object o) throws Exception {
                        transferAllocationDetailPresenter.WMSRF_RF_TransferInAllocation();
                        RequestFocus();
                    }
                });

        //RF扫描调用事件
        serialNo.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override
            public boolean onEditorAction(TextView textView, int i, KeyEvent keyEvent) {
                if (i == EditorInfo.IME_ACTION_UNSPECIFIED || i == EditorInfo.IME_ACTION_DONE) {
//                    transferAllocationDetailPresenter.WMSRF_RF_QuerySoSku();
                    // 扫描-分配-拣货-结单
                    transferAllocationDetailPresenter.rfInAllocationScan();
                }
                return false;
            }
        });
    }


    @OnClick({R.id.query})
    void onClick(View v) {
        switch (v.getId()) {
            case R.id.query://查看（只能看，不能点，所以onActivityResult代码无效）
                transferAllocationDetailPresenter.query();
                break;
        }
    }

    @Override
    public JSONObject getDataRequest() {
        if (TextUtils.isEmpty(getSerialNo())){
            showMsg(R.string.PleaseScanOrEnterSerialNumber);
            return null;
        }
        JSONObject params = new JSONObject();
        params.put("skuCode",Utils.getProductCode(getSerialNo()));
        params.put("logisticNo",logisticNo);
        boolean isEqual = TextUtils.equals(getSerialNo(),Utils.getProductCode(getSerialNo()));
        params.put("serialNo",isEqual?"":Utils.getSerialNum(getSerialNo()));
        params.put("whCode",getProjectId());
        params.put("modelNo",Utils.getModelNo(getSerialNo()));
        return params;
    }

    @Override
    public void showData(JSONObject data) {
        this.data = data;
        btn_confirm.setEnabled(false);
        if (data!=null) {
            if (data.get("isKitting") == null){
                tv_item.setText("");
            }else{
                tv_item.setText(TextUtils.equals("Y",data.get("isKitting").toString())?"是":"否");
            }

            tv_item_no.setText(getScanData(data,"boomNum"));
            tv_designation.setText(getScanData(data,"lotAtt05"));
            tv_specs.setText(getScanData(data,"def5"));
            tv_skuNo.setText(getScanData(data,"def4"));
            tv_match.setText(getScanData(data,"isMatch"));

            btn_confirm.setEnabled(TextUtils.equals("是",getScanData(data,"isMatch")));
        }else{
            serialNo.setText("");
            tv_item.setText("");
            tv_item_no.setText("");
            tv_designation.setText("");
            tv_specs.setText("");
            tv_skuNo.setText("");
            tv_match.setText("");
        }
    }
    @Override
    public void showDataNew(JSONObject res) {
        this.data = res.getJSONObject("querySoSkuBean");
        btn_confirm.setEnabled(false);
        if (data!=null && 0 == res.getIntValue("returnCode")) {
            if (data.get("isKitting") == null){
                tv_item.setText("");
            }else{
                tv_item.setText(TextUtils.equals("Y",data.get("isKitting").toString())?"是":"否");
            }

            tv_item_no.setText(getScanData(data,"boomNum"));
            tv_designation.setText(getScanData(data,"lotAtt05"));
            tv_specs.setText(getScanData(data,"def5"));
            tv_skuNo.setText(getScanData(data,"def4"));
            tv_match.setText(getScanData(data,"isMatch"));
            tv_sku_code.setText(getScanData(data,"skuCode"));
            tv_loc_code.setText(getScanData(data,"locCode"));

            btn_confirm.setEnabled(TextUtils.equals("是",getScanData(data,"isMatch")));
            // 提示音
            if (TextUtils.equals("是",getScanData(data,"isMatch"))) {
                showMsg("分配拣货成功!");
                playSuccessfulSoundPool();
                if (TextUtils.isEmpty(tv_item_scan_no.getText())) {
                    tv_item_scan_no.setText("1");
                } else {
                    tv_item_scan_no.setText((Integer.valueOf(tv_item_scan_no.getText().toString()).intValue() + 1) + "");
                }
            } else {
                showMsg(res.getString("returnMessage"));
                playErrorSoundPool();
            }
        }else{
            serialNo.setText("");
            tv_item.setText("");
            tv_item_no.setText("");
            tv_designation.setText("");
            tv_specs.setText("");
            tv_skuNo.setText("");
            tv_match.setText("");
            tv_sku_code.setText("");
            tv_loc_code.setText("");
            showMsg(res.getString("returnMessage"));
            playErrorSoundPool();
        }
    }

    public void playErrorSound() {
        playErrorSoundPool();
    }

    @Override
    public JSONObject getConfirmRequest() {
        if (data == null){
            showMsg(R.string.PleaseScanOrEnterSerialNumber);
            return null;
        }

        JSONObject params = new JSONObject();
        params.put("parentSkuCode",getScanData(data,"parentSkuCode"));
        params.put("logisticNo",getScanData(data,"logisticNo"));
        params.put("soNo",getScanData(data,"soNo"));
        params.put("lotAtt05",getScanData(data,"lotAtt05"));
        params.put("parentSerialNo",getScanData(data,"parentSerialNo"));
        params.put("ownerCode",getScanData(data,"ownerCode"));
        params.put("projectId",getScanData(data,"projectId"));
        params.put("kittingType",getScanData(data,"kittingType"));
        params.put("isKitting",getScanData(data,"isKitting"));
        params.put("skuCode",getScanData(data,"skuCode"));
        return params;
    }


    public void RequestFocus() {
        serialNo.postDelayed(new Runnable() {
            @Override
            public void run() {
                serialNo.clearFocus();
                serialNo.requestFocus();
            }
        }, 200);
    }

    public String getSerialNo() {
        return serialNo.getText().toString().trim();
    }

    public String getProjectId() {
        DataEntity dataEntity = JSON.parseObject(Utils.getStringValue(getApplicationContext(), Constants.USER), DataEntity.class);
        return dataEntity.getDefaultWareHouseCode();
    }

    private String getScanData(JSONObject data,String paramsName){
        String str = "";
        if (data.get(paramsName) != null){
            str = data.get(paramsName).toString();
        }
        return str;
    }

    @Override
    public boolean isPlaySoundPool() {
        return true;
    }



    @Override
    public void showUnAllocData(JSONObject data) {
        if (data != null) {
            if (data.getIntValue("returnCode") != 0) {
                showMsg(data.getString("returnMessage"));
                return;
            }
            JSONArray array = data.getJSONArray("returnData");
            if (array != null) {
                Constants.BIGDATA = JSON.toJSONString(array);
            } else {
                Constants.BIGDATA = "";
            }
        } else {
            Constants.BIGDATA = "";
        }
        Utils.start_ActivityForResult(this, TransferAllocationSelectActivity.class, Constants.INVENTORY_CODE);
    }

    @Override
    public JSONObject getUnAllocationRequest() {
        JSONObject params = new JSONObject();
        params.put("logisticNo",logisticNo);
        return params;
    }
}
