package com.jdkukarf.ui.activity.workbench.stock;

import android.content.Intent;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;

import androidx.annotation.NonNull;
import androidx.appcompat.widget.AppCompatTextView;
import androidx.appcompat.widget.LinearLayoutCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.BaseViewHolder;
import com.jdkukarf.R;
import com.jdkukarf.model.base.BaseActivity;
import com.jdkukarf.model.entity.StockSearchItemEntity;
import com.jdkukarf.model.util.Utils;
import com.jdkukarf.presenter.StockSearchDetailPresenter;
import com.jdkukarf.ui.activity.workbench.loadvehicle.CancelLoadVehicleActivity;
import com.jdkukarf.view.IStockSearchTrayDetailView;

import java.util.ArrayList;
import java.util.List;

import butterknife.BindView;
import butterknife.OnClick;

/**
 * Description:备货查询详情
 */
public class StockSearchTrayDetailActivity extends BaseActivity implements IStockSearchTrayDetailView {

    @BindView(R.id.tv_label)
    AppCompatTextView tvLabel; //label
    @BindView(R.id.tv_content)
    AppCompatTextView tvContent; //内容
    @BindView(R.id.llyt_loading_port)
    LinearLayoutCompat llytLoadingPort; //装车口
    @BindView(R.id.tv_loading_port)
    AppCompatTextView tvLoadingPort; //装车口
    @BindView(R.id.tv_pallet_number)
    AppCompatTextView tvPalletNumber; //库位
    @BindView(R.id.tv_num)
    AppCompatTextView tvnum; //数量
    @BindView(R.id.recyclerview)
    RecyclerView recyclerview; //item
    // 件数
    @BindView(R.id.tv_case_qty_all)
    AppCompatTextView tvCaseQtyAll;
    // 取货装车
    @BindView(R.id.load_vehicle)
    Button loadVehicleBtn;

    @BindView(R.id.ll_load_vehicle)
    LinearLayout loadVehicleBtnLayout;

    private StockSearchDetailPresenter stockSearchDetailPresenter;
    private BaseQuickAdapter<StockSearchItemEntity, BaseViewHolder> adapter;
    private List<StockSearchItemEntity> list = new ArrayList<>();

    private String type;
    private JSONObject jsonObject;

    @Override
    protected int initContentView() {
        return R.layout.activity_stock_search_detail;
    }

    @Override
    protected void initView() {
        setToolBarTitle("备货查询");
    }

    @Override
    protected void initData() {
        stockSearchDetailPresenter = new StockSearchDetailPresenter(this);

        Intent intent = getIntent();
        if (null != intent) {
            type = intent.getStringExtra("type");
            jsonObject = JSONObject.parseObject(intent.getStringExtra("body"));

            setDataView();
        }

    }

    private void setDataView() {
        switch (type) {
            case "0":
                setTrayNoView();
                break;
            case "1":
                setLogisticNoView();
                break;
            case "2":
                setLocCodeView();
                break;
        }
    }

    private void setLogisticNoView() {
        loadVehicleBtnLayout.setVisibility(View.GONE);
        tvLabel.setText(getString(R.string.loading_no));
        tvContent.setText(jsonObject.getString("logisticNo"));
        llytLoadingPort.setVisibility(View.VISIBLE);
        tvLoadingPort.setText(jsonObject.getString("loadPort"));
        tvPalletNumber.setText(jsonObject.getString("trayQty"));
        tvnum.setText(jsonObject.getString("qtyAll"));
        tvCaseQtyAll.setText(jsonObject.getString("caseQty"));
        initAdapter();
        showList(JSON.parseArray(
                jsonObject.getString("sUinvLotLocStockDetail"), StockSearchItemEntity.class));
    }

    private void setLocCodeView() {
        loadVehicleBtnLayout.setVisibility(View.GONE);
        tvLabel.setText(getString(R.string.location));
        tvContent.setText(jsonObject.getString("locCode"));
        llytLoadingPort.setVisibility(View.GONE);
        tvPalletNumber.setText(jsonObject.getString("trayQty"));
        tvnum.setText(jsonObject.getString("qtyAll"));
        tvCaseQtyAll.setText(jsonObject.getString("caseQty"));

        initAdapter();
        showList(JSON.parseArray(
                jsonObject.getString("wmsrf_su2_invLotLocStockDetail_responses"), StockSearchItemEntity.class));
    }

    private void setTrayNoView() {
        loadVehicleBtnLayout.setVisibility(View.VISIBLE);
        tvLabel.setText(getString(R.string.loading_no));
        tvContent.setText(jsonObject.getString("logisticNo"));
        llytLoadingPort.setVisibility(View.VISIBLE);
        tvLoadingPort.setText(jsonObject.getString("loadPort"));
        tvPalletNumber.setText(jsonObject.getString("trayQty"));
        tvnum.setText(jsonObject.getString("qtyAll"));
        tvCaseQtyAll.setText(jsonObject.getString("caseQty"));

        initAdapter();
        showList(JSON.parseArray(
                jsonObject.getString("sUinvLotLocStockDetail"), StockSearchItemEntity.class));
    }

    @Override
    protected void setListener() {
    }

    @OnClick({R.id.load_vehicle})
    void onClick(View v) {
        switch (v.getId()) {
            case R.id.load_vehicle: {// 序列号加入
                goToCancelLoadVehicle();
                break;
            }
        }
    }

    public void goToCancelLoadVehicle() {
        Utils.start_Activity(this, CancelLoadVehicleActivity.class, Utils.getBasicNameValuePair("title", "取货装车"));
    }

    @Override
    public void goToDetailPallet(JSONObject jsonObject) {
        Utils.start_Activity(this, StockSearchDetailPalletActivity.class,
                Utils.getBasicNameValuePair("body", JSONObject.toJSONString(jsonObject)));
    }

    @Override
    public void showList(List<StockSearchItemEntity> list) {
        this.list = list;
        adapter.setNewData(this.list);
    }


    public void initAdapter() {
        adapter = new BaseQuickAdapter<StockSearchItemEntity, BaseViewHolder>(R.layout.item_goods_list_stock_search_detail, list) {
            @Override
            protected void convert(@NonNull BaseViewHolder helper, StockSearchItemEntity item) {
                helper.setText(R.id.tv_pallet_code, item.getTrayCode());
                helper.setText(R.id.tv_qty, item.getQty() + "");
                helper.setText(R.id.tv_case_qty, item.getCaseQty() + "");
                helper.setText(R.id.tv_goods_type, item.getSkuType());

                switch (type){
                    case "1":
                        helper.setText(R.id.tv_label, getString(R.string.location));
                        helper.setText(R.id.tv_content, item.getLocCode());
                        helper.getView(R.id.llyt_loading_port).setVisibility(View.GONE);
                        break;
                    case "2":
                        helper.setText(R.id.tv_label, getString(R.string.loading_no));
                        helper.setText(R.id.tv_content, item.getLogisticNo());
                        helper.getView(R.id.llyt_loading_port).setVisibility(View.VISIBLE);
                        helper.setText(R.id.tv_loading_port, item.getLoadPort());
                        break;
                }

                helper.addOnClickListener(R.id.tv_pallet_code);
            }
        };

        recyclerview.setLayoutManager(new LinearLayoutManager(this));
        adapter.setOnLoadMoreListener(null, recyclerview);
        adapter.setOnItemChildClickListener(new BaseQuickAdapter.OnItemChildClickListener() {
            @Override
            public void onItemChildClick(BaseQuickAdapter adapter, View view, int position) {
                if (TextUtils.isEmpty(((AppCompatTextView) view).getText().toString().trim())) {
                    return;
                }
                stockSearchDetailPresenter.queryDetailStock(((AppCompatTextView) view).getText().toString().trim());
            }
        });
        recyclerview.setAdapter(adapter);
    }

}
