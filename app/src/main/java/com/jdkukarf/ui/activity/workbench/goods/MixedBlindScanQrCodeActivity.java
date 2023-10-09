package com.jdkukarf.ui.activity.workbench.goods;

import android.annotation.SuppressLint;
import android.view.KeyEvent;
import android.view.inputmethod.EditorInfo;
import android.widget.Button;
import android.widget.TextView;

import com.jakewharton.rxbinding2.view.RxView;
import com.jdkukarf.R;
import com.jdkukarf.model.base.BaseActivity;
import com.jdkukarf.model.entity.AsnHeardResponseEntity;
import com.jdkukarf.model.entity.SkuCodeEntity;
import com.jdkukarf.model.util.Utils;
import com.jdkukarf.presenter.MixedBlindScanQrCodePresenter;
import com.jdkukarf.view.IMixedBlindScanQrCodeView;
import com.jdkukarf.widget.CleanEditText;

import org.apache.http.message.BasicNameValuePair;

import java.util.concurrent.TimeUnit;

import butterknife.BindView;
import io.reactivex.functions.Consumer;

/**
 * Author: Jimmy Zhou
 * Date:   2019/01/11
 * Description:混合盲收--混合收货(扫描二维码)
 */
public class MixedBlindScanQrCodeActivity extends BaseActivity implements IMixedBlindScanQrCodeView {

    @BindView(R.id.ed_scanQrCode)
    CleanEditText ed_scanQrCode;
    @BindView(R.id.btn_confirm)
    Button btn_confirm;
    private AsnHeardResponseEntity asnHeardResponse;
    private MixedBlindScanQrCodePresenter mixedBlindScanQrCodePresenter;

    @Override
    protected int initContentView() {
        return R.layout.activity_mixed_blind_scan_qr_code;
    }

    @Override
    protected void initView() {
        setToolBarTitle(getString(R.string.MixedReceipt));
    }

    @Override
    protected void initData() {
        mixedBlindScanQrCodePresenter = new MixedBlindScanQrCodePresenter(this);
        asnHeardResponse = (AsnHeardResponseEntity) getIntent().getSerializableExtra("item");
        if (asnHeardResponse == null) {
            showMsg(R.string.FailedToRetrieveData);
            return;
        }
    }

    @SuppressLint("CheckResult")
    @Override
    protected void setListener() {
        //RF扫描调用事件
        ed_scanQrCode.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override
            public boolean onEditorAction(TextView textView, int i, KeyEvent keyEvent) {
                if (i == EditorInfo.IME_ACTION_UNSPECIFIED || i == EditorInfo.IME_ACTION_DONE) {
                    mixedBlindScanQrCodePresenter.getCheckSkuCode();
                }
                return false;
            }
        });
        RxView.clicks(btn_confirm)
                .throttleFirst(1, TimeUnit.SECONDS)
                .subscribe(new Consumer<Object>() {
                    @Override
                    public void accept(Object o) throws Exception {
                        mixedBlindScanQrCodePresenter.getCheckSkuCode();
                    }
                });
    }

    @Override
    public String getSkuCode() {
        return Utils.getProductCode(ed_scanQrCode.getText().toString().trim());
    }

    @Override
    public String getOwnerCode() {
        if (asnHeardResponse != null) {
            return asnHeardResponse.getOwnerCode();
        } else {
            return "";
        }
    }

    @Override
    public void startMixedBlind(SkuCodeEntity skuCodeEntity) {
        if ("Y".equals(skuCodeEntity.getIsSerial())) {
            Utils.start_Activity(this, MixedBlindSerialActivity.class,
                    "item", asnHeardResponse,
                    new BasicNameValuePair("traceId", skuCodeEntity.getTraceId()),
                    new BasicNameValuePair("skuCode", getSkuCode()),
                    new BasicNameValuePair("type", getIntent().getStringExtra("type")));
        } else {
            Utils.start_Activity(this, MixedBlindGoodsActivity.class,
                    "item", asnHeardResponse,
                    new BasicNameValuePair("traceId", skuCodeEntity.getTraceId()));
        }
    }
}
