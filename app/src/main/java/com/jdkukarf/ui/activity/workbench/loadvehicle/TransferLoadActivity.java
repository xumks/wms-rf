package com.jdkukarf.ui.activity.workbench.loadvehicle;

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
import com.jdkukarf.model.entity.TransferLoadEntity;
import com.jdkukarf.model.util.Utils;
import com.jdkukarf.presenter.TransferLoadPresenter;
import com.jdkukarf.view.ITransferLoadView;
import com.jdkukarf.widget.CleanEditText;

import java.util.concurrent.TimeUnit;

import butterknife.BindView;
import io.reactivex.functions.Consumer;

/**
 * @author yuxueqing
 * @date 2022-02-16 15:46
 * <p>
 * Description: 调拨装车
 */
public class TransferLoadActivity extends BaseActivity implements ITransferLoadView {
    // 车牌号
    @BindView(R.id.ed_carNo)
    CleanEditText ed_carNo;
    // 下一步
    @BindView(R.id.btn_next)
    Button btn_next;

    private TransferLoadPresenter transferLoadPresenter;
    private TransferLoadEntity transferLoadEntity = new TransferLoadEntity();
    private String ldNo = "";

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
        return R.layout.transfer_load;
    }

    @Override
    public void initView() {
        setToolBarTitle("调拨装车");

        //车牌号获取焦点
        getWindow().getDecorView().post(new Runnable() {
            public void run() {
                ed_carNo.requestFocus();
            }
        });
    }

    @Override
    protected void initData() {
        transferLoadPresenter = new TransferLoadPresenter(this);
        registerBoradcastReceiver();
    }

    @SuppressLint("CheckResult")
    @Override
    protected void setListener() {
        //车牌号 RF扫描调用事件
        ed_carNo.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override
            public boolean onEditorAction(TextView textView, int i, KeyEvent keyEvent) {
                if ((i == EditorInfo.IME_ACTION_UNSPECIFIED && (keyEvent != null && keyEvent.getKeyCode() == KeyEvent.KEYCODE_ENTER && keyEvent.getAction() == KeyEvent.ACTION_UP))
                        || i == EditorInfo.IME_ACTION_DONE) {
                }
                return false;
            }
        });

        RxView.clicks(btn_next)
                .throttleFirst(1, TimeUnit.SECONDS)
                .subscribe(new Consumer<Object>() {
                    @Override
                    public void accept(Object o) throws Exception {
                        String carNo = getCarNo();

                        if (TextUtils.isEmpty(carNo)) {
                            Utils.showLongToast(getApplicationContext(), "请填写车牌号");
                            return;
                        }

                        // 调后端接口，生成header信息
                        transferLoadPresenter.nextStep();
                    }
                });
    }

    @Override
    public void openConfirmActivity() {
        transferLoadEntity.setLdNo(this.getLdNo());
        Utils.start_Activity(TransferLoadActivity.this, TransferLoadConfirmActivity.class, "inParam", transferLoadEntity);
    }

    @Override
    public void setBody(String body) {
        if (!TextUtils.isEmpty(body)) {
            Constants.BIGDATA = body;
            Utils.start_Activity(this, TransferLoadActivity.class);
        }
    }

    // 使车牌号框聚焦
    @Override
    public void requestCarNoFocus() {
        ed_carNo.postDelayed(new Runnable() {
            @Override
            public void run() {
                ed_carNo.clearFocus();
                ed_carNo.requestFocus();
            }
        }, 200);
    }

    // 获取车牌号
    @Override
    public String getCarNo() {
        return ed_carNo.getText().toString().trim();
    }

    // 调拨装车单号
    public String getLdNo() {
        return ldNo;
    }

    public void setLdNo(String ldNo) {
        this.ldNo = ldNo;
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (mBroadcastReceiver != null) {
            unregisterReceiver(mBroadcastReceiver);
        }
    }
}
