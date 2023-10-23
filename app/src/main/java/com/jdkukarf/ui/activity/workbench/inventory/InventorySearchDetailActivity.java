package com.jdkukarf.ui.activity.workbench.inventory;

import android.text.TextUtils;
import android.view.View;
import android.widget.TextView;

import com.alibaba.fastjson.JSON;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.jakewharton.rxbinding2.view.RxView;
import com.jdkukarf.R;
import com.jdkukarf.global.Constants;
import com.jdkukarf.model.base.BaseRecyclerViewActivity;
import com.jdkukarf.model.entity.DataEntity;
import com.jdkukarf.model.entity.QueryLocInvEntity;
import com.jdkukarf.model.entity.QuerySkuLocInvEntity;
import com.jdkukarf.model.util.Utils;
import com.jdkukarf.presenter.InventorySearchDetailPresenter;
import com.jdkukarf.ui.adapter.Adapter_Inventory;
import com.jdkukarf.view.IInventorySearchDetailView;

import java.util.List;
import java.util.concurrent.TimeUnit;

import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;
import butterknife.BindView;
import io.reactivex.functions.Consumer;

public class InventorySearchDetailActivity extends BaseRecyclerViewActivity<InventorySearchDetailPresenter> implements IInventorySearchDetailView {
    @BindView(R.id.tv_hint)
    TextView tv_hint;
    @BindView(R.id.recyclerview)
    RecyclerView mRecyclerView;
    @BindView(R.id.swipeLayout)
    SwipeRefreshLayout mSwipeRefreshLayout;



    private String barcode = "";
    private String qrCode = "";

    @Override
    protected SwipeRefreshLayout getSwipeRefreshLayout() {
        return mSwipeRefreshLayout;
    }

    @Override
    protected RecyclerView getRecyclerView() {
        return mRecyclerView;
    }

    @Override
    protected InventorySearchDetailPresenter getPresenter() {
        return new InventorySearchDetailPresenter(this);
    }

    @Override
    protected BaseQuickAdapter getAdapter() {
        return new Adapter_Inventory(R.layout.item_inventory_list, this);
    }

    @Override
    protected int initContentView() {
        return R.layout.activity_inventory_search_detail;
    }

    @Override
    protected void initData() {
        barcode = getIntent().getStringExtra("barcode");
        qrCode = getIntent().getStringExtra("qrCode");
        // setToolBarTitle(TextUtils.isEmpty(barcode)?"库存查询-库位":"库存查询-条码");
        setToolBarTitle(TextUtils.isEmpty(barcode)?getString(R.string.InventoryQueryLocation):getString(R.string.InventoryQueryBarcode));
    }

    @Override
    protected void onResume() {
        super.onResume();
        onRefresh();
    }

    @Override
    protected void setListener() {
        super.setListener();
        adapter.setOnItemChildClickListener(new BaseQuickAdapter.OnItemChildClickListener() {
            @Override
            public void onItemChildClick(BaseQuickAdapter adapter, View view, int position) {
                switch (view.getId()){
                    case R.id.btn_select:
                        barcode = ((QueryLocInvEntity)adapter.getData().get(position)).getSkuCode();
                        Utils.start_Activity(InventorySearchDetailActivity.this, InventorySearchDetailActivity.class,
                                Utils.getBasicNameValuePair("location", getLocation()),
                                Utils.getBasicNameValuePair("barcode", barcode));
                        break;
                }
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
    }

    @Override
    public void setHintVisibility(int v) {
        tv_hint.setVisibility(v);
    }

    @Override
    public String getLocation() {
        return getIntent().getStringExtra("location");
    }

    @Override
    public String getBarcode() {
        return getIntent().getStringExtra("barcode");
    }

    @Override
    public String getQrCode() {
        return getIntent().getStringExtra("qrCode");
    }

    @Override
    public String getProjectId() {
        DataEntity dataEntity = JSON.parseObject(Utils.getStringValue(getApplicationContext(), Constants.USER), DataEntity.class);
        return dataEntity.getDefaultWareHouseCode();
    }

    @Override
    public void addAllQueryLocInv(List<QueryLocInvEntity> queryLocInvResponse) {
        adapter.setNewData(queryLocInvResponse);
    }

    @Override
    public void addQueryLocInv(List<QueryLocInvEntity> queryLocInvResponse) {
        adapter.addData(queryLocInvResponse);
        adapter.loadMoreComplete();
    }

    @Override
    public void addAllQuerySkuLocInv(List<QuerySkuLocInvEntity> querySkuLocInvResponse) {
        adapter.setNewData(querySkuLocInvResponse);
    }

    @Override
    public void addQuerySkuLocInv(List<QuerySkuLocInvEntity> querySkuLocInvResponse) {
        adapter.addData(querySkuLocInvResponse);
        adapter.loadMoreComplete();
    }
}
