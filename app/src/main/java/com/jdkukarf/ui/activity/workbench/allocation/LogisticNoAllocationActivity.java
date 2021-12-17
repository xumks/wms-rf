package com.jdkukarf.ui.activity.workbench.allocation;

import android.view.KeyEvent;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.Button;
import android.widget.TextView;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.BaseViewHolder;
import com.jdkukarf.R;
import com.jdkukarf.model.base.BaseActivity;
import com.jdkukarf.model.entity.AllocationEntity;
import com.jdkukarf.presenter.LogisticNoAllocationPresenter;
import com.jdkukarf.view.ILogisticNoAllocationView;
import com.jdkukarf.widget.CleanEditText;

import java.util.ArrayList;
import java.util.List;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import butterknife.BindView;
import butterknife.OnClick;

/**
 * Description:装载号分配
 */
public class LogisticNoAllocationActivity extends BaseActivity implements ILogisticNoAllocationView {
    @BindView(R.id.et_loading_no)
    CleanEditText etLoadingNo;//装载号
    @BindView(R.id.btn_query)
    Button btn_query;//按钮
    @BindView(R.id.recyclerview)
    RecyclerView recyclerview;//按钮
    @BindView(R.id.btn_confirm)
    Button btn_confirm;//按钮

    private LogisticNoAllocationPresenter logisticNoAllocationPresenter;
    BaseQuickAdapter<AllocationEntity, BaseViewHolder> adapter;


    @Override
    protected int initContentView() {
        return R.layout.activity_logistic_no_allocation;
    }

    @Override
    protected void initView() {
        setToolBarTitle(getResources().getString(R.string.logistic_no_allocation));
        initAdapter();
    }

    @Override
    protected void initData() {
        logisticNoAllocationPresenter = new LogisticNoAllocationPresenter(this);
    }

    @Override
    protected void setListener() {
        etLoadingNo.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override
            public boolean onEditorAction(TextView v, int actionId, KeyEvent event) {
                if (actionId == EditorInfo.IME_ACTION_UNSPECIFIED || actionId == EditorInfo.IME_ACTION_DONE) {
                    logisticNoAllocationPresenter.rfLogisticNoAllocNext();
                }
                return false;
            }
        });
    }

    @OnClick({R.id.btn_query, R.id.btn_confirm})
    void onClick(View v) {
        switch (v.getId()) {
            case R.id.btn_query://查询
                logisticNoAllocationPresenter.rfLogisticNoAllocNext();
                break;
            case R.id.btn_confirm://确认分配
                logisticNoAllocationPresenter.rfLogisticNoAllocConfirm();
                break;
        }
    }

    @Override
    public String getLoadingNo() {
        return null == etLoadingNo ? "" : etLoadingNo.getText().toString().trim();
    }

    @Override
    public void setDatas(List<AllocationEntity> datas) {
        if (null != adapter) {
            adapter.setNewData(datas);
        }
    }

    @Override
    public void cleanDatas() {
        etLoadingNo.requestFocus();
        etLoadingNo.setText("");
        if (null != adapter) {
            adapter.setNewData(new ArrayList<>());
        }
    }

    private void initAdapter() {
        adapter = new BaseQuickAdapter<AllocationEntity, BaseViewHolder>(R.layout.item_allocation, new ArrayList<AllocationEntity>()) {
            @Override
            protected void convert(@NonNull BaseViewHolder helper, AllocationEntity item) {
                helper.setText(R.id.item_text1, item.getLogisticNo());
                helper.setText(R.id.item_text2, item.getLogisticNoStatus());
            }
        };

        recyclerview.setLayoutManager(new LinearLayoutManager(this));
        recyclerview.setAdapter(adapter);
    }
}
