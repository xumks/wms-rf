package com.jdkukarf.ui.activity.workbench.loadvehicle;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.KeyEvent;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.widget.LinearLayoutCompat;

import com.alibaba.fastjson.JSONObject;
import com.jdkukarf.R;
import com.jdkukarf.global.Constants;
import com.jdkukarf.model.base.BaseActivity;
import com.jdkukarf.model.entity.QueryTrayingResponseEntity;
import com.jdkukarf.model.util.Utils;
import com.jdkukarf.presenter.CancelLoadVehiclePresenter;
import com.jdkukarf.view.ICancelLoadVehicleView;
import com.jdkukarf.widget.CleanEditText;

import butterknife.BindView;
import butterknife.OnClick;

/**
 * Description:取消装车、释放托盘（按托）
 */
public class CancelLoadVehicleActivity extends BaseActivity implements ICancelLoadVehicleView {

    @BindView(R.id.et_serial_no)
    CleanEditText etSerialNo; //序列号
    @BindView(R.id.et_pallet_code)
    CleanEditText etPalletCode; //托盘码
    @BindView(R.id.et_loading_no)
    CleanEditText etLoadingNo; //装载号
    @BindView(R.id.et_appoint_no)
    CleanEditText etAppointNo; //预约单号
    @BindView(R.id.btn_next)
    Button btnNext; //下一步
    @BindView(R.id.llc_loading_no)
    LinearLayoutCompat llcLoadingNo; //装载号显示
    @BindView(R.id.llc_appoint_no)
    LinearLayoutCompat llcAppointNo; //预约单号显示

    private CancelLoadVehiclePresenter palletMovePresenter;
    /**
     * 0:取消装车；1:释放托盘（按托）
     */
    private String title;
    // 装载号
    private String logisticNo;
    // 预约单号
    private String appointNo;

    /**
     * 是否扫描后跳转
     */
    private boolean isJump;

    public static final String CANCEL_LOAD_VEHICLE = "取货装车";
    public static final String CANCEL_PALLET = "释放托盘(按托)";

    private BroadcastReceiver mBroadcastReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            String action = intent.getAction();
            if (action.equals(Constants.BROADCAST_ACTION)) {
                Bundle extras = intent.getExtras();
                if (extras != null) {
                    String message = extras.getString(Constants.BROADCAST_CODE);
                    if (message.contains("clean")) {
                        cleanData();
                    }
                }
            }
        }

    };

    public void registerBoradcastReceiver() {
        IntentFilter myIntentFilter = new IntentFilter();
        myIntentFilter.addAction(Constants.BROADCAST_ACTION);
        //注册广播
        registerReceiver(mBroadcastReceiver, myIntentFilter);
    }

    @Override
    protected int initContentView() {
        return R.layout.activity_cancel_load_vehicle;
    }

    @Override
    protected void initView() {
        if (null != getIntent()) {
            title = getIntent().getStringExtra("title");
            logisticNo = getIntent().getStringExtra("logisticNo");
            appointNo = getIntent().getStringExtra("appointNo");
        }
        if (!TextUtils.isEmpty(title)) {
            setToolBarTitle(title);
            showList(null, title);
        }

        if (!TextUtils.isEmpty(logisticNo)) {
            setLoadingNo(logisticNo);
        }

        if (!TextUtils.isEmpty(appointNo)) {
            setAppointNo(appointNo);
        }
    }

    @Override
    protected void initData() {
        palletMovePresenter = new CancelLoadVehiclePresenter(this);
        registerBoradcastReceiver();
    }

    @Override
    protected void setListener() {
        etSerialNo.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override
            public boolean onEditorAction(TextView textView, int i, KeyEvent keyEvent) {
                if (i == EditorInfo.IME_ACTION_UNSPECIFIED || i == EditorInfo.IME_ACTION_DONE) {
                    if (TextUtils.isEmpty(getSerialNo())) {
                        showMsg(R.string.ScanError);
                        return false;
                    }
                    palletMovePresenter.queryTraying(true, isJump);
                }
                return false;
            }
        });

        etPalletCode.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override
            public boolean onEditorAction(TextView textView, int i, KeyEvent keyEvent) {
                if (i == EditorInfo.IME_ACTION_UNSPECIFIED || i == EditorInfo.IME_ACTION_DONE) {
                    if (TextUtils.isEmpty(getPalletCode())) {
                        showMsg(R.string.TheScannedTrayNumberIsIncorrect);
                        return false;
                    }
                    palletMovePresenter.queryTraying(false, isJump);
                }
                return false;
            }
        });
    }

    @OnClick({R.id.btn_next})
    void onClick(View v) {
        switch (v.getId()) {
            case R.id.btn_next://操作按钮
                palletMovePresenter.queryTraying(false, true);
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
    public String getLoadingNo() {
        return etLoadingNo.getText().toString().trim();
    }

    @Override
    public String getAppointNo() {
        return etAppointNo.getText().toString().trim();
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
    public void setLoadingNo(String loadingNo) {
        this.etLoadingNo.setText(loadingNo);
    }

    @Override
    public void setAppointNo(String appointNo) {
        this.etAppointNo.setText(appointNo);
    }

    @Override
    public void cleanData() {
        etSerialNo.setText("");
        etPalletCode.setText("");
        showList(null, title);
    }

    @Override
    public void requestFocus() {
        etSerialNo.requestFocus();
    }

    @Override
    public void showList(QueryTrayingResponseEntity queryTrayingResponseEntity, String title) {
        // 释放托盘时不显示装载号和预约单号
        if(CANCEL_PALLET.equals(title)){
            llcLoadingNo.setVisibility(View.GONE);
            llcAppointNo.setVisibility(View.GONE);
            // 释放托盘扫描后自动跳转
            isJump = true;
        }
        if (null == queryTrayingResponseEntity) {
            setPalletCode("");
        } else {
            setPalletCode(queryTrayingResponseEntity.getTrayCode());
        }
    }

    @Override
    public void goToDetail(JSONObject jsonObject) {
        Utils.start_Activity(this, CancelLoadVehicleDetailActivity.class,
                Utils.getBasicNameValuePair("body", JSONObject.toJSONString(jsonObject)),
                Utils.getBasicNameValuePair("title", title));
    }

    @Override
    public String getName() {
        return title;
    }


    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (mBroadcastReceiver != null) {
            unregisterReceiver(mBroadcastReceiver);
        }
    }

    @Override
    public boolean isPlaySoundPool() {
        return true;
    }
}
