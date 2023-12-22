package com.jdkukarf.ui.activity.workbench.goods;

import android.annotation.SuppressLint;
import android.text.TextUtils;
import android.view.KeyEvent;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.alibaba.fastjson.JSON;
import com.jakewharton.rxbinding2.view.RxView;
import com.jdkukarf.R;
import com.jdkukarf.model.base.BaseActivity;
import com.jdkukarf.model.entity.AdvAsndetailsEntity;
import com.jdkukarf.model.util.Utils;
import com.jdkukarf.presenter.ReceivableInAdvancePresenter;
import com.jdkukarf.view.IReceivableInAdvanceView;
import com.jdkukarf.widget.CleanEditText;

import java.util.List;
import java.util.concurrent.TimeUnit;

import butterknife.BindView;
import io.reactivex.functions.Consumer;

/**
 * Author: Jimmy Zhou
 * Date:   2019/07/25
 * Description:预收与一步收货的第一个页面
 */
public class ReceivableInAdvanceActivity extends BaseActivity implements IReceivableInAdvanceView {

    @BindView(R.id.ed_deliveryNote)
    CleanEditText ed_deliveryNote;
    @BindView(R.id.ed_receiptNo)
    TextView ed_receiptNo;
    @BindView(R.id.btn_caseJoin)
    Button btn_caseJoin;
    @BindView(R.id.btn_refuse)
    Button btn_refuse;
    @BindView(R.id.btn_oneReceive)
    Button btn_oneReceive;
    @BindView(R.id.ll_advance)
    LinearLayout ll_advance;
    @BindView(R.id.btn_next)
    Button btn_next;

    private ReceivableInAdvancePresenter receivableInAdvancePresenter;
    private boolean isRefuse = false;
    private String body;

    @Override
    protected int initContentView() {
        return R.layout.activity_receivable_in_advance;
    }

    @Override
    protected void initView() {
        setToolBarTitle(getToolBarTitle());
        getWindow().getDecorView().post(new Runnable() {
            @Override
            public void run() {
                ed_deliveryNote.requestFocus();
            }
        });

        if (isReceivableInAdvance()) {//预收
            ll_advance.setVisibility(View.VISIBLE);
            setGetReceiveBill(false);
            btn_caseJoin.setVisibility(View.VISIBLE);
        } else {//一步收货
            btn_oneReceive.setVisibility(View.VISIBLE);
            btn_caseJoin.setVisibility(View.GONE);
        }
    }

    @Override
    protected void initData() {
        receivableInAdvancePresenter = new ReceivableInAdvancePresenter(this);
    }

    @SuppressLint("CheckResult")
    @Override
    protected void setListener() {
        //RF扫描调用事件
        //送货单号
        ed_deliveryNote.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override
            public boolean onEditorAction(TextView textView, int i, KeyEvent keyEvent) {
                if (i == EditorInfo.IME_ACTION_UNSPECIFIED || i == EditorInfo.IME_ACTION_DONE) {
                    receiptNoRequestFocus();
                    if (TextUtils.isEmpty(getDeliveryNo())) {
                        showMsg(R.string.ScanOrInputDeliveryNote);
                        return false;
                    }
                    if (isReceivableInAdvance()) {//预收
                        setGetReceiveBill(false);
                        receivableInAdvancePresenter.getRfQueryPreAsnHeader(false);
                    } else {//一步收货
                        receivableInAdvancePresenter.getRfQueryPreReceiveAsn(false);
                    }
                }
                return false;
            }
        });
        RxView.clicks(btn_caseJoin)//预收扫描
                .throttleFirst(1, TimeUnit.SECONDS)
                .subscribe(new Consumer<Object>() {
                    @Override
                    public void accept(Object o) throws Exception {
                        if (TextUtils.isEmpty(getDeliveryNo())) {
                            showMsg(R.string.ScanOrInputDeliveryNote);
                            return;
                        }
                        isRefuse = false;
                        if (TextUtils.isEmpty(body)) {
                            receivableInAdvancePresenter.getRfQueryPreAsnHeader(true);
                        } else {
                            startCaseJoin(body);
                        }
                    }
                });
        RxView.clicks(btn_refuse)//拒收扫描
                .throttleFirst(1, TimeUnit.SECONDS)
                .subscribe(new Consumer<Object>() {
                    @Override
                    public void accept(Object o) throws Exception {
                        if (TextUtils.isEmpty(getDeliveryNo())) {
                            showMsg(R.string.ScanOrInputDeliveryNote);
                            return;
                        }
                        isRefuse = true;
                        if (TextUtils.isEmpty(body)) {
                            receivableInAdvancePresenter.getRfQueryPreAsnHeader(true);
                        } else {
                            startCaseJoin(body);
                        }
                    }
                });
        RxView.clicks(btn_oneReceive)//一步收货
                .throttleFirst(1, TimeUnit.SECONDS)
                .subscribe(new Consumer<Object>() {
                    @Override
                    public void accept(Object o) throws Exception {
                        if (TextUtils.isEmpty(body)) {
                            receivableInAdvancePresenter.getRfQueryPreReceiveAsn(true);
                        } else {
                            startOneReceive(body);
                        }
                    }
                });

        RxView.clicks(btn_next)//获取订单
                .throttleFirst(1, TimeUnit.SECONDS)
                .subscribe(new Consumer<Object>() {
                    @Override
                    public void accept(Object o) throws Exception {
                        receivableInAdvancePresenter.getRfReceiveDeliveryNoteGetLogisticNo();
                    }
                });
    }


    public void receiptNoRequestFocus() {
        ed_deliveryNote.postDelayed(new Runnable() {
            @Override
            public void run() {
                ed_deliveryNote.clearFocus();
                ed_deliveryNote.requestFocus();
            }
        }, 200);
    }

    private boolean isReceivableInAdvance() {
        if (getString(R.string.AdvancePayment).equals(getToolBarTitle())) {
            return true;
        } else {
            return false;
        }
    }

    public String getToolBarTitle() {
        return getIntent().getStringExtra("title");
    }

    @Override
    public String getDeliveryNo() {
        return ed_deliveryNote.getText().toString().trim();
    }

    @Override
    public String getReceiptNo() {
        return ed_receiptNo.getText().toString().trim();
    }

    @Override
    public void setBody(String body) {
        this.body = body;
    }

    @Override
    public void setAsnNo(String asnNo) {
        ed_receiptNo.setText(asnNo);
    }

    @Override
    public void startCaseJoin(String body) {
        List<AdvAsndetailsEntity> advAsndetails = JSON.parseArray(
                JSON.parseObject(body).getString("advAsndetailsResponses"), AdvAsndetailsEntity.class);
        if (advAsndetails.size() == 0) {
            showMsg(R.string.EmptyAdvancePaymentProducts);
            return;
        } else if (isRefuse) {
            startActivity(body, RefuseActivity.class);
        } else {
            startActivity(body, CaseJoinActivity.class);
        }
    }

    @Override
    public void startOneReceive(String body) {
        startActivity(body, OneReceiveActivity.class);
    }

    private void startActivity(String body, Class<?> cls) {
        Utils.start_Activity(this, cls,
                Utils.getBasicNameValuePair("body", body),
                Utils.getBasicNameValuePair("deliveryNote", getDeliveryNo()));
        ed_deliveryNote.setText("");
        setAsnNo("");
        this.body = null;
    }

    @Override
    public void setGetReceiveBill(boolean isEnable) {
        btn_next.setEnabled(isEnable);
    }

    @Override
    public void requestFocus() {
        ed_deliveryNote.postDelayed(new Runnable() {
            @Override
            public void run() {
                ed_deliveryNote.clearFocus();
                ed_deliveryNote.requestFocus();
            }
        }, 200);

    }

}
