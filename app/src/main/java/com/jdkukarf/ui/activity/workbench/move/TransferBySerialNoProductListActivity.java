package com.jdkukarf.ui.activity.workbench.move;

import com.alibaba.fastjson.JSON;
import com.jdkukarf.R;
import com.jdkukarf.model.base.BaseActivity;
import com.jdkukarf.model.entity.TransferProductEntity;
import com.jdkukarf.ui.adapter.Adapter_Move;

import java.util.ArrayList;
import java.util.List;

import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import butterknife.BindView;

/**
 * Author: Jimmy Zhou
 * Date:   2019/01/05
 * Description:序列号移库商品清单
 */
public class TransferBySerialNoProductListActivity extends BaseActivity {

    @BindView(R.id.recyclerview)
    RecyclerView mRecyclerView;

    private List<Object> dataList = new ArrayList<>();
    private Adapter_Move adapter_move;
    private GridLayoutManager layoutManager;

    @Override
    protected int initContentView() {
        return R.layout.activity_transfer_by_serial_no_product_list;
    }

    @Override
    protected void initView() {
        setToolBarTitle(getString(R.string.SerialNumberTransferList));

        adapter_move = new Adapter_Move(R.layout.item_product_list, this, 0);
        mRecyclerView.setAdapter(adapter_move);
        layoutManager = new GridLayoutManager(this, 1);
//        layoutManager.setOrientation(LinearLayoutManager.HORIZONTAL);//设置左右划
        mRecyclerView.setLayoutManager(layoutManager);
    }

    @Override
    protected void initData() {
        String data = getIntent().getStringExtra("data");
        if (!data.isEmpty()) {
            dataList.addAll(JSON.parseArray(data, TransferProductEntity.class));
            adapter_move.setNewData(dataList);
        }
    }

    @Override
    protected void setListener() {

    }

}
