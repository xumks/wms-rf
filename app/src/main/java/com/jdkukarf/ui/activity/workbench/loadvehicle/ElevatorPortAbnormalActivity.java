package com.jdkukarf.ui.activity.workbench.loadvehicle;

import android.view.KeyEvent;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.TextView;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.BaseViewHolder;
import com.jdkukarf.R;
import com.jdkukarf.model.base.BaseActivity;
import com.jdkukarf.model.entity.GetToBeExceHandleTaskWorkEntity;
import com.jdkukarf.presenter.ElevatorPortAbnormalPresenter;
import com.jdkukarf.view.IElevatorPortAbnormalView;
import com.jdkukarf.widget.CleanEditText;

import java.util.ArrayList;
import java.util.List;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import butterknife.BindView;
import butterknife.OnClick;

public class ElevatorPortAbnormalActivity extends BaseActivity implements IElevatorPortAbnormalView {
    @BindView(R.id.et_serial_no)
    CleanEditText etSerialNo; //序列号
    @BindView(R.id.et_pallet_code)
    CleanEditText etPalletCode; //托盘码
    @BindView(R.id.recyclerview)
    RecyclerView recyclerview; //item

    private ElevatorPortAbnormalPresenter elevatorPortAbnormalPresenter;
    private BaseQuickAdapter<GetToBeExceHandleTaskWorkEntity.DetailListBean, BaseViewHolder> adapter;
    private List<GetToBeExceHandleTaskWorkEntity.DetailListBean> list = new ArrayList();

    @Override
    protected int initContentView() {
        return R.layout.activity_elevator_port_abnormal;
    }

    @Override
    protected void initView() {
        setToolBarTitle(getString(R.string.ElevatorMouthAbnormal));
    }

    public void initAdapter() {
        adapter = new BaseQuickAdapter<GetToBeExceHandleTaskWorkEntity.DetailListBean, BaseViewHolder>(R.layout.item_elevator_port_abnormal, list) {
            @Override
            protected void convert(@NonNull BaseViewHolder helper, GetToBeExceHandleTaskWorkEntity.DetailListBean item) {
                // 作业编号
                helper.setText(R.id.tv_job_number, item.getTaskWorkNo());
                // 托盘号
                helper.setText(R.id.tv_text_line1, item.getTaskTdrNo());
                // 装载号
                helper.setText(R.id.tv_loadingNo, item.getTaskBusinessNo());
                // 起始点
                helper.setText(R.id.tv_start_point, item.getTaskFrom());
                // 作业类型
                helper.setText(R.id.tv_job_type, item.getTaskWorkTypeNo());
                // 目的点
                helper.setText(R.id.tv_destination_point, item.getTaskTo());
                // 异形结果
                helper.setText(R.id.tv_abnormal_results, item.getCheckPassName());
                // 提升机任务
                helper.setText(R.id.tv_elevator_task, item.getTsjTaskWorkStatusName());
            }
        };

        recyclerview.setLayoutManager(new LinearLayoutManager(this));
        adapter.setOnLoadMoreListener(null, recyclerview);
        recyclerview.setAdapter(adapter);
    }

    @Override
    protected void initData() {
        elevatorPortAbnormalPresenter = new ElevatorPortAbnormalPresenter(this);
        initAdapter();
    }

    @Override
    protected void setListener() {
        // 识别托盘
        etSerialNo.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override
            public boolean onEditorAction(TextView v, int actionId, KeyEvent event) {
                if (actionId == EditorInfo.IME_ACTION_UNSPECIFIED || actionId == EditorInfo.IME_ACTION_DONE) {
                    elevatorPortAbnormalPresenter.queryTraying();
                }
                return false;
            }
        });
        // 托盘码
        etPalletCode.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override
            public boolean onEditorAction(TextView v, int actionId, KeyEvent event) {
                if (actionId == EditorInfo.IME_ACTION_UNSPECIFIED || actionId == EditorInfo.IME_ACTION_DONE) {
                    elevatorPortAbnormalPresenter.getToBeExceHandleTaskWork(false);
                }
                return false;
            }
        });
    }

    @OnClick({R.id.btn_confirm})
    void onClick(View v) {
        switch (v.getId()) {
            case R.id.btn_confirm://操作按钮
                elevatorPortAbnormalPresenter.execHandle();
                break;
        }
    }

    @Override
    public String getSerialNo() {
        return etSerialNo.getText().toString().trim();
    }

    @Override
    public String getPalletCode() {
        return etPalletCode.getText().toString().trim();
    }

    @Override
    public void setSerialNo(String serialNo) {
        etSerialNo.setText(serialNo);
    }

    @Override
    public void focusSerialNo() {
        etSerialNo.requestFocus();
    }

    @Override
    public void setPalletCode(String palletCode) {
        etPalletCode.setText(palletCode);
    }

    @Override
    public void focusPalletCode() {
        etPalletCode.requestFocus();
    }

    @Override
    public void refresh(List<GetToBeExceHandleTaskWorkEntity.DetailListBean> data) {
        list.clear();
        adapter.addData(data);
        adapter.notifyDataSetChanged();
    }

    @Override
    public List<GetToBeExceHandleTaskWorkEntity.DetailListBean> getList() {
        return list;
    }
}
