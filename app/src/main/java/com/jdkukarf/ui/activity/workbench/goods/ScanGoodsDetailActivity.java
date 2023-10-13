package com.jdkukarf.ui.activity.workbench.goods;

import android.annotation.SuppressLint;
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
import com.jdkukarf.R;
import com.jdkukarf.model.base.BaseActivity;
import com.jdkukarf.model.entity.AsnResponseEntity;
import com.jdkukarf.model.entity.ItemEntity;
import com.jdkukarf.model.entity.ProductionLotConfigEntity;
import com.jdkukarf.model.entity.ProductionPackageConfigEntity;
import com.jdkukarf.model.entity.SerialDetailEntity;
import com.jdkukarf.model.util.Utils;
import com.jdkukarf.presenter.ScanGoodsDetailPresenter;
import com.jdkukarf.ui.adapter.Adapter_ReceiveGood_Add;
import com.jdkukarf.view.IScanGoodsDetailView;
import com.jdkukarf.widget.CleanEditText;
import com.jdkukarf.widget.ListSelectDialog;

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
 * Date:   2019/01/09
 * Description:扫描商品收货
 */
public class ScanGoodsDetailActivity extends BaseActivity implements IScanGoodsDetailView {

    @BindView(R.id.tv_receiptNo)
    TextView tv_receiptNo;
    @BindView(R.id.tv_codeTrace)
    TextView tv_codeTrace;
    @BindView(R.id.tv_commodityName)
    TextView tv_commodityName;
    @BindView(R.id.tv_packing)
    TextView tv_packing;
    @BindView(R.id.ed_advanceWeight)
    CleanEditText ed_advanceWeight;
    @BindView(R.id.tv_unit)
    TextView tv_unit;
    @BindView(R.id.tv_tiHi)
    TextView tv_tiHi;
    @BindView(R.id.tv_advanceNunber)
    TextView tv_advanceNunber;
    @BindView(R.id.ed_closeNunber)
    CleanEditText ed_closeNunber;
    @BindView(R.id.ed_goodsLocation)
    CleanEditText ed_goodsLocation;
    @BindView(R.id.ed_goodsTracking)
    CleanEditText ed_goodsTracking;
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

    private ArrayList<ItemEntity> packageConfigsList = new ArrayList<>();
    private ScanGoodsDetailPresenter scanGoodsDetail;
    private AsnResponseEntity asnResponse;
    private Adapter_ReceiveGood_Add adapter;
    private int containerValue = 1;//包装单位倍率
    private double qtyPlanEa = 0;

    @Override
    protected int initContentView() {
        return R.layout.activity_scan_goods_detail;
    }

    @Override
    protected void initView() {
        setToolBarTitle(getString(R.string.ScanGoodsActivity));
        adapter = new Adapter_ReceiveGood_Add(this);
        mRecyclerView.setAdapter(adapter);
        GridLayoutManager layoutManager = new GridLayoutManager(this, 1);
//        layoutManager.setOrientation(LinearLayoutManager.HORIZONTAL);//设置左右划
        mRecyclerView.setLayoutManager(layoutManager);
    }

    @Override
    protected void initData() {
        scanGoodsDetail = new ScanGoodsDetailPresenter(this);

        initDataView((AsnResponseEntity) getIntent().getSerializableExtra("item"));
    }

    @SuppressLint("CheckResult")
    @Override
    protected void setListener() {
        //RF扫描调用事件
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
        RxView.clicks(btn_confirm)
                .throttleFirst(1, TimeUnit.SECONDS)
                .subscribe(new Consumer<Object>() {
                    @Override
                    public void accept(Object o) throws Exception {
                        if ("Y".equals(asnResponse.getIsSerial())) {
                            if (adapter.getData() == null || adapter.getData().size() == 0) {
                                showMsg(R.string.ScanOrEnterProductSerialNumber);
                                return;
                            }
                            requestInterface();
                        } else {
                            try {
                                if (TextUtils.isEmpty(ed_closeNunber.getText().toString().trim()) ||
                                        Double.parseDouble(ed_closeNunber.getText().toString().trim()) == 0) {
                                    showMsg(R.string.EnterReceivedQuantity);
                                    return;
                                }
                            } catch (Exception e) {
                                showMsg(R.string.InvalidInputReceivedQuantity);
                                return;
                            }
                            double closeNunber = Double.parseDouble(ed_closeNunber.getText().toString().trim()) * containerValue;
                            if (closeNunber > qtyPlanEa) {
                                showMsg(R.string.ReceivedQuantityGreaterThanExpected);
                            } else {
                                requestInterface();
                            }
                        }
                    }
                });
    }

    @OnClick({R.id.tv_unit})
    void onClick(View v) {
        switch (v.getId()) {
            case R.id.tv_unit:
                if (packageConfigsList.size() == 0) {
                    showMsg(R.string.GetUnitDataException);
                    return;
                }
                showListSelectDialog(packageConfigsList, getString(R.string.PackagingUnit));
                break;
        }
    }

    public void requestInterface() {
        try {
            if ("R".equals(asnResponse.getLotConfigs().get(4).getIsNeed()) &&
                    TextUtils.isEmpty(ed_mash.getText().toString().trim())) {
                showMsg(R.string.EnterProductCode);
                return;
            }
            if ("R".equals(asnResponse.getLotConfigs().get(5).getIsNeed()) &&
                    TextUtils.isEmpty(ed_batch.getText().toString().trim())) {
                showMsg(R.string.EnterBatchNumber);
                return;
            }
        } catch (Exception e) {
        }
        scanGoodsDetail.setWMSRF_RC_SaveAsnDetailByTraceID();
    }

    public void showListSelectDialog(final List<ItemEntity> itemEntityList, final String title) {
        final ListSelectDialog dialog = new ListSelectDialog(this, title, itemEntityList);
        dialog.setCanceledOnTouchOutside(false);
        dialog.setItemClickListener(new BaseQuickAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(BaseQuickAdapter adapter, View view, int position) {
                if (title.equals(getString(R.string.PackagingUnit))) {
                    tv_unit.setText(itemEntityList.get(position).getTitle());
                    asnResponse.setUom(itemEntityList.get(position).getCode());
                    containerValue = itemEntityList.get(position).getContainerValue();
                    if (!TextUtils.isEmpty(ed_closeNunber.getText().toString().trim())) {
                        try {
                            double accept = Double.parseDouble(ed_closeNunber.getText().toString().trim());
                            ed_closeNunber.setText("" + (containerValue * accept));
                        } catch (Exception e) {
                        }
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
            scanGoodsDetail.getWMSRF_RC_QuerySerialByAsnNoAndSerialNo();
        }
    }

    @Override
    public AsnResponseEntity getAsnResponse() {
        return asnResponse;
    }

    @Override
    public List<Object> getAdapterData() {
        return adapter.getData();
    }

    @Override
    public double getPlanWeight() {
        try {
            return Double.parseDouble(ed_advanceWeight.getText().toString().trim());
        } catch (Exception e) {
            if (!"Y".equals(asnResponse.isSerial)) {
                showMsg(R.string.InvalidInputPreReceivedWeightSetToZero);
                ed_advanceWeight.setText("0");
            }
            return 0;
        }
    }

    @Override
    public double getQtyRcvEa() {
        try {
            return Double.parseDouble(ed_closeNunber.getText().toString().trim());
        } catch (Exception e) {
            if (!"Y".equals(asnResponse.isSerial)) {
                showMsg(R.string.InvalidInputCurrentQuantitySetToZero);
                ed_closeNunber.setText("0");
            }
            return 0;
        }
    }

    @Override
    public String getToLoc() {
        return ed_goodsLocation.getText().toString().trim();
    }

    @Override
    public String getToId() {
        if (TextUtils.isEmpty(ed_goodsTracking.getText().toString().trim())) {
            return "*";
        } else {
            return ed_goodsTracking.getText().toString().trim();
        }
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
    public String getSerialNo() {
        return ed_serialNunber.getText().toString().trim();
    }

    @Override
    public void scanGoodsSuccessfully() {
//        Bundle bundle = new Bundle();
//        bundle.putString(Constants.BROADCAST_CODE, "clean");
//        Intent i = new Intent(Constants.BROADCAST_ACTION);
//        i.putExtras(bundle);
//        sendBroadcast(i);
        if (TextUtils.equals(getIntent().getStringExtra("type"),"sap")){
            Utils.start_Activity(this, ScanGoodsSapActivity.class);
        }else {
            Utils.start_Activity(this, ScanGoodsActivity.class);
        }
        showMsg(R.string.ScanProductReceivedSuccessfully);
    }

    @Override
    public void addAdapterData(SerialDetailEntity serialDetail) {
        adapter.addData(serialDetail);
        ed_serialNunber.setText("");
    }

    @Override
    public void updateView() {
        if (getQtyRcvEa() == 0 && getAdapterData().size() > 0) {
            showMsg(getString(R.string.ReceivingWithSerialNumber) + getAdapterData().size() + getString(R.string.Piece));
            adapter.setNewData(new ArrayList());
            ed_batch.setText("");
            ed_mash.setText("");
        } else if (getQtyRcvEa() > 0 && getAdapterData().size() == 0) {
            showMsg(getString(R.string.ProductReceived) + getQtyRcvEa() + getString(R.string.Piece));
            asnResponse.setQtyPlanEa(asnResponse.getQtyPlanEa() - getQtyRcvEa());
            tv_advanceNunber.setText("" + asnResponse.getQtyPlanEa());//预收数
            qtyPlanEa = asnResponse.getQtyPlanEa();
            ed_goodsLocation.setText("");
            ed_closeNunber.setText("");
            ed_batch.setText("");
            ed_mash.setText("");
        } else {
            showMsg(getString(R.string.Received) + (getQtyRcvEa() + getAdapterData().size()) + getString(R.string.Piece));
            adapter.setNewData(new ArrayList());
            asnResponse.setQtyPlanEa(asnResponse.getQtyPlanEa() - getQtyRcvEa());
            tv_advanceNunber.setText("" + asnResponse.getQtyPlanEa());//预收数
            qtyPlanEa = asnResponse.getQtyPlanEa();
            ed_goodsLocation.setText("");
            ed_closeNunber.setText("");
            ed_batch.setText("");
            ed_mash.setText("");
        }

        scanGoodsDetail.getWMSRF_RC_QueryAsnDetailByTraceIDOrSku();
    }

    @Override
    public void initDataView(AsnResponseEntity asnResponse) {
        this.asnResponse = asnResponse;

        tv_receiptNo.setText(asnResponse.getAsnNo());//入库单号
        tv_codeTrace.setText(asnResponse.getToId());//码盘跟踪号
        tv_commodityName.setText(asnResponse.getSkuName());//商品名称
        tv_packing.setText(asnResponse.getCdpaFormat());//包装规格
        tv_tiHi.setText("" + asnResponse.getCdprTI() + " * " + asnResponse.getCdprHI());//TI*HI
        ed_advanceWeight.setText("" + asnResponse.getPlanWeight());//预收重量
        tv_advanceNunber.setText("" + asnResponse.getQtyPlanEa());//预收数
        qtyPlanEa = asnResponse.getQtyPlanEa();
        ed_mash.setText(asnResponse.getLotAtt05());//番号
        ed_batch.setText(asnResponse.getLotAtt06());//批号

        if ("Y".equals(asnResponse.isSerial)) {
            tv_serial_hint.setVisibility(View.VISIBLE);
            ll_serial.setVisibility(View.VISIBLE);
            ed_advanceWeight.setEnabled(false);
            ed_closeNunber.setEnabled(false);
        } else {
            getWindow().getDecorView().post(new Runnable() {
                @Override
                public void run() {
                    ed_closeNunber.requestFocus();
                }
            });

        }

        ArrayList<ProductionPackageConfigEntity> packageConfigs = asnResponse.getPackageConfigs();
        if (packageConfigs != null && packageConfigs.size() != 0) {
            for (ProductionPackageConfigEntity item : packageConfigs) {
                packageConfigsList.add(new ItemEntity(item.getPackageName(), item.getPackageCode(), item.getContainerValue()));
                if (asnResponse.getUom().equals(item.getPackageCode())) {
                    tv_unit.setText(item.getPackageName());//包装单位
                }
            }
        } else {
            showMsg(R.string.GetUnitDataException);
            return;
        }

        ArrayList<ProductionLotConfigEntity> lotConfigs = asnResponse.getLotConfigs();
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
}
