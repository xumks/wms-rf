package com.jdkukarf.ui.activity.workbench.stock;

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
import com.jdkukarf.presenter.StockLabelPresenter;
import com.jdkukarf.view.IStockLabelView;
import com.jdkukarf.widget.CleanEditText;

import butterknife.BindView;
import butterknife.OnClick;

public class StockLabelActivity extends BaseActivity implements IStockLabelView {
    @BindView(R.id.et_serial_no)
    CleanEditText etSerialNo; //序列号
    @BindView(R.id.et_pallet_code)
    CleanEditText etPalletCode; //托盘码

    private StockLabelPresenter stockLabelPresenter;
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
                    }
                }
            }
        }

    };

    @Override
    protected int initContentView() {
        return R.layout.activity_stock_label;
    }

    @Override
    protected void initView() {
        setToolBarTitle(getString(R.string.PrintLabel));
    }

    @Override
    protected void initData() {
        stockLabelPresenter = new StockLabelPresenter(this);
        registerBoradcastReceiver();
    }

    @Override
    protected void setListener() {
        etSerialNo.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override
            public boolean onEditorAction(TextView v, int actionId, KeyEvent event) {
                if (actionId == EditorInfo.IME_ACTION_UNSPECIFIED || actionId == EditorInfo.IME_ACTION_DONE) {
                    stockLabelPresenter.queryDetailStock();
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
                stockLabelPresenter.queryDetailStock();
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
    public void setSerialNo(String serialNo) {

    }

    @Override
    public void setPalletCode(String palletCode) {
        etPalletCode.setText(palletCode);
    }

    @Override
    public void goToDetail() {
        Utils.start_Activity(this, StockLabelDetailActivity.class,
                Utils.getBasicNameValuePair("serialNo", getSerialNo()),
                Utils.getBasicNameValuePair("palletCode", getPalletCode()));
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (mBroadcastReceiver != null) {
            unregisterReceiver(mBroadcastReceiver);
        }
    }
}
