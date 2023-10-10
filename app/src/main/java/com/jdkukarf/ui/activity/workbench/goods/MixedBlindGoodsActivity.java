package com.jdkukarf.ui.activity.workbench.goods;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.text.TextUtils;
import android.view.KeyEvent;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.jakewharton.rxbinding2.view.RxView;
import com.jdkukarf.R;
import com.jdkukarf.global.Constants;
import com.jdkukarf.model.base.BaseActivity;
import com.jdkukarf.model.entity.AsnHeardResponseEntity;
import com.jdkukarf.model.entity.OwnerDetailResponseEntity;
import com.jdkukarf.model.entity.SkuResponseEntity;
import com.jdkukarf.model.entity.TraceIdsEntity;
import com.jdkukarf.model.util.Utils;
import com.jdkukarf.presenter.MixedBlindGoodsPresenter;
import com.jdkukarf.view.IMixedBlindGoodsView;
import com.jdkukarf.widget.CleanEditText;

import org.apache.http.message.BasicNameValuePair;

import java.util.concurrent.TimeUnit;

import butterknife.BindView;
import butterknife.OnClick;
import io.reactivex.functions.Consumer;

/**
 * Author: Jimmy Zhou
 * Date:   2019/01/11
 * Description:混合盲收--有单收货--商品加入或无序列号收货
 */
public class MixedBlindGoodsActivity extends BaseActivity implements IMixedBlindGoodsView {

    @BindView(R.id.ed_supplier)
    CleanEditText ed_supplier;
    @BindView(R.id.ed_carriers)
    CleanEditText ed_carriers;
    @BindView(R.id.ll_noSingle)
    LinearLayout ll_noSingle;
    @BindView(R.id.tv_receiptNo)
    TextView tv_receiptNo;
    @BindView(R.id.ed_palletNo)
    CleanEditText ed_palletNo;
    @BindView(R.id.tv_palletNo)
    TextView tv_palletNo;
    @BindView(R.id.btn_palletNo)
    Button btn_palletNo;
    @BindView(R.id.ed_commodityCode)
    CleanEditText ed_commodityCode;
    @BindView(R.id.ed_newNumber)
    TextView ed_newNumber;
    @BindView(R.id.cb_goodsRemove)
    CheckBox cb_goodsRemove;
    @BindView(R.id.btn_complete)
    Button btn_complete;
    @BindView(R.id.btn_confirm)
    Button btn_confirm;
    @BindView(R.id.ed_location)
    CleanEditText ed_location;
    @BindView(R.id.btn_location)
    Button btn_location;
    @BindView(R.id.ll_locationg)
    LinearLayout ll_locationg;

    // 番号
    @BindView(R.id.ed_modelNo)
    TextView ed_modelNo;

    private int resultCode = 0;
    private String selectTitle = "";
    private OwnerDetailResponseEntity supplier;
    private OwnerDetailResponseEntity carriers;
    private SkuResponseEntity skuResponse;
    private AsnHeardResponseEntity asnHeardResponse;
    private MixedBlindGoodsPresenter mixedBlindGoodsPresenter;

    @Override
    protected int initContentView() {
        return R.layout.activity_mixed_blind_goods;
    }

    @Override
    protected void initView() {
        if ("serial".equals(getStatus())) {
            setToolBarTitle(getString(R.string.joinGoods));
            ed_palletNo.setVisibility(View.VISIBLE);
            btn_palletNo.setVisibility(View.VISIBLE);
        } else {
            setToolBarTitle(getString(R.string.ReceiveWithoutSerial));
            ll_noSingle.setVisibility(View.VISIBLE);
            tv_palletNo.setVisibility(View.VISIBLE);
            ll_locationg.setVisibility(View.VISIBLE);
        }

    }

    @Override
    protected void initData() {
        mixedBlindGoodsPresenter = new MixedBlindGoodsPresenter(this);
        asnHeardResponse = (AsnHeardResponseEntity) getIntent().getSerializableExtra("item");
        if (asnHeardResponse == null) {
            showMsg(R.string.FailedToRetrieveData);
            return;
        }
        tv_receiptNo.setText(asnHeardResponse.getAsnNo());
        if ("serial".equals(getStatus())) {
        } else {
            tv_palletNo.setText(getTraceId());
        }
    }

    @SuppressLint("CheckResult")
    @Override
    protected void setListener() {
        //RF扫描调用事件
        ed_palletNo.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override
            public boolean onEditorAction(TextView textView, int i, KeyEvent keyEvent) {
                if (i == EditorInfo.IME_ACTION_UNSPECIFIED || i == EditorInfo.IME_ACTION_DONE) {
                    Utils.start_ActivityForResult(MixedBlindGoodsActivity.this, NoSingleBlindSelectActivity.class, Constants.PALLET_CODE,
                            new BasicNameValuePair("traceId", Utils.getSerialNum(getTraceId())),
                            new BasicNameValuePair("asnNo", getAsnNo()),
                            new BasicNameValuePair("ownerCode", getOwnerCode()),
                            new BasicNameValuePair("skuCode", getSkuCode()),
                            new BasicNameValuePair("title", getString(R.string.SelectPalletNumber)));
                    ed_palletNo.setText("");
                }
                return false;
            }
        });
        ed_commodityCode.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override
            public boolean onEditorAction(TextView textView, int i, KeyEvent keyEvent) {
                if (i == EditorInfo.IME_ACTION_UNSPECIFIED || i == EditorInfo.IME_ACTION_DONE) {

                    // 自动从二维码上获取番号，并填入到番号的输入框中
                    setModelNo(Utils.getModelNo(getSkuCode()));
                    //
                    setNewNumberOnFocus();

                    Utils.start_ActivityForResult(MixedBlindGoodsActivity.this, NoSingleBlindSelectActivity.class, Constants.COMMODITY_CODE,
                            new BasicNameValuePair("ownerCode", getOwnerCode()),
                            new BasicNameValuePair("skuCode", Utils.getProductCode(getSkuCode())),
                            new BasicNameValuePair("title", getString(R.string.SelectProductCode)));
                }
                return false;
            }
        });
        RxView.clicks(btn_complete)
                .throttleFirst(1, TimeUnit.SECONDS)
                .subscribe(new Consumer<Object>() {
                    @Override
                    public void accept(Object o) throws Exception {
                        if (cb_goodsRemove.isChecked()) {
                            mixedBlindGoodsPresenter.getDeleteAsnDetail();
                        } else {
                            mixedBlindGoodsPresenter.getSaveAsnDetail();
                        }
                    }
                });
        RxView.clicks(btn_confirm)
                .throttleFirst(1, TimeUnit.SECONDS)
                .subscribe(new Consumer<Object>() {
                    @Override
                    public void accept(Object o) throws Exception {
                        mixedBlindGoodsPresenter.getRfReceiveByAsnNo();
                    }
                });
    }

    @OnClick({R.id.btn_supplier, R.id.btn_carriers, R.id.btn_commodityCode, R.id.btn_queryMaterials,
            R.id.btn_palletNo, R.id.btn_location})
    void onClick(View v) {
        if (v.getId() == R.id.btn_supplier) {//供应商选择
            resultCode = Constants.SUPPLIER_CODE;
            selectTitle = getString(R.string.SelectSupplier);
        } else if (v.getId() == R.id.btn_carriers) {//承运商选择
            resultCode = Constants.CARRIERS_CODE;
            selectTitle = getString(R.string.SelectCarrier);
        } else if (v.getId() == R.id.btn_commodityCode) {//商品编码选择
            resultCode = Constants.COMMODITY_CODE;
            selectTitle = getString(R.string.SelectProductCode);
            // 输入商品编码没有回车点选择时，则从二维码上取出番号并填入番号输入框里
            setModelNo(Utils.getModelNo(getSkuCode()));
        } else if (v.getId() == R.id.btn_queryMaterials) {//查询料号
            resultCode = Constants.QUERYMATERIALS_CODE;
            selectTitle = getString(R.string.queryMaterialsIssue);
        } else if (v.getId() == R.id.btn_palletNo) {//选择托盘号
            resultCode = Constants.PALLET_CODE;
            selectTitle = getString(R.string.SelectPalletNumber);
        } else if (v.getId() == R.id.btn_location) {//上架库位
            resultCode = Constants.LOCATION_CODE;
            selectTitle = getString(R.string.SelectLocation);
        }

        Utils.start_ActivityForResult(this, NoSingleBlindSelectActivity.class, resultCode,
                new BasicNameValuePair("traceId", getTraceId()),
                new BasicNameValuePair("asnNo", getAsnNo()),
                new BasicNameValuePair("ownerCode", getOwnerCode()),
                new BasicNameValuePair("skuCode", getSkuCode()),
                new BasicNameValuePair("title", selectTitle));
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (data != null) {
            switch (requestCode) {
                case Constants.SUPPLIER_CODE:
                    supplier = (OwnerDetailResponseEntity) data.getSerializableExtra("ownerDetail");
                    ed_supplier.setText(supplier.getEbcuNameCn());
                    break;
                case Constants.CARRIERS_CODE:
                    carriers = (OwnerDetailResponseEntity) data.getSerializableExtra("ownerDetail");
                    ed_carriers.setText(carriers.getEbcuNameCn());
                    break;
                case Constants.COMMODITY_CODE:
                    skuResponse = (SkuResponseEntity) data.getSerializableExtra("skuItem");
                    ed_commodityCode.setText(skuResponse.getSkuCode());
                    break;
                case Constants.PALLET_CODE:
                    TraceIdsEntity traceIds = (TraceIdsEntity) data.getSerializableExtra("traceIds");
                    ed_palletNo.setText(traceIds.getTraceId());
                case Constants.LOCATION_CODE:
                    ed_location.setText(data.getStringExtra("item"));
                    break;
            }
        }
    }

    @Override
    public String getAsnNo() {
        return tv_receiptNo.getText().toString().trim();
    }

    @Override
    public String getOwnerCode() {
        return asnHeardResponse.getOwnerCode();
    }

    @Override
    public String getSkuCode() {
        return ed_commodityCode.getText().toString().trim();
    }

    @Override
    public String getQtyAsnEa() {
        return ed_newNumber.getText().toString().trim();
    }

    @Override
    public String getSupplierCode() {
        if (supplier != null) {
            return supplier.getPmCode();
        } else {
            return "";
        }
    }

    @Override
    public String getCarrierCode() {
        if (carriers != null) {
            return carriers.getPmCode();
        } else {
            return "";
        }
    }

    @Override
    public String getTraceId() {
        if (TextUtils.isEmpty(getIntent().getStringExtra("traceId"))) {
            return ed_palletNo.getText().toString().trim();
        } else {
            return getIntent().getStringExtra("traceId");
        }
    }

    @Override
    public String getStatus() {
        return getIntent().getStringExtra("status");
    }

    @Override
    public String getLocCode() {
        return ed_location.getText().toString().trim();
    }

    @Override
    public void cleanViewSelectTraceId(String traceId) {
        if (!TextUtils.isEmpty(traceId)) {
            tv_palletNo.setText(traceId);
        }
        ed_commodityCode.setText("");
        ed_newNumber.setText("");
        cb_goodsRemove.setChecked(false);
    }

    @Override
    public void startMixedBlindHome() {
        Utils.start_Activity(this, MixedBlindHomeActivity.class);
        showMsg(R.string.ReceiveSuccess);
    }

    public String getModelNo() {
        return ed_modelNo.getText().toString();
    }

    public void setModelNo(String modelNo) {
        ed_modelNo.setText(modelNo);
    }

    /**
     * 件数输入框获取焦点
     */
    public void setNewNumberOnFocus(){
        getWindow().getDecorView().post(new Runnable() {
            public void run() {
                ed_newNumber.requestFocus();
            }
        });
    }

}
