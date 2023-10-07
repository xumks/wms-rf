package com.jdkukarf.ui.activity.workbench.loadvehicle;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.BaseViewHolder;
import com.jdkukarf.R;
import com.jdkukarf.global.Constants;
import com.jdkukarf.model.base.BaseActivity;
import com.jdkukarf.model.entity.QueryTrayingResponseEntity;
import com.jdkukarf.model.util.Utils;
import com.jdkukarf.presenter.CancelLoadVehicleDetailPresenter;
import com.jdkukarf.view.ICancelLoadVehicleDetailView;

import java.util.ArrayList;
import java.util.List;

import androidx.annotation.NonNull;
import androidx.appcompat.widget.AppCompatTextView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import butterknife.BindView;
import butterknife.OnClick;

/**
 * Description:取消装车详情、释放托盘（按托）详情
 */
public class CancelLoadVehicleDetailActivity extends BaseActivity implements ICancelLoadVehicleDetailView {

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
    @BindView(R.id.tv_case_qty_all)
    AppCompatTextView tvCaseQtyAll; //件数
    @BindView(R.id.recyclerview)
    RecyclerView recyclerview; //item
    @BindView(R.id.btn_operate)
    Button btnOperate; //操作按钮

    private CancelLoadVehicleDetailPresenter cancelLoadVehicleDetailPresenter;
    private BaseQuickAdapter<QueryTrayingResponseEntity.InvLotLocStockDetailBean, BaseViewHolder> adapter;
    private List<QueryTrayingResponseEntity.InvLotLocStockDetailBean> list = new ArrayList<>();

    private JSONObject jsonObject;

    /**
     * 0:取消装车；1:释放托盘（按托）
     */
    private String title;

    @Override
    protected int initContentView() {
        return R.layout.activity_cancel_load_vehicle_detail;
    }

    @Override
    protected void initView() {
        if (null != getIntent()) {
            title = getIntent().getStringExtra("title");
        }
        if (!TextUtils.isEmpty(title)) {
            setToolBarTitle(title);
        }
    }

    @Override
    protected void initData() {
        cancelLoadVehicleDetailPresenter = new CancelLoadVehicleDetailPresenter(this);

        Intent intent = getIntent();
        if (null != intent) {
            jsonObject = JSONObject.parseObject(intent.getStringExtra("body"));

            int buttonName = cancelLoadVehicleDetailPresenter.getButtonName();
            if (buttonName == -1) {
                btnOperate.setText("");
            } else {
                btnOperate.setText(getString(buttonName));
            }

            setView();
        }

    }

    private void setView() {
        tvPalletCode.setText(getPalletCode());
        tvLoadingNo.setText(jsonObject.getString("logisticNo"));
        tvLoadingPort.setText(jsonObject.getString("loadPort"));
        String locCode = jsonObject.getString("locCode");
        tvLocation.setText(TextUtils.isEmpty(locCode) ? jsonObject.getString("locCodeStock") : locCode);
        tvnum.setText(jsonObject.getString("qtyAll"));
        tvCaseQtyAll.setText(jsonObject.getString("caseQtyAll"));
        initAdapter();
        showList(JSON.parseArray(
                jsonObject.getString("invLotLocStockDetail"), QueryTrayingResponseEntity.InvLotLocStockDetailBean.class));
    }

    @Override
    protected void setListener() {
    }

    @OnClick({R.id.btn_operate})
    void onClick(View v) {
        switch (v.getId()) {
            case R.id.btn_operate://操作按钮
                cancelLoadVehicleDetailPresenter.operate();
                break;
        }
    }

    @Override
    public String getName() {
        return title;
    }

    @Override
    public void showList(List<QueryTrayingResponseEntity.InvLotLocStockDetailBean> list) {
        this.list = list;
        adapter.setNewData(this.list);
    }

    @Override
    public String getPalletCode() {
        return null == jsonObject ? "" : jsonObject.getString("trayCode");
    }

    @Override
    public void successChangeView() {
        Bundle bundle = new Bundle();
        bundle.putString(Constants.BROADCAST_CODE, "clean");
        Intent i = new Intent(Constants.BROADCAST_ACTION);
        i.putExtras(bundle);
        sendBroadcast(i);
        Utils.start_Activity(this, CancelLoadVehicleActivity.class);
        showMsg(R.string.OperationSuccessful);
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
