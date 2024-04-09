package com.jdkukarf.ui.activity.workbench.inventory;

import android.view.KeyEvent;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.BaseViewHolder;
import com.jdkukarf.R;
import com.jdkukarf.model.base.BaseActivity;
import com.jdkukarf.model.entity.GetLocBySaleOrderEntity;
import com.jdkukarf.presenter.InventoryLocSearchBySaleOrderPresenter;
import com.jdkukarf.view.IInventoryLocSearchBySaleOrderView;
import com.jdkukarf.widget.CleanEditText;

import java.util.ArrayList;
import java.util.List;

import butterknife.BindView;
import butterknife.OnClick;

/**
 * Description:订单库位查询页面
 */
public class InventoryLocSearchBySaleOrderActivity extends BaseActivity implements IInventoryLocSearchBySaleOrderView {
    @BindView(R.id.et_serial_no)
    CleanEditText serialNo;//序列号
    @BindView(R.id.btn_query)
    Button btn_query;//按钮
    @BindView(R.id.recyclerview)
    RecyclerView recyclerview;//按钮

    private InventoryLocSearchBySaleOrderPresenter presenter;
    BaseQuickAdapter<GetLocBySaleOrderEntity, BaseViewHolder> adapter;


    @Override
    protected int initContentView() {
        return R.layout.activity_inventory_loc_search_by_sale_order;
    }

    @Override
    protected void initView() {
        setToolBarTitle(getResources().getString(R.string.sale_order_loc_query));
        initAdapter();
    }

    @Override
    protected void initData() {
        presenter = new InventoryLocSearchBySaleOrderPresenter(this);
    }

    @Override
    protected void setListener() {
        serialNo.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override
            public boolean onEditorAction(TextView v, int actionId, KeyEvent event) {
                if (actionId == EditorInfo.IME_ACTION_UNSPECIFIED || actionId == EditorInfo.IME_ACTION_DONE) {
                    presenter.rfQueryLocBySaleOrder(getSerialNo());
                }
                return false;
            }
        });
    }

    @OnClick({R.id.btn_query})
    void onClick(View v) {
        switch (v.getId()) {
            case R.id.btn_query://查询
                presenter.rfQueryLocBySaleOrder(getSerialNo());
                break;
        }
    }

    @Override
    public String getSerialNo() {
        return null == serialNo ? "" : serialNo.getText().toString().trim();
    }

    @Override
    public void setDatas(List<GetLocBySaleOrderEntity> datas) {
        if (null != adapter) {
            adapter.setNewData(datas);
        }
    }

    @Override
    public void cleanDatas() {
        serialNo.requestFocus();
        serialNo.setText("");
        if (null != adapter) {
            adapter.setNewData(new ArrayList<>());
        }
    }

    private void initAdapter() {
        adapter = new BaseQuickAdapter<GetLocBySaleOrderEntity, BaseViewHolder>(R.layout.item_loc_search_by_sale_order, new ArrayList<GetLocBySaleOrderEntity>()) {
            @Override
            protected void convert(@NonNull BaseViewHolder helper, GetLocBySaleOrderEntity item) {
                LinearLayout piLayout = helper.getView(R.id.pi_layout); // 假设你给存放PI号TextView那个LinearLayout指定了id为pi_layout
                if (helper.getLayoutPosition() == 0) {
                    piLayout.setVisibility(View.VISIBLE);
                    helper.setText(R.id.item_text1, "PI号：" + item.getPiNo());
                } else {
                    piLayout.setVisibility(View.GONE); // 隐藏整个布局
                }

                // 设置其他字段值
                helper.setText(R.id.item_text2, item.getLocCode());
                helper.setText(R.id.item_text3,item.getNum());
            }
        };

        recyclerview.setLayoutManager(new LinearLayoutManager(this));
        recyclerview.setAdapter(adapter);
    }
}
