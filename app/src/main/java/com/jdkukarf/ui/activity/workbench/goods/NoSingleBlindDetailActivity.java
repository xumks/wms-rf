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

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.jakewharton.rxbinding2.view.RxView;
import com.jakewharton.rxbinding2.widget.RxTextView;
import com.jdkukarf.R;
import com.jdkukarf.global.Constants;
import com.jdkukarf.model.base.BaseActivity;
import com.jdkukarf.model.entity.AsnHeardResponseEntity;
import com.jdkukarf.model.entity.ItemEntity;
import com.jdkukarf.model.entity.ProductionLotConfigEntity;
import com.jdkukarf.model.entity.ProductionPackageConfigEntity;
import com.jdkukarf.model.entity.SerialDetailEntity;
import com.jdkukarf.model.entity.SkuResponseEntity;
import com.jdkukarf.model.util.Utils;
import com.jdkukarf.presenter.NoSingleBlindDetailPresenter;
import com.jdkukarf.ui.adapter.Adapter_ReceiveGood_Add;
import com.jdkukarf.view.INoSingleBlindDetailView;
import com.jdkukarf.widget.CleanDecimalEditText;
import com.jdkukarf.widget.CleanEditText;
import com.jdkukarf.widget.ListSelectDialog;

import org.apache.http.message.BasicNameValuePair;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import butterknife.BindView;
import butterknife.OnClick;
import io.reactivex.functions.Consumer;

/**
 * Author: Jimmy Zhou
 * Date:   2019/01/10
 * Description:无单盲收详情
 */
public class NoSingleBlindDetailActivity extends BaseActivity implements INoSingleBlindDetailView {

    @BindView(R.id.tv_receiptNo)
    TextView tv_receiptNo;
    @BindView(R.id.tv_shipper_hint)
    TextView tv_shipper_hint;
    @BindView(R.id.tv_shipper)
    TextView tv_shipper;
    @BindView(R.id.ed_commodityCode)
    CleanEditText ed_commodityCode;
    @BindView(R.id.ed_goodsQuantity)
    CleanDecimalEditText ed_goodsQuantity;
    @BindView(R.id.tv_unit)
    TextView tv_unit;
    @BindView(R.id.tv_goodsQuantityEA)
    TextView tv_goodsQuantityEA;
    @BindView(R.id.ed_commodityWeight)
    CleanDecimalEditText ed_commodityWeight;
    @BindView(R.id.ed_goodsWeight)
    CleanDecimalEditText ed_goodsWeight;
    @BindView(R.id.ed_location)
    CleanEditText ed_location;
    @BindView(R.id.ed_tracking)
    CleanEditText ed_tracking;
    @BindView(R.id.tv_serial_hint)
    TextView tv_serial_hint;
    @BindView(R.id.ed_serialNunber)
    CleanEditText ed_serialNunber;
    @BindView(R.id.btn_serial)
    Button btn_serial;
    @BindView(R.id.cb_serialRemove)
    CheckBox cb_serialRemove;
    @BindView(R.id.recyclerview)
    RecyclerView mRecyclerView;
    @BindView(R.id.ll_serial)
    LinearLayout ll_serial;
    @BindView(R.id.tv_batch_hint)
    TextView tv_batch_hint;
    @BindView(R.id.ed_mash)
    CleanEditText ed_mash;
    @BindView(R.id.ll_mash)
    LinearLayout ll_mash;
    @BindView(R.id.ed_batch)
    CleanEditText ed_batch;
    @BindView(R.id.ll_batch)
    LinearLayout ll_batch;
    @BindView(R.id.ll_batch_all)
    LinearLayout ll_batch_all;
    @BindView(R.id.btn_confirm)
    Button btn_confirm;
    @BindView(R.id.btn_complete)
    Button btn_complete;

    private int resultCode = 0;
    private String selectTitle = "";
    private NoSingleBlindDetailPresenter noSingleBlindDetailPresenter;
    private AsnHeardResponseEntity asnHeardResponse;
    private SkuResponseEntity skuResponse;
    private Adapter_ReceiveGood_Add adapter;
    private List<ItemEntity> packageConfigsList = new ArrayList<>();
    private BigDecimal containerValue;//包装单位倍率
    private String uomCode;

    @Override
    protected int initContentView() {
        return R.layout.activity_no_single_blind_detail;
    }

    @Override
    protected void initView() {
        setToolBarTitle(getString(R.string.NoSingleBlindActivity));
        adapter = new Adapter_ReceiveGood_Add(this);
        mRecyclerView.setAdapter(adapter);
        GridLayoutManager layoutManager = new GridLayoutManager(this, 1);
//        layoutManager.setOrientation(LinearLayoutManager.HORIZONTAL);//设置左右划
        mRecyclerView.setLayoutManager(layoutManager);
    }

    @Override
    protected void initData() {
        noSingleBlindDetailPresenter = new NoSingleBlindDetailPresenter(this);
        asnHeardResponse = (AsnHeardResponseEntity) getIntent().getSerializableExtra("item");
        tv_receiptNo.setText(asnHeardResponse.getAsnNo());
        if (!TextUtils.isEmpty(getIntent().getStringExtra("shipperName"))) {
            tv_shipper_hint.setText(getString(R.string.shipperName));
            tv_shipper.setText(getIntent().getStringExtra("shipperName"));
        } else {
            tv_shipper_hint.setText(getString(R.string.shipperCode));
            tv_shipper.setText(asnHeardResponse.getOwnerCode());
        }
    }

    @SuppressLint("CheckResult")
    @Override
    protected void setListener() {
        //RF扫描调用事件
        //商品编码
        ed_commodityCode.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override
            public boolean onEditorAction(TextView textView, int i, KeyEvent keyEvent) {
                if (i == EditorInfo.IME_ACTION_UNSPECIFIED || i == EditorInfo.IME_ACTION_DONE) {
                    noSingleBlindDetailPresenter.getWMSRF_RC_QuerySkuByOwner();
                }
                return false;
            }
        });
        //序列号
        ed_serialNunber.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override
            public boolean onEditorAction(TextView textView, int i, KeyEvent keyEvent) {
                if (i == EditorInfo.IME_ACTION_UNSPECIFIED || i == EditorInfo.IME_ACTION_DONE) {
                    setAdapterData();
                }
                return false;
            }
        });
        RxView.clicks(btn_serial)
                .throttleFirst(1, TimeUnit.SECONDS)
                .subscribe(new Consumer<Object>() {
                    @Override
                    public void accept(Object o) throws Exception {
                        setAdapterData();
                    }
                });
        adapter.setOnItemChildClickListener(new BaseQuickAdapter.OnItemChildClickListener() {
            @Override
            public void onItemChildClick(BaseQuickAdapter adapter, View view, int position) {
                adapter.remove(position);
            }
        });
        RxTextView.textChanges(ed_goodsQuantity)
                .subscribe(new Consumer<CharSequence>() {
                    @Override
                    public void accept(CharSequence charSequence) throws Exception {
                        if (TextUtils.isEmpty(tv_unit.getText().toString().trim()) && !TextUtils.isEmpty(getQtyAsnEa())) {
                            ed_goodsQuantity.setText("");
                            showMsg(R.string.ScanOrSelectProductCode);
                            return;
                        }
                        if (!TextUtils.isEmpty(getQtyAsnEa())) {
                            try {
                                BigDecimal accept = new BigDecimal(getQtyAsnEa());
                                tv_goodsQuantityEA.setText("" + accept.multiply(containerValue));
                                switch (skuResponse.getFormatCode()) {
                                    case "NON_STANDARD_AVGWEIGHT"://非标品-平均重
                                        if (!TextUtils.isEmpty(getSkuWeight())) {
                                            ed_goodsWeight.setText("" + accept.multiply(containerValue)
                                                    .multiply(new BigDecimal(getSkuWeight())));
                                        } else {
                                            showMsg(R.string.PleaseEnterProductWeight);
                                        }
                                        break;
                                    default:
                                        ed_goodsWeight.setText("" + accept.multiply(containerValue)
                                                .multiply(BigDecimal.valueOf(skuResponse.getSkuWeight())));
                                        break;
                                }
                            } catch (Exception e) {
                            }
                        } else {
                            tv_goodsQuantityEA.setText("");
                            ed_goodsWeight.setText("");
                        }
                    }
                });
        RxTextView.textChanges(ed_commodityWeight)
                .subscribe(new Consumer<CharSequence>() {
                    @Override
                    public void accept(CharSequence charSequence) throws Exception {
                        try {
                            if ("NON_STANDARD_AVGWEIGHT".equals(skuResponse.getFormatCode())) {//非标品-平均重
                                if (!TextUtils.isEmpty(getQtyAsnEa()) && !TextUtils.isEmpty(getSkuWeight())) {
                                    ed_goodsWeight.setText("" + new BigDecimal(getQtyAsnEa()).multiply(containerValue)
                                            .multiply(new BigDecimal(getSkuWeight())));
                                } else {
                                    ed_goodsWeight.setText("");
                                }
                            }
                        } catch (Exception e) {
                        }
                    }
                });

        RxView.clicks(btn_confirm)
                .throttleFirst(1, TimeUnit.SECONDS)
                .subscribe(new Consumer<Object>() {
                    @Override
                    public void accept(Object o) throws Exception {
                        if (skuResponse == null) {
                            showMsg(R.string.SelectProductFirst);
                            return;
                        }
                        if ("Y".equals(skuResponse.getIsSerial())) {
                            if (adapter.getData() == null || adapter.getData().size() == 0) {
                                showMsg(R.string.ScanOrEnterProductSerialNumber);
                                return;
                            }
                        }
                        noSingleBlindDetailPresenter.setWMSRF_RC_SaveAsnDetail();
                    }
                });
        RxView.clicks(btn_complete)
                .throttleFirst(1, TimeUnit.SECONDS)
                .subscribe(new Consumer<Object>() {
                    @Override
                    public void accept(Object o) throws Exception {
                        noSingleBlindDetailPresenter.getWMSRF_RC_UpDateAsnHeard();
                    }
                });
    }

    @OnClick({R.id.btn_commodityCode, R.id.btn_location, R.id.tv_unit})
    void onClick(View v) {
        if (v.getId() == R.id.btn_commodityCode) {//商品编码选择
            resultCode = Constants.COMMODITY_CODE;
            selectTitle = getString(R.string.SelectProductCode);
        } else if (v.getId() == R.id.btn_location) {//库位选择
            resultCode = Constants.LOCATION_CODE;
            selectTitle = getString(R.string.SelectLocation);
        } else if (v.getId() == R.id.tv_unit) {
            if (packageConfigsList.size() == 0) {
                showMsg(R.string.GetUnitDataException);
                return;
            }
            showListSelectDialog(packageConfigsList, getString(R.string.Unit));
            return;
        }
        Utils.start_ActivityForResult(this, NoSingleBlindSelectActivity.class, resultCode,
                new BasicNameValuePair("ownerCode", getOwnerCode()),
                new BasicNameValuePair("skuCode",
                        getSkuCode().contains("(01)") ? Utils.getProductCode(getSkuCode()) : getSkuCode()),
                new BasicNameValuePair("workNo",
                        getSkuCode().contains("(09)") ? Utils.getWorkCode(getSkuCode()) : ""),
                new BasicNameValuePair("title", selectTitle));
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (data != null) {
            switch (requestCode) {
                case Constants.COMMODITY_CODE:
                    setSkuResponse((SkuResponseEntity) data.getSerializableExtra("skuItem"));
                    break;
                case Constants.LOCATION_CODE:
                    ed_location.setText(data.getStringExtra("item"));
                    break;
            }
        }
    }

    public void showListSelectDialog(final List<ItemEntity> itemEntityList, final String title) {
        final ListSelectDialog dialog = new ListSelectDialog(this, title, itemEntityList);
        dialog.setCanceledOnTouchOutside(false);
        dialog.setItemClickListener(new BaseQuickAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(BaseQuickAdapter adapter, View view, int position) {
                if (title.equals("单位")) {
                    tv_unit.setText(itemEntityList.get(position).getTitle());
                    uomCode = itemEntityList.get(position).getCode();
                    containerValue = BigDecimal.valueOf(itemEntityList.get(position).getContainerValue());
                    if (!TextUtils.isEmpty(getQtyAsnEa())) {
                        try {
                            BigDecimal accept = new BigDecimal(getQtyAsnEa());
                            tv_goodsQuantityEA.setText("" + accept.multiply(containerValue));
                            ed_goodsWeight.setText("" + accept.multiply(containerValue).multiply(BigDecimal.valueOf(skuResponse.getSkuWeight())));
                        } catch (Exception e) {
                        }
                    } else {
                        tv_goodsQuantityEA.setText("");
                        ed_goodsWeight.setText("");
                    }
                }
                dialog.dismiss();
            }
        });
        dialog.show();
    }

    private void setAdapterData() {
        if (TextUtils.isEmpty(getSerialNo())) {
            showMsg(R.string.PleaseScanOrEnterSerialNumber);
            return;
        }
        if (cb_serialRemove.isChecked()) {
            for (int i = 0; i < adapter.getData().size(); i++) {
                if (adapter.getData().get(i) instanceof SerialDetailEntity) {
                    if (Utils.getSerialNum(getSerialNo()).equals(((SerialDetailEntity) adapter.getData().get(i)).getSerialNo())) {
                        adapter.remove(i);
                        ed_serialNunber.setText("");
                        return;
                    }
                }
            }
            showMsg(R.string.SerialNumberNotAddedToList);
        } else {
            for (Object item : adapter.getData()) {
                if (item instanceof SerialDetailEntity) {
                    if (Utils.getSerialNum(getSerialNo()).equals(((SerialDetailEntity) item).getSerialNo())) {
                        showMsg(R.string.SerialNumberExistsInList);
                        return;
                    }
                }
            }
            noSingleBlindDetailPresenter.getWMSRF_RC_QuerySerialByAsnNoAndSerialNo();
        }
    }

    private void setSkuItemView() {
        ed_commodityWeight.setText("" + skuResponse.getSkuWeight());

        switch (skuResponse.getFormatCode()) {
            case "NON_STANDARD_AVGWEIGHT"://非标品-平均重
                ed_commodityWeight.setEnabled(true);
                break;
            case "NON_STANDARD_WEIGHT"://非标品-称重
                ed_goodsWeight.setEnabled(true);
                break;
        }

        if ("Y".equals(skuResponse.isSerial)) {
            tv_serial_hint.setVisibility(View.VISIBLE);
            ll_serial.setVisibility(View.VISIBLE);
            ed_goodsQuantity.setEnabled(false);
            tv_unit.setEnabled(false);
        }

        ArrayList<ProductionPackageConfigEntity> packageConfigs = skuResponse.getPackageConfigs();
        if (packageConfigs != null && packageConfigs.size() != 0) {
            tv_unit.setText(packageConfigs.get(0).getPackageName());
            uomCode = packageConfigs.get(0).getPackageCode();
            containerValue = BigDecimal.valueOf(packageConfigs.get(0).getContainerValue());
            for (ProductionPackageConfigEntity item : packageConfigs) {
                packageConfigsList.add(new ItemEntity(item.getPackageName(), item.getPackageCode(), item.getContainerValue()));
            }
        } else {
            showMsg(R.string.ScanOrSelectProductCode);
            return;
        }

        ArrayList<ProductionLotConfigEntity> lotConfigs = skuResponse.getLotConfigs();
        //O代表非必填，R代表必填，F代表隐藏
        if (lotConfigs != null && lotConfigs.size() != 0) {
            try {
                if (!"F".equals(lotConfigs.get(4).getIsNeed())) {
                    tv_batch_hint.setVisibility(View.VISIBLE);
                    ll_batch_all.setVisibility(View.VISIBLE);
                    ll_mash.setVisibility(View.VISIBLE);
                }
                if (!"F".equals(lotConfigs.get(5).getIsNeed())) {
                    tv_batch_hint.setVisibility(View.VISIBLE);
                    ll_batch_all.setVisibility(View.VISIBLE);
                    ll_batch.setVisibility(View.VISIBLE);
                }
            } catch (Exception e) {
            }
        }
    }

    public void cleanViewData() {
        skuResponse = null;
        packageConfigsList.clear();
        adapter.setNewData(new ArrayList());
        tv_serial_hint.setVisibility(View.GONE);
        ll_serial.setVisibility(View.GONE);
        tv_batch_hint.setVisibility(View.GONE);
        ll_batch_all.setVisibility(View.GONE);
        ll_mash.setVisibility(View.GONE);
        ll_batch.setVisibility(View.GONE);
        ed_goodsQuantity.setEnabled(true);
        tv_unit.setEnabled(true);
        ed_commodityWeight.setEnabled(false);
        ed_goodsWeight.setEnabled(false);
        ed_goodsQuantity.setText("");
        tv_unit.setText("");
        tv_goodsQuantityEA.setText("");
        ed_commodityWeight.setText("");
        ed_goodsWeight.setText("");
        ed_location.setText("");
        ed_tracking.setText("");
        ed_serialNunber.setText("");
        cb_serialRemove.setChecked(false);
        ed_mash.setText("");
        ed_batch.setText("");
    }

    @Override
    public String getWorkNo() {
        return Utils.getWorkCode(ed_commodityCode.getText().toString().trim());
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
    public String getLocCode() {
        return ed_location.getText().toString().trim();
    }

    @Override
    public String getAsnNo() {
        return asnHeardResponse.getAsnNo();
    }

    @Override
    public String getSerialNo() {
        return ed_serialNunber.getText().toString().trim();
    }

    @Override
    public String getTraceId() {
        if (TextUtils.isEmpty(ed_tracking.getText().toString().trim())) {
            return "*";
        } else {
            return ed_tracking.getText().toString().trim();
        }
    }

    @Override
    public String getUomCode() {
        return uomCode;
    }

    @Override
    public String getQtyAsnEa() {
        return ed_goodsQuantity.getText().toString().trim();
    }

    @Override
    public String getQtyRcvEa() {
        if (TextUtils.isEmpty(tv_goodsQuantityEA.getText().toString().trim())) {
            return "0";
        } else {
            return tv_goodsQuantityEA.getText().toString().trim();
        }
    }

    @Override
    public String getRcvWeight() {
        return ed_goodsWeight.getText().toString().trim();
    }

    @Override
    public String getSkuWeight() {
        return ed_commodityWeight.getText().toString().trim();
    }

    @Override
    public String getLotAtt05() {
        return ed_mash.getText().toString().trim();
    }

    @Override
    public String getLotAtt06() {
        return ed_batch.getText().toString().trim();
    }

    @Override
    public List<Object> getAdapterData() {
        return adapter.getData();
    }

    @Override
    public SkuResponseEntity getSkuResponse() {
        return skuResponse;
    }

    @Override
    public void addAdapterData(SerialDetailEntity serialDetail) {
        adapter.addData(serialDetail);
        ed_serialNunber.setText("");
    }

    public void setSkuResponse(SkuResponseEntity skuResponse) {
        cleanViewData();
        this.skuResponse = skuResponse;
        setSkuItemView();
        if (ed_goodsQuantity.isEnabled()) {
            ed_goodsQuantity.setText("" + Utils.getGoodsQuantity(getSkuCode()));
        }
        ed_mash.setText(Utils.getModelNo(getSkuCode()));
        ed_batch.setText(Utils.getLotNum(getSkuCode()));
    }

    @Override
    public void noSingleBlindSuccessfully() {
        Utils.start_Activity(this, NoSingleBlindActivity.class);
        showMsg(R.string.BlindReceiptSuccess);
    }

}
