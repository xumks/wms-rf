package com.jdkukarf.ui.activity.workbench.quality;

import android.content.Intent;
import android.os.Bundle;
import android.view.KeyEvent;
import android.view.MenuItem;
import android.view.View;

import com.alibaba.fastjson.JSON;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.jdkukarf.R;
import com.jdkukarf.model.base.BaseActivity;
import com.jdkukarf.model.entity.QcScanSerialNumberEntity;
import com.jdkukarf.ui.adapter.Adapter_Quality;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import butterknife.BindView;

public class QcQualityTestingProductListActivity extends BaseActivity {
    @BindView(R.id.recyclerview)
    RecyclerView mRecyclerView;

    private List<QcScanSerialNumberEntity> dataList = new ArrayList<QcScanSerialNumberEntity>();
    private Adapter_Quality adapter_quality;
    private GridLayoutManager layoutManager;

    @Override
    protected int initContentView() {
        return R.layout.activity_qc_quality_testing_product_list;

    }

    @Override
    protected void initView() {
        setToolBarTitle(getString(R.string.QCAudit));

        initAdapter();
    }

    @Override
    protected void initData() {
        dataList = JSON.parseArray(getIntent().getStringExtra("data"), QcScanSerialNumberEntity.class);
        adapter_quality.getData().clear();
        adapter_quality.addData(dataList);
    }

    @Override
    protected void setListener() {

    }

    private void initAdapter() {
        adapter_quality = new Adapter_Quality(R.layout.item_serial_list, this);
        mRecyclerView.setAdapter(adapter_quality);
        layoutManager = new GridLayoutManager(this, 1);
        mRecyclerView.setLayoutManager(layoutManager);
        adapter_quality.setOnItemChildClickListener(new BaseQuickAdapter.OnItemChildClickListener() {
            @Override
            public void onItemChildClick(BaseQuickAdapter adapter, View view, int position) {
                switch (view.getId()) {
                    case R.id.remove:
                        adapter_quality.remove(position);
                        adapter_quality.notifyDataSetChanged();
                        break;
                }
            }
        });
    }


    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        if (keyCode == KeyEvent.KEYCODE_BACK && event.getAction() == KeyEvent.ACTION_DOWN) {
            resultIntent();
            return true;
        }
        return super.onKeyDown(keyCode, event);
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            resultIntent();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void resultIntent(){
        Bundle bundle = new Bundle();
        bundle.putSerializable("data", (Serializable) adapter_quality.getData());
        setResult(RESULT_OK, new Intent().putExtras(bundle));
        finish();
    }
}
