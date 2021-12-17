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
import com.jdkukarf.presenter.WaveNoAllocationPresenter;
import com.jdkukarf.view.ILogisticNoAllocationView;
import com.jdkukarf.view.IWaveNoAllocationView;
import com.jdkukarf.widget.CleanEditText;

import java.util.ArrayList;
import java.util.List;

import androidx.annotation.NonNull;
import androidx.appcompat.widget.AppCompatTextView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import butterknife.BindView;
import butterknife.OnClick;

/**
 * Description:订单波次分配
 */
public class WaveNoAllocationActivity extends BaseActivity implements IWaveNoAllocationView {
    @BindView(R.id.et_loading_no)
    CleanEditText etLoadingNo;//装载号
    @BindView(R.id.tv_order_wave)
    AppCompatTextView tvOrderWave;//订单波次号
    @BindView(R.id.tv_state)
    AppCompatTextView tvState;//状态
    @BindView(R.id.btn_query)
    Button btn_query;//按钮
    @BindView(R.id.recyclerview)
    RecyclerView recyclerview;//按钮
    @BindView(R.id.btn_confirm)
    Button btn_confirm;//按钮

    private WaveNoAllocationPresenter waveNoAllocationPresenter;
    BaseQuickAdapter<AllocationEntity, BaseViewHolder> adapter;


    @Override
    protected int initContentView() {
        return R.layout.activity_wave_no_allocation;
    }

    @Override
    protected void initView() {
        setToolBarTitle(getResources().getString(R.string.wave_no_allocation));
        initAdapter();
    }

    @Override
    protected void initData() {
        waveNoAllocationPresenter = new WaveNoAllocationPresenter(this);
    }

    @Override
    protected void setListener() {
        etLoadingNo.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override
            public boolean onEditorAction(TextView v, int actionId, KeyEvent event) {
                if (actionId == EditorInfo.IME_ACTION_UNSPECIFIED || actionId == EditorInfo.IME_ACTION_DONE) {
                    waveNoAllocationPresenter.rfWaveAllocNext();
                }
                return false;
            }
        });
    }

    @OnClick({R.id.btn_query, R.id.btn_confirm})
    void onClick(View v) {
        switch (v.getId()) {
            case R.id.btn_query://查询
                waveNoAllocationPresenter.rfWaveAllocNext();
                break;
            case R.id.btn_confirm://确认分配
                waveNoAllocationPresenter.rfWaveNoAllocConfirm();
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
    public void setWaveNo(String waveNo) {
        tvOrderWave.setText(waveNo);
    }

    @Override
    public void setWaveStatus(String waveStatus) {
        tvState.setText(waveStatus);
    }

    @Override
    public String getWaveNo() {
        return null != tvOrderWave ? tvOrderWave.getText().toString().trim() : "";
    }

    @Override
    public void cleanDatas() {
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
