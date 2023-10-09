package com.jdkukarf.ui.activity.workbench.goods;

import android.text.TextUtils;
import android.view.KeyEvent;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.TextView;

import com.jdkukarf.R;
import com.jdkukarf.model.base.BaseActivity;
import com.jdkukarf.model.entity.AsnHeardResponseEntity;
import com.jdkukarf.model.util.Utils;
import com.jdkukarf.presenter.MixedSapBlindSinglePresenter;
import com.jdkukarf.view.IMixedSapBlindSingleView;
import com.jdkukarf.widget.CleanEditText;

import org.apache.http.message.BasicNameValuePair;

import butterknife.BindView;
import butterknife.OnClick;

/**
 * Author: Jimmy Zhou
 * Date:   2019/01/11
 * Description:混合盲收--有单续收
 */
public class MixedSapBlindSingleActivity extends BaseActivity implements IMixedSapBlindSingleView {

    @BindView(R.id.ed_receiptNo)
    CleanEditText ed_receiptNo;
    @BindView(R.id.ed_warehouseReceiptNo)
    CleanEditText ed_warehouseReceiptNo;

    private MixedSapBlindSinglePresenter mixedBlindSinglePresenter;
    private AsnHeardResponseEntity asnHeardResponse;
    private String ownerCode;
    private int btnId = -1;

    @Override
    protected int initContentView() {
        return R.layout.activity_mixed_sap_blind_single;
    }

    @Override
    protected void initView() {
        setToolBarTitle(getString(R.string.SapContinueReceipt));
    }

    @Override
    protected void initData() {
        mixedBlindSinglePresenter = new MixedSapBlindSinglePresenter(this);
    }

    @Override
    protected void setListener() {
        //RF扫描调用事件
        ed_receiptNo.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override
            public boolean onEditorAction(TextView textView, int i, KeyEvent keyEvent) {
                if (i == EditorInfo.IME_ACTION_UNSPECIFIED || i == EditorInfo.IME_ACTION_DONE) {
                    mixedBlindSinglePresenter.getCheckMixAsnNo();
                }
                return false;
            }
        });
        ed_warehouseReceiptNo.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override
            public boolean onEditorAction(TextView textView, int i, KeyEvent keyEvent) {
                if (i == EditorInfo.IME_ACTION_UNSPECIFIED || i == EditorInfo.IME_ACTION_DONE) {
                    mixedBlindSinglePresenter.getGetAsnNoByAllotSo();
                }
                return false;
            }
        });
    }

    @OnClick({R.id.btn_addSerial, R.id.btn_addGoods, R.id.btn_deleteSerial, R.id.btn_confirm})
    void onClick(View v) {
        switch (v.getId()) {
            case R.id.btn_addSerial://序列号加入
            case R.id.btn_addGoods://商品加入
            case R.id.btn_deleteSerial://序列号删除
            case R.id.btn_confirm://确认
                btnId = v.getId();
                mixedBlindSinglePresenter.getCheckMixAsnNo();
                break;
        }

    }

    @Override
    public String getAsnNo() {
        return ed_receiptNo.getText().toString().trim();
    }

    @Override
    public String getAllotSoNo() {
        return ed_warehouseReceiptNo.getText().toString().trim();
    }

    @Override
    public void setAsnNo(String asnNo) {
        ed_receiptNo.setText(asnNo);
    }

    @Override
    public void setAndStart(String ownerCode) {
        if (TextUtils.isEmpty(ownerCode)) {
            showMsg(R.string.OwnerCodeIsEmpty);
            return;
        }
        asnHeardResponse = new AsnHeardResponseEntity();
        asnHeardResponse.setAsnNo(getAsnNo());
        asnHeardResponse.setOwnerCode(ownerCode);
        switch (btnId) {
            case R.id.btn_addSerial://序列号加入
                Utils.start_Activity(MixedSapBlindSingleActivity.this, MixedBlindSerialActivity.class,
                        "item", asnHeardResponse,
                        new BasicNameValuePair("status", "serialAdd"),
                        new BasicNameValuePair("type", "sap"));
                break;
            case R.id.btn_addGoods://商品加入
                Utils.start_Activity(MixedSapBlindSingleActivity.this, MixedBlindGoodsActivity.class,
                        "item", asnHeardResponse,
                        new BasicNameValuePair("status", "serial"));
                break;
            case R.id.btn_deleteSerial://序列号删除
                Utils.start_Activity(MixedSapBlindSingleActivity.this, MixedBlindSerialActivity.class,
                        "item", asnHeardResponse,
                        new BasicNameValuePair("status", "serialDelete"),
                        new BasicNameValuePair("type", "sap"));
                break;
            case R.id.btn_confirm://确认
                Utils.start_Activity(this, MixedBlindScanQrCodeActivity.class,
                        "item", asnHeardResponse,
                        new BasicNameValuePair("type", "sap"));
                break;
            default:
                this.ownerCode = ownerCode;
        }
    }
}
