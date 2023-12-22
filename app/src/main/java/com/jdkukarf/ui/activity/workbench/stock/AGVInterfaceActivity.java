package com.jdkukarf.ui.activity.workbench.stock;

import android.text.TextUtils;
import android.view.KeyEvent;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import com.alibaba.fastjson.JSONObject;
import com.jdkukarf.R;
import com.jdkukarf.global.App;
import com.jdkukarf.model.base.BaseActivity;
import com.jdkukarf.model.entity.QueryTrayingResponseEntity;
import com.jdkukarf.model.util.Utils;
import com.jdkukarf.presenter.AGVInterfacePresenter;
import com.jdkukarf.view.IAGVInterfaceView;
import com.jdkukarf.widget.CleanEditText;

import butterknife.BindView;
import butterknife.OnClick;

/**
 * Description:托盘移动
 */
public class AGVInterfaceActivity extends BaseActivity implements IAGVInterfaceView {

    @BindView(R.id.et_serial_no)
    CleanEditText etSerialNo; //序列号

    @BindView(R.id.et_pallet_code)
    CleanEditText etPalletCode; //托盘码

    @BindView(R.id.et_inter_code)
    CleanEditText etInterCode; //
    @BindView(R.id.et_recommend_location)
    TextView etRecommendLocation; //库位

    @BindView(R.id.et_current_floor)
    TextView etCurrentFloor;

    @BindView(R.id.btn_inter_query)
    Button btn_query;
    @BindView(R.id.btn_confirm)
    Button btn_confirm; //上架确认-按钮


    private String areaCode;
    private String locCode;
    private String logisticNo;
    private int returnCode;
    private String returnMessage;
    private int taskLoadSequence;
    private String toLocCode;
    private String toZoneCode;
    private String toZoneFloor;
    private String zoneCode;
    private String zoneFloor;

    @Override
    public void setAreaCode(String areaCode) {
        this.areaCode = areaCode;
    }

    @Override
    public String getAreaCode() {
        return areaCode;
    }

    @Override
    public void setLocCode(String locCode) {
        this.locCode = locCode;
    }

    @Override
    public String getLocCode() {
        return locCode;
    }

    @Override
    public void setReturnCode(int returnCode) {
        this.returnCode = returnCode;
    }

    @Override
    public int getReturnCode() {
        return returnCode;
    }

    @Override
    public void setReturnMessage(String returnMessage) {
        this.returnMessage = returnMessage;
    }

    @Override
    public String getReturnMessage() {
        return returnMessage;
    }

    @Override
    public void setTaskLoadSequence(int taskLoadSequence) {
        this.taskLoadSequence = taskLoadSequence;
    }

    @Override
    public int getTaskLoadSequence() {
        return taskLoadSequence;
    }

    @Override
    public void setToLocCode(String toLocCode) {
        this.toLocCode = toLocCode;
    }

    @Override
    public String getToLocCode() {
        return toLocCode;
    }

    @Override
    public void setToZoneCode(String toZoneCode) {
        this.toZoneCode = toZoneCode;
    }

    @Override
    public String getToZoneCode() {
        return toZoneCode;
    }

    @Override
    public void setToZoneFloor(String toZoneFloor) {
        this.toZoneFloor = toZoneFloor;
    }

    @Override
    public String getToZoneFloor() {
        return toZoneFloor;
    }

    @Override
    public void setZoneCode(String zoneCode) {
        this.zoneCode = zoneCode;
    }

    @Override
    public String getZoneCode() {
        return zoneCode;
    }

    @Override
    public void setZoneFloor(String zoneFloor) {
        this.zoneFloor = zoneFloor;
    }

    @Override
    public String getZoneFloor() {
        return zoneFloor;
    }

    private AGVInterfacePresenter agvInterfacePresenter;

    @Override
    protected int initContentView() {
        return R.layout.activity_agv_interface;
    }

    @Override
    protected void initView() {
        setToolBarTitle(getString(R.string.AGVPickupScanning));
        showList(null);

        if (App.isDebug) {
            etSerialNo.setText("JDN2108310002177/1");
            etPalletCode.setText("T0200000030");
            etInterCode.setText("4-01-1");
        }
    }

    @Override
    protected void initData() {
        agvInterfacePresenter = new AGVInterfacePresenter(this);
        agvInterfacePresenter.cleanUpdateLocStockRequest();
    }

    @Override
    protected void setListener() {
        etSerialNo.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override
            public boolean onEditorAction(TextView textView, int i, KeyEvent keyEvent) {
                if (i == EditorInfo.IME_ACTION_UNSPECIFIED || i == EditorInfo.IME_ACTION_DONE) {
                    if (TextUtils.isEmpty(getSerialNo())) {
                        showMsg(R.string.ScanError);
                        focus(etSerialNo);
                        return false;
                    }
                    etSerialNo.requestFocus();
                    agvInterfacePresenter.queryTrayCode(AGVInterfaceActivity.this, true, false);
                    focus(etInterCode);
                }
                return false;
            }
        });

        etPalletCode.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override
            public boolean onEditorAction(TextView textView, int i, KeyEvent keyEvent) {
                if (i == EditorInfo.IME_ACTION_UNSPECIFIED || i == EditorInfo.IME_ACTION_DONE) {
                    if (TextUtils.isEmpty(getSerialNo())) {
//                        showMsg(R.string.ScanError);
//                        return false;
                    }

                    agvInterfacePresenter.queryTrayCode(AGVInterfaceActivity.this, true, false);
//                    etPalletCode.requestFocus();
                    focus(etInterCode);
                }
                return false;
            }
        });

        etInterCode.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override
            public boolean onEditorAction(TextView textView, int i, KeyEvent keyEvent) {
                if (i == EditorInfo.IME_ACTION_UNSPECIFIED || i == EditorInfo.IME_ACTION_DONE) {
                    if (TextUtils.isEmpty(getPalletCode())) {
                        showMsg(R.string.FaultyTrayCodeIdentification);
                        return false;
                    }
                    etInterCode.requestFocus();
                    agvInterfacePresenter.queryInterTraying(AGVInterfaceActivity.this, false, false);
                }
                return false;
            }
        });

        etRecommendLocation.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override
            public boolean onEditorAction(TextView textView, int i, KeyEvent keyEvent) {
                if (i == EditorInfo.IME_ACTION_UNSPECIFIED || i == EditorInfo.IME_ACTION_DONE) {
                    if (TextUtils.isEmpty(getTargetLocation())) {
                        showMsg(R.string.ScannedLocationError);
                        return false;
                    }
                    etRecommendLocation.requestFocus();
                }
                return false;
            }
        });
    }

    @OnClick({R.id.btn_confirm, R.id.btn_query})
    void onClick(View v) {
        switch (v.getId()) {
            case R.id.btn_confirm://确认接口
                agvInterfacePresenter.updateLocStock(AGVInterfaceActivity.this);
                break;
            case R.id.btn_query://查看
                agvInterfacePresenter.queryTraying(getPalletCode(), false, true);
                break;
        }
    }

    @Override
    public String getSerialNo() {
        return etSerialNo.getText().toString().trim();
    }

    @Override
    public String getPalletCode() {
        return etPalletCode.getText().toString().trim();
    }

    @Override
    public String getInterCode() {
        return etInterCode.getText().toString().trim();
    }

    @Override
    public String getCurrentFloor() {
        return etCurrentFloor.getText().toString().trim();
    }

    @Override
    public String getTargetLocation() {
        return etRecommendLocation.getText().toString().trim();
    }

    @Override
    public void setSerialNo(String serialNo) {
        etSerialNo.setText(serialNo);
    }

    @Override
    public void setPalletCode(String palletCode) {
        this.etPalletCode.setText(palletCode);
    }

    @Override
    public void setCurrnetFoor(String currnetFoor) {
        this.etCurrentFloor.setText(currnetFoor);
    }

    @Override
    public void setRecommendLocation(String recommendLocation) {
        this.etRecommendLocation.setText(recommendLocation);
    }

    @Override
    public void cleanData() {
        etSerialNo.setText("");
        etPalletCode.setText("");
        etInterCode.setText("");
        etRecommendLocation.setText("");
        etCurrentFloor.setText("");
        showList(null);
    }

    @Override
    public void requestFocus() {
        etSerialNo.requestFocus();
    }

    @Override
    public void showList(QueryTrayingResponseEntity queryTrayingResponseEntity) {
        if (null == queryTrayingResponseEntity) {
            setPalletCode("");
        } else {
            setPalletCode(queryTrayingResponseEntity.getTrayCode());
        }
    }

    @Override
    public void goToDetailPallet(JSONObject jsonObject) {
        Utils.start_Activity(this, StockSearchDetailPalletActivity.class,
                Utils.getBasicNameValuePair("body", JSONObject.toJSONString(jsonObject)));
    }

    @Override
    public String getLogisticNo() {
        return logisticNo;
    }

    @Override
    public void setLogisticNo(String logisticNo) {
        this.logisticNo = logisticNo;
    }

    private void focus(EditText editText){
        editText.postDelayed(new Runnable() {
            @Override
            public void run() {
                editText.clearFocus();
                editText.requestFocus();
            }
        },100);
    }
}
