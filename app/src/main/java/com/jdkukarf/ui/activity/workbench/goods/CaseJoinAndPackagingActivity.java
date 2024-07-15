package com.jdkukarf.ui.activity.workbench.goods;

import android.view.View;
import android.widget.TextView;

import com.alibaba.fastjson.JSON;
import com.jdkukarf.R;
import com.jdkukarf.model.base.BaseActivity;
import com.jdkukarf.model.entity.AdvAsndetailsEntity;
import com.jdkukarf.ui.adapter.Adapter_GoodsSelectListItem;

import java.util.List;

import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import butterknife.BindView;

/**
 * Author: Jimmy Zhou
 * Date:   2019/07/25
 * Description:箱号查看及打包查看
 */
public class CaseJoinAndPackagingActivity extends BaseActivity {

    @BindView(R.id.tv_hint)
    TextView tv_hint;
    @BindView(R.id.recyclerview)
    RecyclerView mRecyclerView;

    private Adapter_GoodsSelectListItem adapter;

    @Override
    protected int initContentView() {
        return R.layout.activity_case_join_view;
    }

    @Override
    protected void initView() {
        setToolBarTitle(getToolBarTitle());

        adapter = new Adapter_GoodsSelectListItem(R.layout.item_blind_select, this);
        adapter.setCaseJoin(isCaseJoin());
        mRecyclerView.setAdapter(adapter);
        mRecyclerView.setLayoutManager(new GridLayoutManager(this, 1));
    }

    @Override
    protected void initData() {
        List<AdvAsndetailsEntity> advAsndetails = JSON.parseArray(
                getIntent().getStringExtra("item"), AdvAsndetailsEntity.class);
        if (advAsndetails.size() == 0) {
            mRecyclerView.setVisibility(View.GONE);
            tv_hint.setVisibility(View.VISIBLE);
            tv_hint.setText(getString(R.string.NoBoxDataAvailable));
        } else {
            adapter.addData(advAsndetails);
        }
    }

    @Override
    protected void setListener() {
    }

    public String getToolBarTitle() {
        return getIntent().getStringExtra("title");
    }

    private Boolean isCaseJoin() {
        if (getString(R.string.ViewContainer).equals(getToolBarTitle())) {
            return true;
        } else if (getString(R.string.PackageView).equals(getToolBarTitle())) {
            return false;
        } else {
            return null;
        }
    }
}
