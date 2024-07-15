package com.jdkukarf.ui.activity.workbench.goods;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.jakewharton.rxbinding2.view.RxView;
import com.jakewharton.rxbinding2.widget.RxTextView;
import com.jakewharton.rxbinding2.widget.TextViewAfterTextChangeEvent;
import com.jdkukarf.R;
import com.jdkukarf.global.Constants;
import com.jdkukarf.model.base.BaseActivity;
import com.jdkukarf.model.entity.AsnHeardResponseEntity;
import com.jdkukarf.model.entity.ItemEntity;
import com.jdkukarf.model.entity.OwnerDetailResponseEntity;
import com.jdkukarf.model.util.Utils;
import com.jdkukarf.presenter.NoSingleBlindPresenter;
import com.jdkukarf.view.INoSingleBlindView;
import com.jdkukarf.widget.CleanEditText;
import com.jdkukarf.widget.ListSelectDialog;

import org.apache.http.message.BasicNameValuePair;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

import butterknife.BindView;
import butterknife.OnClick;
import io.reactivex.functions.Consumer;

/**
 * Author: Jimmy Zhou
 * Date:   2019/01/10
 * Description:无单盲收
 */
public class NoSingleBlindActivity extends BaseActivity implements INoSingleBlindView {

    @BindView(R.id.ed_shipper)
    CleanEditText ed_shipper;
    @BindView(R.id.tv_warehouseType)
    TextView tv_warehouseType;
    @BindView(R.id.ed_supplier)
    CleanEditText ed_supplier;
    @BindView(R.id.ed_carriers)
    CleanEditText ed_carriers;
    @BindView(R.id.btn_create)
    Button btn_create;
    private TextView toolBarRight;

    private int resultCode = 0;
    private String selectTitle = "";
    private ArrayList<ItemEntity> warehouseConfigsList = new ArrayList<>();
    private NoSingleBlindPresenter noSingleBlindPresenter;
    private String asnType;
    private OwnerDetailResponseEntity shipper;
    private OwnerDetailResponseEntity supplier;
    private OwnerDetailResponseEntity carriers;
    private boolean isShipper = true;

    @Override
    protected int initContentView() {
        return R.layout.activity_no_single_blind;
    }

    @Override
    protected void initView() {
        setToolBarTitle(getString(R.string.NoSingleBlindActivity));
        toolBarRight = getToolBarRight();
        toolBarRight.setVisibility(View.VISIBLE);
        toolBarRight.setText(getString(R.string.SelectReceiptNote));
    }

    @Override
    protected void initData() {
        noSingleBlindPresenter = new NoSingleBlindPresenter(this);
        warehouseConfigsList.add(new ItemEntity(getString(R.string.PurchaseReceipt), "PI"));
        warehouseConfigsList.add(new ItemEntity(getString(R.string.TransferIn), "AI"));
        warehouseConfigsList.add(new ItemEntity(getString(R.string.ReturnReceipt), "RI"));
        warehouseConfigsList.add(new ItemEntity(getString(R.string.ExchangeReceipt), "EI"));
        warehouseConfigsList.add(new ItemEntity(getString(R.string.CompletionReceipt), "MI"));
        warehouseConfigsList.add(new ItemEntity(getString(R.string.MiscellaneousReceipt), "OI"));
    }

    @SuppressLint("CheckResult")
    @Override
    protected void setListener() {
        setToolBarRightl(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Utils.start_ActivityForResult(NoSingleBlindActivity.this, NoSingleBlindSelectActivity.class,
                        Constants.WAREHOUSE_CODE,
                        new BasicNameValuePair("title", getString(R.string.SelectReceiptNote)));
            }
        });
        RxView.clicks(btn_create)
                .throttleFirst(1, TimeUnit.SECONDS)
                .subscribe(new Consumer<Object>() {
                    @Override
                    public void accept(Object o) throws Exception {
                        if (isShipper) {
                            noSingleBlindPresenter.getWMSRF_RC_SaveAsnHeard();
                        } else {
                            showMsg(R.string.OwnerMismatch);
                        }
                    }
                });
        RxView.clicks(tv_warehouseType)
                .throttleFirst(300, TimeUnit.MILLISECONDS)
                .subscribe(new Consumer<Object>() {
                    @Override
                    public void accept(Object o) throws Exception {
                        showListSelectDialog(warehouseConfigsList);
                    }
                });
        RxTextView.afterTextChangeEvents(ed_shipper)
                .subscribe(new Consumer<TextViewAfterTextChangeEvent>() {
                    @Override
                    public void accept(TextViewAfterTextChangeEvent textViewAfterTextChangeEvent) throws Exception {
                        if (TextUtils.isEmpty(ed_shipper.getText().toString().trim())) {
                            shipper = null;
                            isShipper = true;
                        } else if (shipper != null && !shipper.getEbcuNameCn().equals(ed_shipper.getText().toString().trim())) {
                            isShipper = false;
                        } else if (shipper != null && shipper.getEbcuNameCn().equals(ed_shipper.getText().toString().trim())) {
                            isShipper = true;
                        }
                    }
                });
    }

    @OnClick({R.id.btn_shipper, R.id.btn_supplier, R.id.btn_carriers})
    void onClick(View v) {
        if (v.getId() == R.id.btn_shipper) {//货主选择
            resultCode = Constants.SHIPPER_CODE;
            selectTitle = getString(R.string.SelectShipper);
        } else if (v.getId() == R.id.btn_supplier) {//供应商选择
            resultCode = Constants.SUPPLIER_CODE;
            selectTitle = getString(R.string.SelectSupplier);
        } else if (v.getId() == R.id.btn_carriers) {//承运商选择
            resultCode = Constants.CARRIERS_CODE;
            selectTitle = getString(R.string.SelectCarrier);
        }
        Utils.start_ActivityForResult(this, NoSingleBlindSelectActivity.class, resultCode,
                new BasicNameValuePair("title", selectTitle));
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (data != null) {
            switch (requestCode) {
                case Constants.WAREHOUSE_CODE:
                    break;
                case Constants.SHIPPER_CODE:
                    shipper = (OwnerDetailResponseEntity) data.getSerializableExtra("ownerDetail");
                    ed_shipper.setText(shipper.getEbcuNameCn());
                    isShipper = true;
                    break;
                case Constants.SUPPLIER_CODE:
                    supplier = (OwnerDetailResponseEntity) data.getSerializableExtra("ownerDetail");
                    ed_supplier.setText(supplier.getEbcuNameCn());
                    break;
                case Constants.CARRIERS_CODE:
                    carriers = (OwnerDetailResponseEntity) data.getSerializableExtra("ownerDetail");
                    ed_carriers.setText(carriers.getEbcuNameCn());
                    break;

            }
        }
    }

    public void showListSelectDialog(final List<ItemEntity> itemEntityList) {
        final ListSelectDialog dialog = new ListSelectDialog(this, getString(R.string.InboundOrderType), itemEntityList);
        dialog.setCanceledOnTouchOutside(false);
        dialog.setItemClickListener(new BaseQuickAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(BaseQuickAdapter adapter, View view, int position) {
                tv_warehouseType.setText(itemEntityList.get(position).getTitle());
                asnType = itemEntityList.get(position).getCode();
                dialog.dismiss();
            }
        });
        dialog.show();
    }

    @Override
    public String getOwnerCode() {
        if (shipper != null) {
            return shipper.getPmCode();
        } else {
            return "";
        }
    }

    @Override
    public String getSupplierCode() {
        if (supplier != null && !TextUtils.isEmpty(ed_supplier.getText().toString().trim())) {
            return supplier.getPmCode();
        } else {
            return "";
        }
    }

    @Override
    public String getCarrierCode() {
        if (carriers != null && !TextUtils.isEmpty(ed_carriers.getText().toString().trim())) {
            return carriers.getPmCode();
        } else {
            return "";
        }
    }

    @Override
    public String getAsnType() {
        return asnType;
    }

    @Override
    public void startNoSingleBlindDetail(AsnHeardResponseEntity asnHeardResponse) {
        Utils.start_Activity(NoSingleBlindActivity.this, NoSingleBlindDetailActivity.class,
                "item", asnHeardResponse,
                new BasicNameValuePair("shipperName", shipper.getEbcuNameCn()));
        supplier = null;
        carriers = null;
        asnType = null;
        tv_warehouseType.setText(getString(R.string.selectPlease));
        ed_shipper.setText("");
        ed_supplier.setText("");
        ed_carriers.setText("");
    }
}
