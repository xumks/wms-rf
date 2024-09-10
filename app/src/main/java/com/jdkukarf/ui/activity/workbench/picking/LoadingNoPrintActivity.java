package com.jdkukarf.ui.activity.workbench.picking;

import butterknife.BindView;
import io.reactivex.functions.Consumer;

import android.annotation.SuppressLint;
import android.view.KeyEvent;
import android.view.inputmethod.EditorInfo;
import android.widget.Button;
import android.widget.TextView;

import com.jakewharton.rxbinding2.view.RxView;
import com.jdkukarf.R;
import com.jdkukarf.model.base.BaseActivity;
import com.jdkukarf.model.util.Utils;
import com.jdkukarf.presenter.LoadingNoPrintPresenter;
import com.jdkukarf.view.ILoadingNoPrintView;
import com.jdkukarf.widget.CleanEditText;

import org.apache.http.message.BasicNameValuePair;

import java.util.concurrent.TimeUnit;

public class LoadingNoPrintActivity extends BaseActivity implements ILoadingNoPrintView {
    @BindView(R.id.ed_loadingNo)
    CleanEditText ed_loadingNo;
    @BindView(R.id.btn_next)
    Button btn_next;
    private LoadingNoPrintPresenter loadingNoPrintPresenter;
    private String logisticNo;

    @Override
    protected int initContentView() {
        return R.layout.activity_transfer_allocation;
    }

    @Override
    protected void initView() {
        setToolBarTitle(getString(R.string.PrintShippingLabel));
        requestFocus();
    }

    @Override
    protected void initData() {
        loadingNoPrintPresenter = new LoadingNoPrintPresenter(this);
    }

    @SuppressLint("CheckResult")
    @Override
    protected void setListener() {
        RxView.clicks(btn_next).throttleFirst(1, TimeUnit.SECONDS)
                .subscribe(new Consumer<Object>() {
                    @Override
                    public void accept(Object o) throws Exception {
                        loadingNoPrintPresenter.RfPrintLabelScanLogisticNo();
                        requestFocus();
                    }
                });

        //RF扫描调用事件
        ed_loadingNo.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override
            public boolean onEditorAction(TextView textView, int i, KeyEvent keyEvent) {
                if (i == EditorInfo.IME_ACTION_UNSPECIFIED || i == EditorInfo.IME_ACTION_DONE) {
                    loadingNoPrintPresenter.RfPrintLabelScanLogisticNo();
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
    public void goToLoadingNoPrintDetailActivity(String json) {
        Utils.start_Activity(LoadingNoPrintActivity.this, LoadingNoPrintDetailActivity.class,
                new BasicNameValuePair("logisticNo", getLogisticNo()),
                new BasicNameValuePair("rfPrintLabelScanSerialNumberEntity", json));
    }

    public void requestFocus() {
        ed_loadingNo.postDelayed(new Runnable() {
            @Override
            public void run() {
                ed_loadingNo.clearFocus();
                ed_loadingNo.requestFocus();
            }
        }, 200);
    }
}
