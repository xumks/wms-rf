package com.jdkukarf.ui.activity.workbench.goods;

import android.annotation.SuppressLint;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.KeyEvent;
import android.view.MenuItem;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.jakewharton.rxbinding2.view.RxView;
import com.jdkukarf.R;
import com.jdkukarf.global.Constants;
import com.jdkukarf.model.base.BaseActivity;
import com.jdkukarf.model.entity.AsnResponseEntity;
import com.jdkukarf.model.util.Utils;
import com.jdkukarf.presenter.ScanGoodsPresenter;
import com.jdkukarf.view.IScanGoodsView;
import com.jdkukarf.widget.CleanEditText;

import org.apache.http.message.BasicNameValuePair;

import java.util.concurrent.TimeUnit;

import butterknife.BindView;
import io.reactivex.functions.Consumer;

/**
 * Author: Jimmy Zhou
 * Date:   2019/01/03
 * Description:扫描商品收货
 */
public class ScanGoodsActivity extends BaseActivity implements IScanGoodsView {

    @BindView(R.id.ed_deliveryNote)
    CleanEditText ed_deliveryNote;
    @BindView(R.id.ed_receiptNo)
    CleanEditText ed_receiptNo;
    @BindView(R.id.ll_scan_first)
    LinearLayout ll_scan_first;
    @BindView(R.id.tv_receiptNo)
    TextView tv_receiptNo;
    @BindView(R.id.ed_commodityNo)
    CleanEditText ed_commodityNo;
    @BindView(R.id.btn_select)
    Button btn_select;
    @BindView(R.id.ll_scan_second)
    LinearLayout ll_scan_second;
    @BindView(R.id.btn_next)
    Button btn_next;

    private ScanGoodsPresenter scanGoodsPresenter;
    private boolean isOne = true;

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (mBroadcastReceiver != null) {
            unregisterReceiver(mBroadcastReceiver);
        }
    }

    @Override
    protected int initContentView() {
        return R.layout.activity_scan_goods;
    }

    @Override
    protected void initView() {
        setToolBarTitle(getString(R.string.ScanGoodsActivity));
        getWindow().getDecorView().post(new Runnable() {
            @Override
            public void run() {
                ed_receiptNo.requestFocus();
            }
        });
    }

    @Override
    protected void initData() {
        scanGoodsPresenter = new ScanGoodsPresenter(this);
        registerBoradcastReceiver();
    }

    @SuppressLint("CheckResult")
    @Override
    protected void setListener() {
        //RF扫描调用事件
        //商品编码
        ed_commodityNo.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override
            public boolean onEditorAction(TextView textView, int i, KeyEvent keyEvent) {
                if (i == EditorInfo.IME_ACTION_UNSPECIFIED || i == EditorInfo.IME_ACTION_DONE) {
                    if (TextUtils.isEmpty(getSkuCode())) {
                        showMsg(R.string.ScanOrEnterProductCode);
                        return false;
                    }
                    scanGoodsPresenter.getWMSRF_RC_QueryAsnDetailByTraceIDOrSku();
                    commodityNoRequestFocus();
                }
                return false;
            }
        });
        //入库单号
        ed_receiptNo.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override
            public boolean onEditorAction(TextView textView, int i, KeyEvent keyEvent) {
                if (i == EditorInfo.IME_ACTION_UNSPECIFIED || i == EditorInfo.IME_ACTION_DONE) {
                    if (TextUtils.isEmpty(getReceiptNo())) {
                        showMsg(R.string.ScanOrEnterReceiptNumber);
                        return false;
                    }
                    scanGoodsPresenter.getWMSRF_RC_CheckAsnIsPalletize();
                }
                return false;
            }
        });
        //送货单号
        ed_deliveryNote.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override
            public boolean onEditorAction(TextView textView, int i, KeyEvent keyEvent) {
                if (i == EditorInfo.IME_ACTION_UNSPECIFIED || i == EditorInfo.IME_ACTION_DONE) {
                    if (TextUtils.isEmpty(getDeliveryNo())) {
                        showMsg(R.string.ScanOrInputDeliveryNote);
                        return false;
                    }
                    scanGoodsPresenter.getWMSRF_RC_CheckAsnIsPalletize();
                }
                return false;
            }
        });
        RxView.clicks(btn_select)
                .throttleFirst(1, TimeUnit.SECONDS)
                .subscribe(new Consumer<Object>() {
                    @Override
                    public void accept(Object o) throws Exception {
                        Utils.start_Activity(ScanGoodsActivity.this, ScanSelectGoodsListActivity.class,
                                new BasicNameValuePair("status", "" + Constants.COMMODITY_CODE),
                                new BasicNameValuePair("asnNo", getReceiptNo()),
                                new BasicNameValuePair("isTotal", "N"));
                    }
                });
        RxView.clicks(btn_next)
                .throttleFirst(1, TimeUnit.SECONDS)
                .subscribe(new Consumer<Object>() {
                    @Override
                    public void accept(Object o) throws Exception {
                        if (isOne) {
                            if (!TextUtils.isEmpty(getReceiptNo()) || !TextUtils.isEmpty(getDeliveryNo())) {
                                scanGoodsPresenter.getWMSRF_RC_CheckAsnIsPalletize();
                            } else if (TextUtils.isEmpty(getReceiptNo())) {
                                showMsg(R.string.ScanOrEnterReceiptNumber);
                                return;
                            } else if (TextUtils.isEmpty(getDeliveryNo())) {
                                showMsg(R.string.ScanOrEnterDeliveryNumber);
                                return;
                            }
                        } else {
                            if (TextUtils.isEmpty(getSkuCode())) {
                                showMsg(R.string.ScanOrEnterProductCode);
                                return;
                            }
                            scanGoodsPresenter.getWMSRF_RC_QueryAsnDetailByTraceIDOrSku();
                            commodityNoRequestFocus();
                        }
                    }
                });
    }

    public void registerBoradcastReceiver() {
        IntentFilter myIntentFilter = new IntentFilter();
        myIntentFilter.addAction(Constants.BROADCAST_ACTION);
        //注册广播
        registerReceiver(mBroadcastReceiver, myIntentFilter);
    }

    private BroadcastReceiver mBroadcastReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            String action = intent.getAction();
            if (action.equals(Constants.BROADCAST_ACTION)) {
                Bundle extras = intent.getExtras();
                if (extras != null) {
                    String message = extras.getString(Constants.BROADCAST_CODE);
                    if (message.contains("clean")) {
                        ll_scan_first.setVisibility(View.VISIBLE);
                        ll_scan_second.setVisibility(View.GONE);
                        isOne = true;
                        ed_deliveryNote.setText("");
                        ed_receiptNo.setText("");
                        ed_commodityNo.setText("");
                    }
                }
            }
        }

    };

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            if (isOne) {
                finish();
            } else {
                ll_scan_first.setVisibility(View.VISIBLE);
                ll_scan_second.setVisibility(View.GONE);
                isOne = true;
                ed_receiptNo.requestFocus();
            }
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        if (keyCode == KeyEvent.KEYCODE_BACK) {
            if (isOne) {
                finish();
            } else {
                ll_scan_first.setVisibility(View.VISIBLE);
                ll_scan_second.setVisibility(View.GONE);
                isOne = true;
                ed_receiptNo.requestFocus();
            }
            return true;
        }
        return super.onKeyDown(keyCode, event);
    }

    public void commodityNoRequestFocus() {
        ed_commodityNo.postDelayed(new Runnable() {
            @Override
            public void run() {
                ed_commodityNo.clearFocus();
                ed_commodityNo.requestFocus();
            }
        }, 200);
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
    public String getSkuCode() {
        return ed_commodityNo.getText().toString().trim();
    }

    @Override
    public void setReceiptNo(String asnNo) {
        ed_receiptNo.setText(asnNo);
    }

    @Override
    public void startNext() {
        ll_scan_first.setVisibility(View.GONE);
        ll_scan_second.setVisibility(View.VISIBLE);
        isOne = false;
        tv_receiptNo.setText(getReceiptNo());
        ed_commodityNo.requestFocus();
    }

    @Override
    public void startDetail(AsnResponseEntity asnResponse) {
        if ("N".equals(asnResponse.getIsSerial())) {
            Utils.start_Activity(this, ScanGoodsDetailActivity.class,
                    "item", asnResponse);
        } else {
            showMsg(R.string.CannotScanSerialNumberProduct);
        }
    }

    @Override
    public void setGetDeliveryNote(boolean isEnable) {

    }

    @Override
    public void requestFocus() {

    }
}
