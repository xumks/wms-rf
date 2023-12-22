package com.jdkukarf.ui.activity.workbench.goods;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.KeyEvent;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.Button;
import android.widget.TextView;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.jakewharton.rxbinding2.view.RxView;
import com.jdkukarf.R;
import com.jdkukarf.model.base.BaseRecyclerViewActivity;
import com.jdkukarf.model.entity.AsnHeardResponseEntity;
import com.jdkukarf.model.entity.BaseEntity;
import com.jdkukarf.model.entity.GetQcQualityControlTreeParentIdEntity;
import com.jdkukarf.model.entity.ItemEntity;
import com.jdkukarf.model.entity.LocCodeModelResponseEntity;
import com.jdkukarf.model.entity.OwnerDetailResponseEntity;
import com.jdkukarf.model.entity.RfAsnDetailEntity;
import com.jdkukarf.model.entity.RfCostCenterEntity;
import com.jdkukarf.model.entity.RfSeleteDetailEntity;
import com.jdkukarf.model.entity.RfU9IdEntity;
import com.jdkukarf.model.entity.RfU9WhCodeEntity;
import com.jdkukarf.model.entity.SkuInfoEntity;
import com.jdkukarf.model.entity.SkuResponseEntity;
import com.jdkukarf.model.entity.TraceIdsEntity;
import com.jdkukarf.model.util.Utils;
import com.jdkukarf.presenter.NoSingleBlindSelectPresenter;
import com.jdkukarf.ui.adapter.Adapter_GoodsSelectListItem;
import com.jdkukarf.view.INoSingleBlindSelectView;
import com.jdkukarf.widget.CleanEditText;
import com.jdkukarf.widget.ListSelectDialog;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;
import butterknife.BindView;
import butterknife.OnClick;
import io.reactivex.functions.Consumer;

/**
 * Author: Jimmy Zhou
 * Date:   2019/01/10
 * Description:无单盲收各种选择列表
 */
public class NoSingleBlindSelectActivity extends BaseRecyclerViewActivity<NoSingleBlindSelectPresenter>
        implements INoSingleBlindSelectView {

    @BindView(R.id.tv_scan_title)
    TextView tv_scan_title;
    @BindView(R.id.ed_scan_content)
    CleanEditText ed_scan_content;
    @BindView(R.id.btn_query)
    Button btn_query;
    @BindView(R.id.tv_hint)
    TextView tv_hint;
    @BindView(R.id.recyclerview)
    RecyclerView mRecyclerView;
    @BindView(R.id.swipeLayout)
    SwipeRefreshLayout mSwipeRefreshLayout;

    private ArrayList<ItemEntity> configsList = new ArrayList<>();
    private int adapterPosition = 0;
    private String scanCode = "pmCode";

    @Override
    public void setHintVisibility(int v) {
        tv_hint.setVisibility(v);
    }

    @Override
    protected SwipeRefreshLayout getSwipeRefreshLayout() {
        return mSwipeRefreshLayout;
    }

    @Override
    protected RecyclerView getRecyclerView() {
        return mRecyclerView;
    }

    @Override
    protected NoSingleBlindSelectPresenter getPresenter() {
        return new NoSingleBlindSelectPresenter(this);
    }

    @Override
    protected BaseQuickAdapter getAdapter() {
//        switch (getIntent().getStringExtra("title")) {
//            case "选择入库单":
//            case "选择货主":
//            case "选择供应商":
//            case "选择承运商":
//            case "选择库位":
//            case "选择经手部门":
//            case "选择单据类型":
//            case "选择项目":
//            case "查询料号":
//            case "选择托盘号":
//            case "选择调入货主":
//            case "选择调入仓库":
//            case "选择成本中心":
        if (getString(R.string.SelectReceiptNote).equals(getIntent().getStringExtra("title"))
                || getString(R.string.SelectOwner).equals(getIntent().getStringExtra("title"))
                || getString(R.string.SelectSupplier).equals(getIntent().getStringExtra("title"))
                || getString(R.string.SelectCarrier).equals(getIntent().getStringExtra("title"))
                || getString(R.string.SelectLocation).equals(getIntent().getStringExtra("title"))
                || getString(R.string.SelectDepartment).equals(getIntent().getStringExtra("title"))
                || getString(R.string.SelectDocumentType).equals(getIntent().getStringExtra("title"))
                || getString(R.string.SelectProject).equals(getIntent().getStringExtra("title"))
                || getString(R.string.queryMaterialsIssue).equals(getIntent().getStringExtra("title"))
                || getString(R.string.SelectPalletNumber).equals(getIntent().getStringExtra("title"))
                || getString(R.string.SelectTransferInOwner).equals(getIntent().getStringExtra("title"))
                || getString(R.string.SelectInboundWarehouse).equals(getIntent().getStringExtra("title"))
                || getString(R.string.CostCenterSelection).equals(getIntent().getStringExtra("title"))
        ) {
            return new Adapter_GoodsSelectListItem(R.layout.item_blind_select, this);

        }
//            case "选择收货质检细则":
//            case "质检细则":
        else if (getString(R.string.SelectReceiptQualityInspectionRules).equals(getIntent().getStringExtra("title"))
                || getString(R.string.QualityInspectionRules).equals(getIntent().getStringExtra("title"))) {
            return new Adapter_GoodsSelectListItem(R.layout.item_blind_select2, this);

        }
//            default:
        else {
            return new Adapter_GoodsSelectListItem(R.layout.item_goods_list, this);

        }
    }

//    }

    @Override
    protected int initContentView() {
        return R.layout.activity_no_single_blind_select;
    }

    @Override
    protected void initData() {
        setToolBarTitle(getActivityTitle());
        initAndClick(true);
        presenter.loadData();
    }

    @SuppressLint("CheckResult")
    @Override
    protected void setListener() {
        super.setListener();
        //RF扫描调用事件
        ed_scan_content.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override
            public boolean onEditorAction(TextView textView, int i, KeyEvent keyEvent) {
                if (i == EditorInfo.IME_ACTION_UNSPECIFIED || i == EditorInfo.IME_ACTION_DONE) {
                    setScanContent();
                    try {
                        ed_scan_content.postDelayed(new Runnable() {
                            @Override
                            public void run() {
                                ed_scan_content.clearFocus();
                                ed_scan_content.requestFocus();
                            }
                        }, 200);
                    } catch (Exception ignored) {
                    }
                }
                return false;
            }
        });
        RxView.clicks(btn_query)
                .throttleFirst(1, TimeUnit.SECONDS)
                .subscribe(new Consumer<Object>() {
                    @Override
                    public void accept(Object o) throws Exception {
                        setScanContent();
                    }
                });
        RxView.clicks(tv_hint)
                .throttleFirst(300, TimeUnit.MILLISECONDS)
                .subscribe(new Consumer<Object>() {
                    @Override
                    public void accept(Object o) throws Exception {
                        onRefresh();
                    }
                });
        adapter.setOnItemClickListener(new BaseQuickAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(BaseQuickAdapter adapter, View view, int position) {
                adapterPosition = position;
                initAndClick(false);
            }
        });
    }

    @OnClick({R.id.tv_scan_title})
    void onClick(View v) {
        switch (v.getId()) {
            case R.id.tv_scan_title:
                showListSelectDialog(configsList, getString(R.string.SearchCriteria));
                break;
        }
    }

    public void showListSelectDialog(final List<ItemEntity> itemEntityList, final String title) {
        final ListSelectDialog dialog = new ListSelectDialog(this, title, itemEntityList);
        dialog.setCanceledOnTouchOutside(false);
        dialog.setItemClickListener(new BaseQuickAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(BaseQuickAdapter adapter, View view, int position) {
                tv_scan_title.setText(itemEntityList.get(position).getTitle());
                scanCode = itemEntityList.get(position).getCode();
            }
        });
        dialog.show();
    }

    public void initAndClick(Boolean isInit) {
//        switch (getActivityTitle()) {
//            case "选择入库单":
        if (getString(R.string.SelectReceiptNote).equals(getActivityTitle())) {
            if (isInit == null) {
                presenter.getWMSRF_QueryAsnHeader();
            } else if (isInit) {
                tv_scan_title.setText(getString(R.string.InboundOrderNumber));
                tv_scan_title.setEnabled(false);
                tv_scan_title.setCompoundDrawables(null, null, null, null);
            } else {
                Utils.start_Activity(NoSingleBlindSelectActivity.this, NoSingleBlindDetailActivity.class,
                        "item", (AsnHeardResponseEntity) adapter.getItem(adapterPosition));
            }
        }
//            case "选择货主":
//            case "选择供应商":
//            case "选择承运商":
        if (getString(R.string.SelectShipper).equals(getActivityTitle())
                || getString(R.string.SelectSupplier).equals(getActivityTitle())
                || getString(R.string.SelectCarrier).equals(getActivityTitle())
        ) {
            if (isInit == null) {
                presenter.getWMSRF_RC_QuerySupplier();
            } else if (isInit) {
                if (getString(R.string.SelectShipper).equals(getActivityTitle())) {
                    tv_scan_title.setText(getString(R.string.OwnerCode));
                    configsList.add(new ItemEntity(getString(R.string.OwnerCode), "pmCode"));
                    configsList.add(new ItemEntity(getString(R.string.OwnerName), "ebcuNameCn"));
                } else if (getString(R.string.SelectSupplier).equals(getActivityTitle())) {
                    tv_scan_title.setText(getString(R.string.SupplierCode));
                    scanCode = "ebcuNameEn";
                    configsList.add(new ItemEntity(getString(R.string.SupplierCode), "ebcuNameEn"));
                    configsList.add(new ItemEntity(getString(R.string.SupplierName), "ebcuNameCn"));
                } else if (getString(R.string.SelectCarrier).equals(getActivityTitle())) {
                    tv_scan_title.setText(getString(R.string.CarrierCode));
                    configsList.add(new ItemEntity(getString(R.string.CarrierCode), "pmCode"));
                    configsList.add(new ItemEntity(getString(R.string.CarrierName), "ebcuNameCn"));
                }
            } else {
                resultIntent("ownerDetail", ((OwnerDetailResponseEntity) adapter.getItem(adapterPosition)));
            }
        }

//            case "选择商品":
        if (getString(R.string.SelectProduct).equals(getActivityTitle())) {
            if (isInit == null) {
                presenter.getRfGetSkuDetail();
            } else if (isInit) {
                tv_scan_title.setText(getString(R.string.ProductCode2));
                tv_scan_title.setEnabled(false);
                tv_scan_title.setCompoundDrawables(null, null, null, null);
                ed_scan_content.setText(getIntent().getStringExtra("skuCode"));
            } else {
                resultIntent("skuItem", (SkuInfoEntity) adapter.getItem(adapterPosition));
            }
        }

//            case "选择商品编码":
        if (getString(R.string.SelectProductCode).equals(getActivityTitle())) {
            if (isInit == null) {
                presenter.getWMSRF_RC_QuerySkuByOwner();
            } else if (isInit) {
                tv_scan_title.setText(getString(R.string.ProductCode2));
                tv_scan_title.setEnabled(false);
                tv_scan_title.setCompoundDrawables(null, null, null, null);
                ed_scan_content.setText(getIntent().getStringExtra("skuCode"));
            } else {
                resultIntent("skuItem", (SkuResponseEntity) adapter.getItem(adapterPosition));
            }
        }

//            case "选择库位":
        if (getString(R.string.SelectLocation).equals(getActivityTitle())) {
            if (isInit == null) {
                presenter.getWMSRF_RC_QueryLoc();
            } else if (isInit) {
                tv_scan_title.setText(getString(R.string.LocationCode));
                scanCode = "locCode";
                configsList.add(new ItemEntity(getString(R.string.LocationCode), "locCode"));
                configsList.add(new ItemEntity(getString(R.string.WarehouseZone), "zoneCode"));
                configsList.add(new ItemEntity(getString(R.string.LocationType), "locType"));
            } else {
                resultIntent(((LocCodeModelResponseEntity) adapter.getItem(adapterPosition)).getLocCode());
            }
        }

//            case "选择经手部门":
//            case "选择单据类型":
//            case "选择项目":
        if (getString(R.string.SelectDepartment).equals(getActivityTitle())
                || getString(R.string.SelectDocumentType).equals(getActivityTitle())
                || getString(R.string.SelectProject).equals(getActivityTitle())
        ) {
            if (isInit == null) {
                presenter.getWMSRF_RC_QuerySelectBox();
            } else if (isInit) {
                scanCode = "code";
                if (getString(R.string.SelectDepartment).equals(getActivityTitle())) {
                    tv_scan_title.setText(getString(R.string.DepartmentCode));
                    configsList.add(new ItemEntity(getString(R.string.DepartmentCode), "code"));
                    configsList.add(new ItemEntity(getString(R.string.DepartmentName), "name"));
                } else if (getString(R.string.SelectDocumentType).equals(getActivityTitle())) {
                    tv_scan_title.setText(getString(R.string.DocumentCode));
                    configsList.add(new ItemEntity(getString(R.string.DocumentCode), "code"));
                    configsList.add(new ItemEntity(getString(R.string.DocumentName), "name"));
                } else if (getString(R.string.SelectProject).equals(getActivityTitle())) {
                    tv_scan_title.setText(getString(R.string.ProjectCode));
                    configsList.add(new ItemEntity(getString(R.string.ProjectCode), "code"));
                    configsList.add(new ItemEntity(getString(R.string.ProjectName), "name"));
                }
            } else {
                resultIntent("rfSeleteDetail", (RfSeleteDetailEntity) adapter.getItem(adapterPosition));
            }
        }

//            case "查询料号":
        if (getString(R.string.queryMaterialsIssue).equals(getActivityTitle())) {
            if (isInit == null) {
                presenter.getRfSeeDetail();
            } else if (isInit) {
                tv_scan_title.setText(getString(R.string.commodityCode));
                tv_scan_title.setEnabled(false);
                tv_scan_title.setCompoundDrawables(null, null, null, null);
            }
        }

//            case "选择托盘号":
        if (getString(R.string.SelectPalletNumber).equals(getActivityTitle())) {
            if (isInit == null) {
                presenter.getGetTraceIdByAsnNo();
            } else if (isInit) {
                tv_scan_title.setVisibility(View.GONE);
                ed_scan_content.setText(getTraceId());
            } else {
                resultIntent("traceIds", (TraceIdsEntity) adapter.getItem(adapterPosition));
            }
        }

//            case "选择调入货主":
        if (getString(R.string.SelectTransferInOwner).equals(getActivityTitle())) {
            if (isInit == null) {
                presenter.getRfGetU9Id();
            } else if (isInit) {
                tv_scan_title.setVisibility(View.GONE);
            } else {
                resultIntent("rfU9Id", (RfU9IdEntity) adapter.getItem(adapterPosition));
            }
        }

//            case "选择调入仓库":
        if (getString(R.string.SelectInboundWarehouse).equals(getActivityTitle())) {
            if (isInit == null) {
                presenter.getRfGetU9WhCode();
            } else if (isInit) {
                tv_scan_title.setVisibility(View.GONE);
            } else {
                resultIntent("rfU9WhCode", (RfU9WhCodeEntity) adapter.getItem(adapterPosition));
            }
        }

//            case "选择成本中心":
        if (getString(R.string.CostCenterSelection).equals(getActivityTitle())) {
            if (isInit == null) {
                presenter.getRfCostCenterData();
            } else if (isInit) {
                tv_scan_title.setVisibility(View.GONE);
            } else {
                resultIntent("rfCostCenterEntity", (RfCostCenterEntity) adapter.getItem(adapterPosition));
            }
        }

//            case "选择收货质检细则":
        if (getString(R.string.SelectReceiptQualityInspectionRules).equals(getActivityTitle())) {
            if (isInit == null) {
                showMsg(R.string.CallSelectReceiptQualityInspectionRulesAPI);
            } else if (isInit) {
                tv_scan_title.setText(getString(R.string.InspectionRuleCode));
                tv_scan_title.setEnabled(false);
                tv_scan_title.setCompoundDrawables(null, null, null, null);
            } else {
                resultIntent("rfCostCenterEntity", (RfCostCenterEntity) adapter.getItem(adapterPosition));
            }
        }

//            case "质检细则":
        if (getString(R.string.QualityInspectionRules).equals(getActivityTitle())) {

            if (isInit == null) {
                presenter.getQcQualityControlTreeParentId();
            } else if (isInit) {
                tv_scan_title.setText(getString(R.string.DefectCode));
                tv_scan_title.setEnabled(false);
                tv_scan_title.setCompoundDrawables(null, null, null, null);
            } else {
                resultIntent("getQcQualityControlTreeParentIdEntity", (GetQcQualityControlTreeParentIdEntity) adapter.getItem(adapterPosition));
            }
        }

    }

    @Override
    public String getActivityTitle() {
        return getIntent().getStringExtra("title");
    }

    @Override
    public String getLocType() {
        return getIntent().getStringExtra("locType");
    }

    @Override
    public String getReceiptNo() {
        return ed_scan_content.getText().toString().trim();
    }

    @Override
    public String getOwnerCode() {
        return getIntent().getStringExtra("ownerCode");
    }

    @Override
    public String getAsnType() {
        return getIntent().getStringExtra("asnType");
    }

    @Override
    public String getOrderType() {
        return getIntent().getStringExtra("orderType");
    }

    @Override
    public String getAsnNo() {
        return getIntent().getStringExtra("asnNo");
    }

    @Override
    public String getTraceId() {
        return getIntent().getStringExtra("traceId");
    }

    @Override
    public String getWorkNo() {
        return getIntent().getStringExtra("workNo");
    }

    @Override
    public String getQualityControlTreeParentId() {
        return getIntent().getStringExtra("qualityControlTreeParentId");
    }

    @Override
    public void addAllAsnHeard(List<AsnHeardResponseEntity> asnHeardResponse) {
        adapter.setNewData(asnHeardResponse);
    }

    @Override
    public void addDataAsnHeard(List<AsnHeardResponseEntity> asnHeardResponse) {
        adapter.addData(asnHeardResponse);
        adapter.loadMoreComplete();
    }

    @Override
    public void addAllOwnerDetail(List<OwnerDetailResponseEntity> ownerDetailResponse) {
        listData.addAll(ownerDetailResponse);
        adapter.setNewData(ownerDetailResponse);
    }

    @Override
    public void addAllSku(List<SkuResponseEntity> skuResponse) {
        adapter.setNewData(skuResponse);
    }

    @Override
    public void addDataSku(List<SkuResponseEntity> skuResponse) {
        adapter.addData(skuResponse);
        adapter.loadMoreComplete();
    }

    @Override
    public void addAllLocCodeModel(List<LocCodeModelResponseEntity> locCodeModelResponse) {
        listData.addAll(locCodeModelResponse);
        adapter.setNewData(locCodeModelResponse);
    }

    @Override
    public void addAllRfSeleteDetail(List<RfSeleteDetailEntity> rfSeleteDetail) {
        listData.addAll(rfSeleteDetail);
        adapter.setNewData(rfSeleteDetail);
    }

    @Override
    public void addAllRfAsnDetail(List<RfAsnDetailEntity> rfAsnDetail) {
        listData.addAll(rfAsnDetail);
        adapter.setNewData(rfAsnDetail);
    }

    @Override
    public void addAllTraceIds(List<TraceIdsEntity> traceIds) {
        adapter.setNewData(traceIds);
    }

    @Override
    public void addAllRfU9Id(List<RfU9IdEntity> rfU9Id) {
        adapter.setNewData(rfU9Id);
    }

    @Override
    public void addAllRfU9WhCode(List<RfU9WhCodeEntity> rfU9WhCode) {
        adapter.setNewData(rfU9WhCode);
    }

    @Override
    public void addAllSkuInfo(List<SkuInfoEntity> skuInfo) {
        adapter.setNewData(skuInfo);
    }

    @Override
    public void addDataSkuInfo(List<SkuInfoEntity> skuInfo) {
        adapter.addData(skuInfo);
        adapter.loadMoreComplete();
    }

    @Override
    public void addAllRfCostCenterEntity(List<RfCostCenterEntity> rfCostCenterEntitys) {
        listData.addAll(rfCostCenterEntitys);
        adapter.setNewData(rfCostCenterEntitys);
    }

    @Override
    public void addAllGetQcQualityControlTreeParentIdEntity(List<GetQcQualityControlTreeParentIdEntity> getQcQualityControlTreeParentIdEntities) {
        adapter.setNewData(getQcQualityControlTreeParentIdEntities);
    }

    public void setScanContent() {
        String scan;
        if (getString(R.string.SelectProductCode).equals(getActivityTitle())) {
            if (!TextUtils.isEmpty(Utils.getProductCode(ed_scan_content.getText().toString().trim()))) {
                ed_scan_content.setText(Utils.getProductCode(ed_scan_content.getText().toString().trim()));
            }
        }
        scan = ed_scan_content.getText().toString().trim();
//        switch (getActivityTitle()) {
//            case "选择入库单":
//            case "选择商品":
//            case "选择商品编码":
//            case "选择托盘号":
//            case "选择调入货主":
//            case "选择调入仓库":
        if (getString(R.string.SelectReceiptNote).equals(getActivityTitle())
        ||getString(R.string.SelectProduct).equals(getActivityTitle())
        ||getString(R.string.SelectProductCode).equals(getActivityTitle())
        ||getString(R.string.SelectPalletNumber).equals(getActivityTitle())
        ||getString(R.string.SelectTransferInOwner).equals(getActivityTitle())
        ||getString(R.string.SelectInboundWarehouse).equals(getActivityTitle())
        ){
            onRefresh();
        }

//                break;
//            case "选择货主":
//            case "选择供应商":
//            case "选择承运商":

        if (getString(R.string.SelectOwner).equals(getActivityTitle())
                ||getString(R.string.SelectSupplier).equals(getActivityTitle())
                ||getString(R.string.SelectCarrier).equals(getActivityTitle())
        ){
            if (TextUtils.isEmpty(scan)) {
                adapter.setNewData(listData);
                return;
            } else {
                adapter.setNewData(new ArrayList());
            }
            for (Object item : listData) {
                if (item instanceof OwnerDetailResponseEntity) {
                    switch (scanCode) {
                        case "pmCode":
                            if (!TextUtils.isEmpty(((OwnerDetailResponseEntity) item).getPmCode()) && ((OwnerDetailResponseEntity) item).getPmCode().contains(scan)) {
                                adapter.addData(item);
                            }
                            break;
                        case "ebcuNameCn":
                            if (!TextUtils.isEmpty(((OwnerDetailResponseEntity) item).getEbcuNameCn()) && ((OwnerDetailResponseEntity) item).getEbcuNameCn().contains(scan)) {
                                adapter.addData(item);
                            }
                            break;
                        case "ebcuNameEn":
                            if (!TextUtils.isEmpty(((OwnerDetailResponseEntity) item).getEbcuNameEn()) && ((OwnerDetailResponseEntity) item).getEbcuNameEn().contains(scan)) {
                                adapter.addData(item);
                            }
                            break;
                    }
                }
            }
        }

//                break;
//            case "选择库位":
        if (getString(R.string.SelectLocation).equals(getActivityTitle())){
            if (TextUtils.isEmpty(scan)) {
                adapter.setNewData(listData);
                return;
            } else {
                adapter.setNewData(new ArrayList());
            }
            for (Object item : listData) {
                if (item instanceof LocCodeModelResponseEntity) {
                    switch (scanCode) {
                        case "locCode":
                            if (!TextUtils.isEmpty(((LocCodeModelResponseEntity) item).getLocCode()) && ((LocCodeModelResponseEntity) item).getLocCode().contains(scan)) {
                                adapter.addData(item);
                            }
                            break;
                        case "zoneCode":
                            if (!TextUtils.isEmpty(((LocCodeModelResponseEntity) item).getZoneCode()) && ((LocCodeModelResponseEntity) item).getZoneCode().contains(scan)) {
                                adapter.addData(item);
                            }
                            break;
                        case "locType":
                            if (!TextUtils.isEmpty(((LocCodeModelResponseEntity) item).getLocType()) && ((LocCodeModelResponseEntity) item).getLocType().contains(scan)) {
                                adapter.addData(item);
                            }
                            break;
                    }
                }
            }
        }

//                break;
//            case "选择经手部门":
//            case "选择单据类型":
//            case "选择项目":
        if (getString(R.string.SelectDepartment).equals(getActivityTitle())
       || getString(R.string.SelectDocumentType).equals(getActivityTitle())
       || getString(R.string.SelectProject).equals(getActivityTitle())
        ){
            if (TextUtils.isEmpty(scan)) {
                adapter.setNewData(listData);
                return;
            } else {
                adapter.setNewData(new ArrayList());
            }
            for (Object item : listData) {
                if (item instanceof RfSeleteDetailEntity) {
                    switch (scanCode) {
                        case "code":
                            if (!TextUtils.isEmpty(((RfSeleteDetailEntity) item).getCode()) && ((RfSeleteDetailEntity) item).getCode().contains(scan)) {
                                adapter.addData(item);
                            }
                            break;
                        case "name":
                            if (!TextUtils.isEmpty(((RfSeleteDetailEntity) item).getName()) && ((RfSeleteDetailEntity) item).getName().contains(scan)) {
                                adapter.addData(item);
                            }
                            break;
                    }
                }
            }
        }
//                break;
//            case "查询料号":
        if (getString(R.string.queryMaterialsIssue).equals(getActivityTitle())){
            if (TextUtils.isEmpty(scan)) {
                adapter.setNewData(listData);
                return;
            } else {
                adapter.setNewData(new ArrayList());
            }
            for (Object item : listData) {
                if (item instanceof RfAsnDetailEntity) {
                    switch (scanCode) {
                        case "pmCode":
                            if (!TextUtils.isEmpty(((RfAsnDetailEntity) item).getSkuCode()) && ((RfAsnDetailEntity) item).getSkuCode().contains(scan)) {
                                adapter.addData(item);
                            }
                            break;
                    }
                }
            }
        }

//                break;
//            case "选择成本中心":
        if (getString(R.string.CostCenterSelection).equals(getActivityTitle())){
            if (TextUtils.isEmpty(scan)) {
                adapter.setNewData(listData);
                return;
            } else {
                adapter.setNewData(new ArrayList());
            }
            for (Object item : listData) {
                if (item instanceof RfCostCenterEntity) {
                    if ((!TextUtils.isEmpty(((RfCostCenterEntity) item).getCostCenterCode())
                            && ((RfCostCenterEntity) item).getCostCenterCode().contains(scan))
                            || !TextUtils.isEmpty(((RfCostCenterEntity) item).getCostCenterName())
                            && ((RfCostCenterEntity) item).getCostCenterName().contains(scan)) {
                        adapter.addData(item);
                    }
                }
            }
        }

//                break;
//            case "选择收货质检细则":
//            case "质检细则":
        if (getString(R.string.SelectReceiptQualityInspectionRules).equals(getActivityTitle())
        ||getString(R.string.QualityInspectionRules).equals(getActivityTitle())
        ){
            if (TextUtils.isEmpty(scan)) {
                adapter.setNewData(listData);
                return;
            } else {
                adapter.setNewData(new ArrayList());
            }
        }

//                for (Object item : listData) {
//                    if (item instanceof RfAsnDetailEntity) {
//                        switch (scanCode) {
//                            case "pmCode":
//                                if (((RfAsnDetailEntity) item).getSkuCode().contains(scan)) {
//                                    adapter.addData(item);
//                                }
//                                break;
//                        }
//                    }
//                }
//                break;
        }
//    }

    public void resultIntent(String key, BaseEntity item) {
        Bundle bundle = new Bundle();
        bundle.putSerializable(key, item);
        setResult(RESULT_OK, new Intent().putExtras(bundle));
        finish();
    }

    public void resultIntent(String item) {
        setResult(RESULT_OK, new Intent().putExtra("item", item));
        finish();
    }
}
