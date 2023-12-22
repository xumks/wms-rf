package com.jdkukarf.ui.activity.workbench.allocation;

import android.view.View;
import android.widget.TextView;

import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.alibaba.fastjson.JSON;
import com.jdkukarf.R;
import com.jdkukarf.global.Constants;
import com.jdkukarf.model.base.BaseActivity;
import com.jdkukarf.model.entity.UnAllocationDetailRequest;
import com.jdkukarf.ui.adapter.Adapter_TransferAllocationSelectListItem;

import java.util.List;

import butterknife.BindView;

/**
 * Author: Casper.Liu
 * Date:   2023/12/15
 * Description:调入分配-查看列表
 */
public class TransferAllocationSelectActivity extends BaseActivity {

    @BindView(R.id.tv_hint)
    TextView tv_hint;
    @BindView(R.id.recyclerview)
    RecyclerView mRecyclerView;

    private GridLayoutManager layoutManager;
    private Adapter_TransferAllocationSelectListItem adapter;


    @Override
    protected int initContentView() {
        return R.layout.activity_transfer_alloc_select;
    }

    @Override
    protected void initView() {
        setToolBarTitle("待分配清单");

        adapter = new Adapter_TransferAllocationSelectListItem();
        mRecyclerView.setAdapter(adapter);
        layoutManager = new GridLayoutManager(this, 1);
//        layoutManager.setOrientation(LinearLayoutManager.HORIZONTAL);//设置左右划
        mRecyclerView.setLayoutManager(layoutManager);
    }

    @Override
    protected void initData() {
        List<UnAllocationDetailRequest> unAllocationDetail;
        try{
            unAllocationDetail = JSON.parseArray(Constants.BIGDATA, UnAllocationDetailRequest.class);
        }catch (Exception e){
            unAllocationDetail = JSON.parseArray(Constants.BIGDATA, UnAllocationDetailRequest.class);
        }
        Constants.BIGDATA = "";
        if (unAllocationDetail != null && unAllocationDetail.size()!= 0) {
            adapter.setNewData(unAllocationDetail);
        } else {
            mRecyclerView.setVisibility(View.GONE);
            tv_hint.setVisibility(View.VISIBLE);
            tv_hint.setText("暂无待分配清单");
        }
    }

    @Override
    protected void setListener() {
//        adapter.setOnItemClickListener(new BaseQuickAdapter.OnItemClickListener() {
//            @Override
//            public void onItemClick(BaseQuickAdapter adapter, View view, int position) {
//                Bundle bundle = new Bundle();
//                bundle.putSerializable("serialDetail", (SerialDetailRequest) adapter.getItem(position));
//                setResult(RESULT_OK, new Intent().putExtras(bundle));
//                finish();
//            }
//        });
    }

}
