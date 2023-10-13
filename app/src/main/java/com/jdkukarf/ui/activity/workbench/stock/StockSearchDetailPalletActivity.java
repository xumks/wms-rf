package com.jdkukarf.ui.activity.workbench.stock;

import android.content.Intent;
import android.text.TextUtils;
import android.view.View;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.BaseViewHolder;
import com.jdkukarf.R;
import com.jdkukarf.model.base.BaseActivity;
import com.jdkukarf.model.entity.QueryTrayingResponseEntity;
import com.jdkukarf.model.util.Utils;
import com.jdkukarf.presenter.StockSearchDetailPalletPresenter;
import com.jdkukarf.ui.activity.workbench.loadvehicle.CancelLoadVehicleActivity;
import com.jdkukarf.view.IStockSearchDetailPalletView;

import java.util.ArrayList;
import java.util.List;

import androidx.annotation.NonNull;
import androidx.appcompat.widget.AppCompatTextView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import butterknife.BindView;
import butterknife.OnClick;

/**
 * Description:备货查询详情--托盘
 */
public class StockSearchDetailPalletActivity extends BaseActivity implements IStockSearchDetailPalletView {

    @BindView(R.id.tv_pallet_code)
    AppCompatTextView tvPalletCode; //托盘号
    @BindView(R.id.tv_loading_no)
    AppCompatTextView tvLoadingNo; //装载号
    @BindView(R.id.tv_loading_port)
    AppCompatTextView tvLoadingPort; //装车口
    @BindView(R.id.tv_location)
    AppCompatTextView tvLocation; //库位
    @BindView(R.id.tv_num)
    AppCompatTextView tvnum; //数量
    @BindView(R.id.recyclerview)
    RecyclerView recyclerview; //item

    @BindView(R.id.tv_case_qty_all)
    AppCompatTextView caseQtyAll; // 件数
    @BindView(R.id.tv_customer_name)
    AppCompatTextView customerName; // 客户名称
    @BindView(R.id.tv_pallet_status)
    AppCompatTextView palletStatus; // 托盘状态

    private StockSearchDetailPalletPresenter stockSearchDetailPalletPresenter;
    private BaseQuickAdapter<QueryTrayingResponseEntity.InvLotLocStockDetailBean, BaseViewHolder> adapter;
    private List<QueryTrayingResponseEntity.InvLotLocStockDetailBean> list = new ArrayList<>();

    private JSONObject jsonObject;

    @Override
    protected int initContentView() {
        return R.layout.activity_stock_search_detail_pallet;
    }

    @Override
    protected void initView() {
        setToolBarTitle(getString(R.string.PalletDetails));
    }

    @Override
    protected void initData() {
        stockSearchDetailPalletPresenter = new StockSearchDetailPalletPresenter(this);

        Intent intent = getIntent();
        if (null != intent) {
            jsonObject = JSONObject.parseObject(intent.getStringExtra("body"));

            setView();
        }

    }

    private void setView() {
        tvPalletCode.setText(TextUtils.isEmpty(jsonObject.getString("trayCode"))?"":jsonObject.getString("trayCode"));
        tvLoadingNo.setText(TextUtils.isEmpty(jsonObject.getString("logisticNo"))?"":jsonObject.getString("logisticNo"));
        tvLoadingPort.setText(TextUtils.isEmpty(jsonObject.getString("loadPort"))?"":jsonObject.getString("loadPort"));
        String locCode = jsonObject.getString("locCode");
        tvLocation.setText(TextUtils.isEmpty(locCode) ? jsonObject.getString("locCodeStock") : locCode);
        tvnum.setText(TextUtils.isEmpty(jsonObject.getString("qtyAll"))?"":jsonObject.getString("qtyAll"));
        caseQtyAll.setText(TextUtils.isEmpty(jsonObject.getString("caseQtyAll"))?"":jsonObject.getString("caseQtyAll"));
        customerName.setText(TextUtils.isEmpty(jsonObject.getString("customerName"))?"":jsonObject.getString("customerName"));
        palletStatus.setText(TextUtils.isEmpty(jsonObject.getString("trayStatus"))?"":jsonObject.getString("trayStatus"));

        initAdapter();
        List<QueryTrayingResponseEntity.InvLotLocStockDetailBean> parseArray = JSON.parseArray(jsonObject.getString("invLotLocStockDetail"), QueryTrayingResponseEntity.InvLotLocStockDetailBean.class);

        if (null != parseArray || parseArray.size() > 0) {
            showList(parseArray);
        }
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
        Utils.start_Activity(this, CancelLoadVehicleActivity.class, Utils.getBasicNameValuePair("title", getString(R.string.load_vehicle)));
    }

    @Override
    public void showList(List<QueryTrayingResponseEntity.InvLotLocStockDetailBean> list) {
        this.list = list;
        adapter.setNewData(this.list);
    }


    public void initAdapter() {
        adapter = new BaseQuickAdapter<QueryTrayingResponseEntity.InvLotLocStockDetailBean, BaseViewHolder>(R.layout.item_goods_list_prepare_goods_shelves, list) {
            @Override
            protected void convert(@NonNull BaseViewHolder helper, QueryTrayingResponseEntity.InvLotLocStockDetailBean item) {
                helper.setText(R.id.tv_goods_code, item.getSkuCode());
                helper.setText(R.id.tv_goods_name, item.getSkuName());
                helper.setText(R.id.tv_serial_no, item.getSerialNo());
                helper.setText(R.id.tv_qty, item.getQty() + "");
                helper.setText(R.id.tv_case_qty, item.getCaseQty() + "");
            }
        };
        recyclerview.setLayoutManager(new LinearLayoutManager(this));
        adapter.setOnLoadMoreListener(null, recyclerview);
        recyclerview.setAdapter(adapter);
    }
}
