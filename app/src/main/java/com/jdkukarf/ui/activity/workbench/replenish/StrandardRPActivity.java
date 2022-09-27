package com.jdkukarf.ui.activity.workbench.replenish;

import android.annotation.SuppressLint;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Bundle;
import android.widget.Button;

import com.jakewharton.rxbinding2.view.RxView;
import com.jdkukarf.R;
import com.jdkukarf.global.Constants;
import com.jdkukarf.model.base.BaseActivity;
import com.jdkukarf.model.util.Utils;
import com.jdkukarf.presenter.StandardRpPresenter;
import com.jdkukarf.view.IStandardRPView;
import com.jdkukarf.widget.CleanEditText;

import java.util.concurrent.TimeUnit;

import butterknife.BindView;
import io.reactivex.functions.Consumer;

/**
 * 标准补货
 * Created by jonny on 2022-09-20
 */
public class StrandardRPActivity extends BaseActivity implements IStandardRPView {
    // 补货单号
    @BindView(R.id.ed_rpNo)
    CleanEditText ed_rpNo;
    // 补货任务id
    @BindView(R.id.ed_rpTaskId)
    CleanEditText ed_rpTaskId;
    // 补货计划单号
    @BindView(R.id.ed_rpPlanNo)
    CleanEditText ed_rpPlanNo;
    // 下一步
    @BindView(R.id.btn_next)
    Button btn_next;

    private StandardRpPresenter standardRpPresenter;

    private BroadcastReceiver mBroadcastReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            String action = intent.getAction();
            if (action.equals(Constants.BROADCAST_ACTION)) {
                Bundle extras = intent.getExtras();
                if (extras != null) {
                    String message = extras.getString(Constants.BROADCAST_CODE);
                    if (message.contains("clean")) {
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
        return R.layout.standard_rp;
    }

    @Override
    public void initView() {
        setToolBarTitle("标准补货");

        // 补货单号获取焦点
        this.setRpNoFocus();
    }

    @Override
    protected void initData() {
        standardRpPresenter = new StandardRpPresenter(this);
        registerBoradcastReceiver();
    }

    @SuppressLint("CheckResult")
    @Override
    protected void setListener() {
        RxView.clicks(btn_next)
                .throttleFirst(1, TimeUnit.SECONDS)
                .subscribe(new Consumer<Object>() {
                    @Override
                    public void accept(Object o) throws Exception {
                        // 调后端接口
                        standardRpPresenter.nextStep();
                    }
                });
    }

    @Override
    public void openConfirmActivity(String body) {
        Utils.start_Activity(StrandardRPActivity.this, StrandardRPConfirmActivity.class, "inParam", body);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (mBroadcastReceiver != null) {
            unregisterReceiver(mBroadcastReceiver);
        }
    }

    /**
     * 补货单号获取焦点
     */
    @Override
    public void setRpNoFocus() {
        getWindow().getDecorView().post(new Runnable() {
            public void run() {
                ed_rpNo.requestFocus();
            }
        });
    }

    /**
     * 获取补货单号
     *
     * @return
     */
    @Override
    public String getRpNo() {
        return ed_rpNo.getText().toString().trim();
    }

    /**
     * 获取补货任务id
     *
     * @return
     */
    @Override
    public String getRpTaskId() {
        return ed_rpTaskId.getText().toString().trim();
    }

    /**
     * 获取补货计划单号
     *
     * @return
     */
    @Override
    public String getRpPlanNo() {
        return ed_rpPlanNo.getText().toString().trim();
    }
}
