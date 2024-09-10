package com.jdkukarf.ui.activity.workbench.loadvehicle;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Bundle;
import android.view.KeyEvent;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.TextView;

import com.jdkukarf.R;
import com.jdkukarf.global.Constants;
import com.jdkukarf.model.base.BaseActivity;
import com.jdkukarf.model.util.Utils;
import com.jdkukarf.presenter.ExceptionTaskCancelPresenter;
import com.jdkukarf.view.IExceptionTaskCancelView;
import com.jdkukarf.widget.CleanEditText;

import butterknife.BindView;
import butterknife.OnClick;

public class ExceptionTaskCancelActivity extends BaseActivity implements IExceptionTaskCancelView {
    @BindView(R.id.et_serial_no)
    CleanEditText etSerialNo; //序列号
    @BindView(R.id.et_pallet_code)
    CleanEditText etPalletCode; //托盘码
    @BindView(R.id.et_prepare_goods_location)
    CleanEditText etPrepareGoodsLocation; //备货库位

    private ExceptionTaskCancelPresenter exceptionTaskCancelPresenter;

    private BroadcastReceiver mBroadcastReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            String action = intent.getAction();
            if (action.equals(Constants.BROADCAST_ACTION)) {
                Bundle extras = intent.getExtras();
                if (extras != null) {
                    String message = extras.getString(Constants.BROADCAST_CODE);
                    if (message.contains("clean")) {
                        etSerialNo.setText("");
                        etPalletCode.setText("");
                        etPrepareGoodsLocation.setText("");
                    }
                }
            }
        }

    };

    @Override
    protected int initContentView() {
        return R.layout.activity_exception_task_cancel;
    }

    @Override
    protected void initView() {
        setToolBarTitle(getString(R.string.AGVAbnormalTaskCancel));
    }

    @Override
    protected void initData() {
        exceptionTaskCancelPresenter = new ExceptionTaskCancelPresenter(this);
        registerBoradcastReceiver();
    }

    @Override
    protected void setListener() {
        etSerialNo.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override
            public boolean onEditorAction(TextView v, int actionId, KeyEvent event) {
                if (actionId == EditorInfo.IME_ACTION_UNSPECIFIED || actionId == EditorInfo.IME_ACTION_DONE) {
                    exceptionTaskCancelPresenter.queryTraying();
                    etSerialNo.postDelayed(new Runnable() {
                        @Override
                        public void run() {
                            etSerialNo.requestFocus();
                        }
                    },200);
                }
                return false;
            }
        });

        etPalletCode.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override
            public boolean onEditorAction(TextView v, int actionId, KeyEvent event) {
                if (actionId == EditorInfo.IME_ACTION_UNSPECIFIED || actionId == EditorInfo.IME_ACTION_DONE) {
                    etPalletCode.requestFocus();
                }
                return false;
            }
        });

        etPrepareGoodsLocation.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override
            public boolean onEditorAction(TextView v, int actionId, KeyEvent event) {
                if (actionId == EditorInfo.IME_ACTION_UNSPECIFIED || actionId == EditorInfo.IME_ACTION_DONE) {
                    etPrepareGoodsLocation.requestFocus();
                }
                return false;
            }
        });
    }

    public void registerBoradcastReceiver() {
        IntentFilter myIntentFilter = new IntentFilter();
        myIntentFilter.addAction(Constants.BROADCAST_ACTION);
        //注册广播
        registerReceiver(mBroadcastReceiver, myIntentFilter);
    }

    @OnClick({R.id.btn_confirm})
    void onClick(View v) {
        switch (v.getId()) {
            case R.id.btn_confirm://操作按钮
                exceptionTaskCancelPresenter.getToBeCanceledTaskWork();
                break;
        }
    }

    @Override
    public String getSerialNo() {
        return null == etSerialNo ? "" : etSerialNo.getText().toString().trim();
    }

    @Override
    public String getPalletCode() {
        return null == etPalletCode ? "" : etPalletCode.getText().toString().trim();
    }

    @Override
    public String getPrepareGoodsLocation() {
        return null == etPrepareGoodsLocation ? "" : etPrepareGoodsLocation.getText().toString().trim();
    }

    @Override
    public void setPalletCode(String palletCode) {
        etPalletCode.setText(palletCode);
    }

    @Override
    public void goToDetail() {
        Utils.start_Activity(this, ExceptionTaskCancelDetailActivity.class,
                Utils.getBasicNameValuePair("serialNo", getSerialNo()),
                Utils.getBasicNameValuePair("palletCode", getPalletCode()),
                Utils.getBasicNameValuePair("prepareGoodsLocation", getPrepareGoodsLocation()));
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (mBroadcastReceiver != null) {
            unregisterReceiver(mBroadcastReceiver);
        }
    }
}
