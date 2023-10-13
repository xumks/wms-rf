package com.jdkukarf.ui.activity.workbench.loadvehicle;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.BaseViewHolder;
import com.jdkukarf.R;
import com.jdkukarf.global.Constants;
import com.jdkukarf.model.base.BaseActivity;
import com.jdkukarf.model.entity.GetToBeCanceledTaskWorkEntity;
import com.jdkukarf.model.entity.QueryTrayingResponseEntity;
import com.jdkukarf.model.util.Utils;
import com.jdkukarf.presenter.ExceptionTaskCancelDetailPresenter;
import com.jdkukarf.view.IExceptionTaskCancelDetailView;
import com.jdkukarf.view.IExceptionTaskCancelView;

import java.util.ArrayList;
import java.util.List;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import butterknife.BindView;
import butterknife.OnClick;

public class ExceptionTaskCancelDetailActivity extends BaseActivity implements IExceptionTaskCancelDetailView {
    @BindView(R.id.recyclerview)
    RecyclerView recyclerview; //item

    private ExceptionTaskCancelDetailPresenter exceptionTaskCancelDetailPresenter;
    private BaseQuickAdapter<GetToBeCanceledTaskWorkEntity.DetailListBean, BaseViewHolder> adapter;
    private List<GetToBeCanceledTaskWorkEntity.DetailListBean> list = new ArrayList();
    private List<GetToBeCanceledTaskWorkEntity.DetailListBean> selectList = new ArrayList();

    @Override
    protected int initContentView() {
        return R.layout.activity_exception_task_cancel_detail;
    }

    @Override
    protected void initView() {
        setToolBarTitle(getString(R.string.AGVAbnormalTaskDetails));
    }

    public void initAdapter() {
        adapter = new BaseQuickAdapter<GetToBeCanceledTaskWorkEntity.DetailListBean, BaseViewHolder>(R.layout.item_exception_task_cancel_detail, list) {
            @Override
            protected void convert(@NonNull BaseViewHolder helper, GetToBeCanceledTaskWorkEntity.DetailListBean item) {
                helper.itemView.setSelected(selectList.contains(item));
                // 作业编号
                helper.setText(R.id.tv_job_number,item.getTaskWorkNo());
                // 托盘号
                helper.setText(R.id.tv_text_line1,item.getTaskTdrNo());
                // 装载号
                helper.setText(R.id.tv_loadingNo,item.getTaskBusinessNo());
                // 起始点
                helper.setText(R.id.tv_start_point,item.getTaskFrom());
                // 作业类型
                helper.setText(R.id.tv_job_type,item.getTaskWorkTypeNo());
                // 目的点
                helper.setText(R.id.tv_destination_point,item.getTaskTo());
            }
        };

        adapter.setOnItemClickListener(new BaseQuickAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(BaseQuickAdapter adapter, View view, int position) {
                GetToBeCanceledTaskWorkEntity.DetailListBean item = (GetToBeCanceledTaskWorkEntity.DetailListBean) adapter.getData().get(position);
                if (selectList.contains(item)) {
                    selectList.remove(item);
                } else {
                    selectList.add(item);
                }
                adapter.notifyDataSetChanged();
            }
        });

        recyclerview.setLayoutManager(new LinearLayoutManager(this));
        adapter.setOnLoadMoreListener(null, recyclerview);
        recyclerview.setAdapter(adapter);
    }

    @Override
    protected void initData() {
        exceptionTaskCancelDetailPresenter = new ExceptionTaskCancelDetailPresenter(this);
        initAdapter();
        exceptionTaskCancelDetailPresenter.getToBeCanceledTaskWork(false);
    }

    @Override
    protected void setListener() {

    }

    @OnClick({R.id.btn_confirm})
    void onClick(View v) {
        switch (v.getId()) {
            case R.id.btn_confirm://操作按钮
                exceptionTaskCancelDetailPresenter.cancelTaskWork();
                break;
        }
    }

    @Override
    public String getPalletCode() {
        return null == getIntent() ? "" : getIntent().getStringExtra("palletCode");
    }

    @Override
    public String getPrepareGoodsLocation() {
        return null == getIntent() ? "" : getIntent().getStringExtra("prepareGoodsLocation");
    }

    @Override
    public List<GetToBeCanceledTaskWorkEntity.DetailListBean> getList() {
        return selectList;
    }

    @Override
    public void refresh(List<GetToBeCanceledTaskWorkEntity.DetailListBean> data) {
        list.clear();
        selectList.clear();
        adapter.addData(data);
        adapter.notifyDataSetChanged();
        if (null != list && list.size() == 1) {
            selectList.addAll(list);
        }
    }

    @Override
    public void close() {
        Bundle bundle = new Bundle();
        bundle.putString(Constants.BROADCAST_CODE, "clean");
        Intent i = new Intent(Constants.BROADCAST_ACTION);
        i.putExtras(bundle);
        sendBroadcast(i);
        finish();
    }
}
