package com.jdkukarf.ui.activity.workbench.replenish;

import android.annotation.SuppressLint;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.KeyEvent;
import android.view.inputmethod.EditorInfo;
import android.widget.Button;
import android.widget.TextView;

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
    // 目标库位
    @BindView(R.id.ed_targetLoc)
    CleanEditText ed_targetLoc;
    // 物料编码
    @BindView(R.id.ed_skuCode)
    CleanEditText ed_skuCode;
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

    // 库区范围
    @BindView(R.id.ed_zoneOne)
    CleanEditText ed_zoneOne;

    @BindView(R.id.ed_zoneTwo)
    CleanEditText ed_zoneTwo;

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
        setToolBarTitle(getString(R.string.StandardReplenishment));

        // 目标库位输入框获取焦点
        this.setTargetLocNoFocus();
    }

    @Override
    protected void initData() {
        standardRpPresenter = new StandardRpPresenter(this);
        registerBoradcastReceiver();
    }

    @SuppressLint("CheckResult")
    @Override
    protected void setListener() {
        // 点击下一步
        RxView.clicks(btn_next)
                .throttleFirst(1, TimeUnit.SECONDS)
                .subscribe(new Consumer<Object>() {
                    @Override
                    public void accept(Object o) throws Exception {
                        // 调后端接口
                        standardRpPresenter.nextStep();
                    }
                });

        // 扫描二维码
        ed_skuCode.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override
            public boolean onEditorAction(TextView textView, int i, KeyEvent keyEvent) {
                if ((i == EditorInfo.IME_ACTION_UNSPECIFIED && (keyEvent != null && keyEvent.getKeyCode() == KeyEvent.KEYCODE_ENTER && keyEvent.getAction() == KeyEvent.ACTION_UP)) || i == EditorInfo.IME_ACTION_DONE) {
                    // 获取到二维码上的物料编码填充到物料编码输入框里
                    setSkuCodeFrmQrCode();

                    // 聚焦到目标库位输入框里
//                    setTargetLocNoFocus();
                }
                return true;
            }
        });

        // 扫描目标库位
        ed_targetLoc.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override
            public boolean onEditorAction(TextView textView, int i, KeyEvent keyEvent) {
                if ((i == EditorInfo.IME_ACTION_UNSPECIFIED && (keyEvent != null && keyEvent.getKeyCode() == KeyEvent.KEYCODE_ENTER && keyEvent.getAction() == KeyEvent.ACTION_UP)) || i == EditorInfo.IME_ACTION_DONE) {
                    // 聚焦到物料编码输入框里
                    setSkuCodeNoFocus();
                }
                return true;
            }
        });
    }

    /**
     * 获取到二维码上的物料编码填充到物料编码输入框里
     */
    private void setSkuCodeFrmQrCode() {
        if (TextUtils.isEmpty(getSkuCode())) {
            showMsg(R.string.PleaseScanQRCode);
            return;
        }

        String skuCode = Utils.getProductCode(getSkuCode());
        // 如果扫的是一维码则提示扫描二维码
//        if (getSkuCode().equals(skuCode)) {
//            showMsg(R.string.PleaseScanQRCode);
//            return;
//        }

        ed_skuCode.setText(skuCode);
    }

    /**
     * 目标库位获取焦点
     */
    @Override
    public void setTargetLocNoFocus() {
        getWindow().getDecorView().post(new Runnable() {
            public void run() {
                ed_targetLoc.requestFocus();
            }
        });
    }

    /**
     * 物料编码获取焦点
     */
    @Override
    public void setSkuCodeNoFocus() {
        getWindow().getDecorView().post(new Runnable() {
            public void run() {
                ed_skuCode.requestFocus();
            }
        });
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

    /**
     * 获取物料编码
     *
     * @return
     */
    @Override
    public String getSkuCode() {
        return ed_skuCode.getText().toString().trim();
    }

    /**
     * 获取目标库位
     *
     * @return
     */
    @Override
    public String getTargetLoc() {
        return ed_targetLoc.getText().toString().trim();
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
     * 库区范围1
     *
     * @return
     */
    @Override
    public String getZoneCodeOne(){
        return ed_zoneOne.getText().toString().trim();
    }

    /**
     * 库区范围2
     *
     * @return
     */
    @Override
    public String getZoneCodeTwo(){
        return ed_zoneTwo.getText().toString().trim();
    }
}
