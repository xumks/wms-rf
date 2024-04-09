package com.jdkukarf.ui.activity.workbench.delivery;

import android.annotation.SuppressLint;
import android.view.KeyEvent;
import android.view.inputmethod.EditorInfo;
import android.widget.Button;
import android.widget.TextView;

import com.alibaba.fastjson.JSON;
import com.jakewharton.rxbinding2.view.RxView;
import com.jdkukarf.R;
import com.jdkukarf.global.Constants;
import com.jdkukarf.model.base.BaseActivity;
import com.jdkukarf.model.entity.DataEntity;
import com.jdkukarf.model.util.Utils;
import com.jdkukarf.presenter.TransferAllocationPresenter;
import com.jdkukarf.view.ITransferAllocationView;
import com.jdkukarf.widget.CleanEditText;

import org.apache.http.message.BasicNameValuePair;

import java.util.concurrent.TimeUnit;

import butterknife.BindView;
import io.reactivex.functions.Consumer;

public class TransferAllocationActivity extends BaseActivity implements ITransferAllocationView {
    @BindView(R.id.ed_loadingNo)
    CleanEditText ed_loadingNo;
    @BindView(R.id.btn_next)
    Button btn_next;
    private TransferAllocationPresenter transferAllocationPresenter;
    private String logisticNo;

    @Override
    protected int initContentView() {
        return R.layout.activity_transfer_allocation;
    }

    @Override
    protected void initView() {
        setToolBarTitle(getString(R.string.InboundAllocation));
    }

    @Override
    protected void initData() {
        transferAllocationPresenter = new TransferAllocationPresenter(this);
    }

    @SuppressLint("CheckResult")
    @Override
    protected void setListener() {
        RxView.clicks(btn_next).throttleFirst(1, TimeUnit.SECONDS)
                .subscribe(new Consumer<Object>() {
                    @Override
                    public void accept(Object o) throws Exception {
                        transferAllocationPresenter.WMSRF_RF_CheckLogisticNo();
//                        RequestFocus();
                    }
                });

        //RF扫描调用事件
        ed_loadingNo.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override
            public boolean onEditorAction(TextView textView, int i, KeyEvent keyEvent) {
                if (i == EditorInfo.IME_ACTION_UNSPECIFIED || i == EditorInfo.IME_ACTION_DONE) {
                    transferAllocationPresenter.WMSRF_RF_CheckLogisticNo();
                }
                return false;
            }
        });
    }

    @Override
    public String getLogisticNo() {
        return ed_loadingNo.getText().toString().trim();
    }

    @Override
    public String getProjectId() {
        DataEntity dataEntity = JSON.parseObject(Utils.getStringValue(getApplicationContext(), Constants.USER), DataEntity.class);
        return dataEntity.getDefaultWareHouseCode();
    }

    @Override
    public void goToTransferAllocationDetailActivity() {
        Utils.start_Activity(TransferAllocationActivity.this, TransferAllocationDetailActivity.class,
                new BasicNameValuePair("logisticNo", getLogisticNo()));
    }

    public void RequestFocus() {
        ed_loadingNo.postDelayed(new Runnable() {
            @Override
            public void run() {
                ed_loadingNo.clearFocus();
                ed_loadingNo.requestFocus();
            }
        }, 200);
    }
}
