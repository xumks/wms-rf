package com.jdkukarf.ui.activity.workbench.picking;

import android.annotation.SuppressLint;
import android.text.TextUtils;
import android.view.KeyEvent;
import android.view.inputmethod.EditorInfo;
import android.widget.Button;
import android.widget.TextView;

import com.jakewharton.rxbinding2.view.RxView;
import com.jakewharton.rxbinding2.widget.RxTextView;
import com.jakewharton.rxbinding2.widget.TextViewAfterTextChangeEvent;
import com.jdkukarf.R;
import com.jdkukarf.model.base.BaseActivity;
import com.jdkukarf.model.util.Utils;
import com.jdkukarf.presenter.FirstPackPresenter;
import com.jdkukarf.view.IFirstPackView;
import com.jdkukarf.widget.CleanEditText;

import java.util.concurrent.TimeUnit;

import butterknife.BindView;
import io.reactivex.functions.Consumer;

/**
 * Author: Jimmy Zhou
 * Date:   2019/07/29
 * Description:打包首页
 */
public class FirstPackActivity extends BaseActivity implements IFirstPackView {

    @BindView(R.id.ed_loadingNo)
    CleanEditText ed_loadingNo;
    @BindView(R.id.btn_complete)
    Button btn_complete;
    @BindView(R.id.btn_packaging)
    Button btn_packaging;
    @BindView(R.id.btn_cancel)
    Button btn_cancel;

    @BindView(R.id.tv_loadingPort)
    Button tv_loadingPort;
    private FirstPackPresenter firstPackPresenter;
    private String body;
    private String logisticNo;

    @Override
    protected int initContentView() {
        return R.layout.activity_first_pack;
    }

    @Override
    protected void initView() {
        setToolBarTitle(getString(R.string.packaging));
    }

    @Override
    protected void initData() {
        firstPackPresenter = new FirstPackPresenter(this);
    }

    @SuppressLint("CheckResult")
    @Override
    protected void setListener() {
        //送货单号
        ed_loadingNo.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override
            public boolean onEditorAction(TextView textView, int i, KeyEvent keyEvent) {
                if (i == EditorInfo.IME_ACTION_UNSPECIFIED || i == EditorInfo.IME_ACTION_DONE) {
                    requestFocus();
                    firstPackPresenter.getRfPackQuerySoByLogisticNo();
                }
                return false;
            }
        });
        RxTextView.afterTextChangeEvents(ed_loadingNo)
                .subscribe(new Consumer<TextViewAfterTextChangeEvent>() {
                    @Override
                    public void accept(TextViewAfterTextChangeEvent textViewAfterTextChangeEvent) throws Exception {
                        if (TextUtils.isEmpty(getLogisticNo())) {
                            body = null;
                            setButtomEnable(false);
                        }
                    }
                });
        RxView.clicks(btn_complete)
                .throttleFirst(1, TimeUnit.SECONDS)
                .subscribe(new Consumer<Object>() {
                    @Override
                    public void accept(Object o) throws Exception {
                        firstPackPresenter.getRfPackToPicking();
                    }
                });

        RxView.clicks(btn_packaging)
                .throttleFirst(1, TimeUnit.SECONDS)
                .subscribe(new Consumer<Object>() {
                    @Override
                    public void accept(Object o) throws Exception {
                        firstPackPresenter.getWMSRF_RC_CreateTraceIdByAsnNo();
                    }
                });

        RxView.clicks(btn_cancel)
                .throttleFirst(1, TimeUnit.SECONDS)
                .subscribe(new Consumer<Object>() {
                    @Override
                    public void accept(Object o) throws Exception {
                        startPackaging(null);
                    }
                });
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

    @Override
    public String getLogisticNo() {
        return ed_loadingNo.getText().toString().trim();
    }


    @Override
    public String  getTvLoadingPort() {
        return tv_loadingPort.getText().toString().trim();
    }


    @Override
    public String getBody() {
        return body;
    }

    @Override
    public void setEditTextEnable(boolean b) {
        ed_loadingNo.setEnabled(b);
    }

    @Override
    public void setButtomEnable(boolean b) {
        btn_cancel.setEnabled(b);
        btn_packaging.setEnabled(b);
    }

    @Override
    public void setBody(String body) {
        this.logisticNo = getLogisticNo();
        this.body = body;
    }

    @Override
    public void startPackaging(String traceId) {
        Utils.start_Activity(FirstPackActivity.this, PackagingActivity.class,
                Utils.getBasicNameValuePair("title", traceId == null ? getString(R.string.cancelPackaging) : getString(R.string.packaging)),
                Utils.getBasicNameValuePair("logisticNo", logisticNo),
                Utils.getBasicNameValuePair("traceId", traceId),
                Utils.getBasicNameValuePair("body", body));
        body = null;
        ed_loadingNo.setText("");
        setButtomEnable(false);
    }

}
