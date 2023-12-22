package com.jdkukarf.ui.activity.workbench.inventory;

import com.alibaba.fastjson.JSON;
import com.jdkukarf.R;
import com.jdkukarf.model.base.BaseActivity;
import com.jdkukarf.model.entity.TaskContSerialDetailEntity;
import com.jdkukarf.ui.adapter.Adapter_Inventory;

import java.util.ArrayList;
import java.util.List;

import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import butterknife.BindView;

/**
 * Author: Jimmy Zhou
 * Date:   2019/01/13
 * Description:序列号盘点清单
 */
public class InventoryBySerialNoSecondDetailActivity extends BaseActivity {

    @BindView(R.id.recyclerview)
    RecyclerView mRecyclerView;

    private List<Object> dataList = new ArrayList<>();
    private Adapter_Inventory adapter_inventory;
    private GridLayoutManager layoutManager;

    @Override
    protected int initContentView() {
        return R.layout.activity_inventory_detail;
    }

    @Override
    protected void initView() {
        setToolBarTitle(getString(R.string.SerialNumberInventoryList));

        adapter_inventory = new Adapter_Inventory(R.layout.activity_inventory_by_serial_no_second_detail_item, this);
        mRecyclerView.setAdapter(adapter_inventory);
        layoutManager = new GridLayoutManager(this, 1);
//        layoutManager.setOrientation(LinearLayoutManager.HORIZONTAL);//设置左右划
        mRecyclerView.setLayoutManager(layoutManager);
    }

    @Override
    protected void initData() {
        String data = getIntent().getStringExtra("inventoryList");
        if (!data.isEmpty()) {
            dataList.addAll(JSON.parseArray(data, TaskContSerialDetailEntity.class));
            adapter_inventory.setNewData(dataList);
        }
    }

    @Override
    protected void setListener() {

    }

}
