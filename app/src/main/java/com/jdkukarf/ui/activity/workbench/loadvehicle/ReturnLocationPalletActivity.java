package com.jdkukarf.ui.activity.workbench.loadvehicle;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Bundle;
import android.view.KeyEvent;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.Button;
import android.widget.TextView;

import com.alibaba.fastjson.JSONObject;
import com.jdkukarf.R;
import com.jdkukarf.global.Constants;
import com.jdkukarf.model.base.BaseActivity;
import com.jdkukarf.model.util.Utils;
import com.jdkukarf.presenter.ReturnLocationPalletPresenter;
import com.jdkukarf.view.IReturnLocationPalletView;
import com.jdkukarf.widget.CleanEditText;

import butterknife.BindView;
import butterknife.OnClick;

/**
 * Description:回库组托
 */
public class ReturnLocationPalletActivity extends BaseActivity implements IReturnLocationPalletView {
    @BindView(R.id.et_loading_no)
    CleanEditText etLoadingNo;//装载号
    @BindView(R.id.btn_next)
    Button btn_next;//按钮

    private ReturnLocationPalletPresenter returnLocationPalletPresenter;

    private BroadcastReceiver mBroadcastReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            String action = intent.getAction();
            if (action.equals(Constants.BROADCAST_ACTION)) {
                Bundle extras = intent.getExtras();
                if (extras != null) {
                    String message = extras.getString(Constants.BROADCAST_CODE);
                    if (message.contains("clean")) {
                        etLoadingNo.setText("");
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
        return R.layout.activity_return_location_pallet;
    }

    @Override
    protected void initView() {
        setToolBarTitle(getResources().getString(R.string.return_location_pallet));
    }

    @Override
    protected void initData() {
        returnLocationPalletPresenter = new ReturnLocationPalletPresenter(this);
        registerBoradcastReceiver();
    }

    @Override
    protected void setListener() {
        etLoadingNo.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override
            public boolean onEditorAction(TextView v, int actionId, KeyEvent event) {
                if (actionId == EditorInfo.IME_ACTION_UNSPECIFIED || actionId == EditorInfo.IME_ACTION_DONE) {
                    returnLocationPalletPresenter.querySoHeaderByLogisticNo();
                }
                return false;
            }
        });
    }

    @OnClick({R.id.btn_next})
    void onClick(View v) {
        switch (v.getId()) {
            case R.id.btn_next://下一步
                returnLocationPalletPresenter.querySoHeaderByLogisticNo();
                break;
        }
    }

    @Override
    public String getLoadingNo() {
        return null == etLoadingNo ? "" : etLoadingNo.getText().toString().trim();
    }

    @Override
    public void goToDetail(JSONObject jsonObject) {
        Utils.start_Activity(this, ReturnLocationPalletDetailActivity.class,
                Utils.getBasicNameValuePair("logisticNo", getLoadingNo()),
                Utils.getBasicNameValuePair("content", getLoadingNo()));
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (mBroadcastReceiver != null) {
            unregisterReceiver(mBroadcastReceiver);
        }
    }
}
