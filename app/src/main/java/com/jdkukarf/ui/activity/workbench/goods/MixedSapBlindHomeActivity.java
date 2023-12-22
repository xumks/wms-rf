package com.jdkukarf.ui.activity.workbench.goods;

import android.view.View;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.jdkukarf.R;
import com.jdkukarf.model.base.BaseActivity;
import com.jdkukarf.model.entity.HomeEntity;
import com.jdkukarf.model.util.Utils;
import com.jdkukarf.ui.adapter.Adapter_Home_Common;
import com.jdkukarf.widget.DividerNotBottomDecoration;

import java.util.ArrayList;

import androidx.recyclerview.widget.DefaultItemAnimator;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import butterknife.BindView;

/**
 * Author: Jimmy Zhou
 * Date:   2019/01/11
 * Description:混合盲收首页
 */
public class MixedSapBlindHomeActivity extends BaseActivity {

    @BindView(R.id.recyclerview)
    RecyclerView mRecyclerView;
    private Adapter_Home_Common adapter;
    private ArrayList<Object> dataList = new ArrayList<>();

    @Override
    protected int initContentView() {
        return R.layout.activity_mixed_sap_blind_home;
    }

    @Override
    protected void initView() {
        setToolBarTitle(getString(R.string.SapMiscellaneousReceipt));
        adapter = new Adapter_Home_Common(R.layout.item_home, this);
        mRecyclerView.setLayoutManager(new GridLayoutManager(this, 2));
        mRecyclerView.setAdapter(adapter);
        mRecyclerView.addItemDecoration(new DividerNotBottomDecoration(this, 4));
        mRecyclerView.setItemAnimator(new DefaultItemAnimator());
        mRecyclerView.setNestedScrollingEnabled(false);
        mRecyclerView.setFocusable(false);
    }

    @Override
    protected void initData() {
        dataList.add(new HomeEntity(getString(R.string.ReceiveWithoutOrder), R.mipmap.home_order, MixedSapBlindNoSingleActivity.class));
        dataList.add(new HomeEntity(getString(R.string.ContinueWithOrder), R.mipmap.home_order, MixedSapBlindSingleActivity.class));
        adapter.setNewData(dataList);


    }

    @Override
    protected void setListener() {
        adapter.setOnItemClickListener(new BaseQuickAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(BaseQuickAdapter adapter, View view, int position) {
                Utils.start_Activity(MixedSapBlindHomeActivity.this,
                        ((HomeEntity) adapter.getItem(position)).getStartClass());
            }
        });
    }

}
