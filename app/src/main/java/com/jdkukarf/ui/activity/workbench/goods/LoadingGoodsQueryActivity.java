package com.jdkukarf.ui.activity.workbench.goods;

import com.alibaba.fastjson.JSON;
import com.jdkukarf.R;
import com.jdkukarf.model.base.BaseActivity;
import com.jdkukarf.model.entity.AsnDetailsEntity;
import com.jdkukarf.ui.adapter.Adapter_GoodsSelectListItem;

import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import butterknife.BindView;

/**
 * Author: Jimmy Zhou
 * Date:   2019/04/19
 * Description:扫描装载号收货--查看
 */
public class LoadingGoodsQueryActivity extends BaseActivity {

    @BindView(R.id.recyclerview)
    RecyclerView mRecyclerView;

    private GridLayoutManager layoutManager;
    private Adapter_GoodsSelectListItem adapter;

    @Override
    protected int initContentView() {
        return R.layout.activity_loading_goods_query;
    }

    @Override
    protected void initView() {
        setToolBarTitle(getString(R.string.ViewItems));
        adapter = new Adapter_GoodsSelectListItem(R.layout.item_blind_select, this);
        mRecyclerView.setAdapter(adapter);
        layoutManager = new GridLayoutManager(this, 1);
//        layoutManager.setOrientation(LinearLayoutManager.HORIZONTAL);//设置左右划
        mRecyclerView.setLayoutManager(layoutManager);
    }

    @Override
    protected void initData() {
        adapter.addData(JSON.parseArray(getIntent().getStringExtra("asnDetails"), AsnDetailsEntity.class));
    }

    @Override
    protected void setListener() {
    }

}
