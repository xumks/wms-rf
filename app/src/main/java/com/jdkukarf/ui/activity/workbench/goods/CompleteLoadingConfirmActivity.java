package com.jdkukarf.ui.activity.workbench.goods;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.KeyEvent;
import android.view.MenuItem;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.Button;
import android.widget.TextView;

import androidx.recyclerview.widget.DefaultItemAnimator;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.alibaba.fastjson.JSON;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.jdkukarf.R;
import com.jdkukarf.global.Constants;
import com.jdkukarf.model.base.BaseActivity;
import com.jdkukarf.model.entity.AsnHeardResponseEntity;
import com.jdkukarf.model.entity.CompleteLoadingEntity;
import com.jdkukarf.model.entity.SerialDetailNewEntity;
import com.jdkukarf.model.util.Utils;
import com.jdkukarf.presenter.CompleteLoadingConfirmPresenter;
import com.jdkukarf.ui.activity.workbench.loadvehicle.TransferLoadActivity;
import com.jdkukarf.ui.adapter.Adapter_CompleteLoad_Add;
import com.jdkukarf.ui.adapter.Adapter_CompleteMove_Add;
import com.jdkukarf.view.ICompleteLoadConfirmView;
import com.jdkukarf.widget.CleanEditText;

import butterknife.BindView;
import butterknife.OnClick;

/**
 * 完工装车确认
 *
 * @author yuxueqing
 */
public class CompleteLoadingConfirmActivity extends BaseActivity implements ICompleteLoadConfirmView {
    //序列号
    @BindView(R.id.serialNumber)
    CleanEditText serialNumber;
    //序列号
    @BindView(R.id.ed_loadNo)
    CleanEditText edLoadNo;
    //已扫数据显示区
    @BindView(R.id.recycleView)
    RecyclerView mRecyclerView;
    //件数
    @BindView(R.id.numberCounts)
    TextView numberCounts;
    //装车确认
    @BindView(R.id.comfireReceive)
    Button comfireReceive;
    //序列号添加按钮
    @BindView(R.id.add)
    Button add;

    private CompleteLoadingConfirmPresenter completeLoadingConfirmPresenter;
    private Adapter_CompleteLoad_Add adapter;
    private LinearLayoutManager layoutManager;
    private String loadNo = "";

    @Override
    protected int initContentView() {
        return R.layout.complete_order_loading_confirm;
    }

    @Override
    public void initView() {
        // 序列号框获取焦点
        getWindow().getDecorView().post(new Runnable() {
            public void run() {
                serialNumber.clearFocus();
                serialNumber.requestFocus();
            }
        });

        adapter = new Adapter_CompleteLoad_Add(this);
        layoutManager = new LinearLayoutManager(this);
        layoutManager.setOrientation(RecyclerView.VERTICAL);
        mRecyclerView.setItemAnimator(new DefaultItemAnimator());
        mRecyclerView.setLayoutManager(layoutManager);
        mRecyclerView.setAdapter(adapter);

        serialNumber.setText("");
        numberCounts.setText("0");
        loadNo = "";
    }

    @Override
    public void initData() {
        setToolBarTitle(getString(R.string.StartLoadingAfterCompletion));

        completeLoadingConfirmPresenter = new CompleteLoadingConfirmPresenter(this);

//        CompleteLoadingEntity completeLoadingEntity = (CompleteLoadingEntity) getIntent().getSerializableExtra("inParam");
        CompleteLoadingEntity completeLoadingEntity = JSON.parseObject(getIntent().getStringExtra("inParam"), CompleteLoadingEntity.class);
        if (completeLoadingEntity == null) {
            showMsg(R.string.FailedToRetrieveData);
            return;
        }

        edLoadNo.setText(completeLoadingEntity.getLoadNo());
        loadNo = completeLoadingEntity.getLoadNo();
    }

    @Override
    protected void setListener() {
        serialNumber.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override
            public boolean onEditorAction(TextView textView, int i, KeyEvent keyEvent) {
                if ((i == EditorInfo.IME_ACTION_UNSPECIFIED && (keyEvent != null && keyEvent.getKeyCode() == KeyEvent.KEYCODE_ENTER && keyEvent.getAction() == KeyEvent.ACTION_UP)) || i == EditorInfo.IME_ACTION_DONE) {
                    requestSerialNumFocus();
                    setAdapterData();
                }
                return true;
            }
        });
        adapter.setOnItemChildClickListener(new BaseQuickAdapter.OnItemChildClickListener() {
            @Override
            public void onItemChildClick(BaseQuickAdapter adapter, View view, int position) {
                //删除后台数据
                SerialDetailNewEntity data = (SerialDetailNewEntity) adapter.getData().get(position);
                long jobId = data.getJobId();
                completeLoadingConfirmPresenter.removeMoveSerialByPk(jobId, position);
            }
        });
    }

    @OnClick({R.id.add, R.id.comfireReceive})
    void onClick(View v) {
        switch (v.getId()) {
            case R.id.add: {// 序列号加入
                setAdapterData();
                break;
            }
            case R.id.comfireReceive: {// 确认
                // 更新头状态为完全装车
                completeLoadingConfirmPresenter.comfireReceive();
                break;
            }
        }
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            // 如果没有没有扫码明细，则删除完工装车头信息
            completeLoadingConfirmPresenter.deleteHeaderIfNoScanData();

            finish();

            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        if (keyCode == KeyEvent.KEYCODE_BACK) {
            // 如果没有没有扫码明细，则删除完工装车头信息
            completeLoadingConfirmPresenter.deleteHeaderIfNoScanData();

            finish();
            return true;
        }
        return super.onKeyDown(keyCode, event);
    }


    /**
     * 回到上个页面
     */
    @Override
    public void goToLastPage() {
        //回到调拨装车确认前页面
        Bundle bundle = new Bundle();
        bundle.putString(Constants.BROADCAST_CODE, "clean");
        Intent i = new Intent(Constants.BROADCAST_ACTION);
        i.putExtras(bundle);
        sendBroadcast(i);
        Utils.start_Activity(this, CompleteLoadingActivity.class);
    }

    @Override
    public String getSerialNumber() {
        return serialNumber.getText().toString().trim();
    }

    @Override
    public boolean isPlaySoundPool() {
        return true;
    }

    @Override
    public void requestSerialNumFocus() {
        serialNumber.setEnabled(true);
        getWindow().getDecorView().post(new Runnable() {
            public void run() {
                serialNumber.clearFocus();
                serialNumber.requestFocus();
            }
        });
    }

    private void setAdapterData() {
        requestSerialNumFocus();
        if (TextUtils.isEmpty(getSerialNumber())) {
            showMsg(R.string.PleaseScanOrEnterSerialNumber);
            playErrorSoundPool();
            return;
        }
        if (TextUtils.isEmpty(Utils.getSerialNum(getSerialNumber()))) {
            showMsg(R.string.InvalidSerialNumber);
            playErrorSoundPool();
            return;
        }
        for (Object item : adapter.getData()) {
            if (item instanceof SerialDetailNewEntity) {
                if (Utils.getSerialNum(getSerialNumber()).equals(((SerialDetailNewEntity) item).getSerialNo())) {
                    showMsg(R.string.SerialNumberExistsInList);
                    playErrorSoundPool();
                    return;
                }
            }
        }
        // 检查序列号
        completeLoadingConfirmPresenter.checkSerialNo();
    }

    @Override
    public void addAdapterData(SerialDetailNewEntity entity) {
        entity.setSerialNo(Utils.getSerialNum(getSerialNumber()));//序列号
        adapter.addData(entity);
        numberCounts.setText("" + adapter.getData().size());
    }

    // 删除适配器中数据
    @Override
    public void removeAdaptData(int position) {
        adapter.remove(position);
        numberCounts.setText("" + adapter.getData().size());
    }

    @Override
    public void setLoadNo(String moveNo) {
        this.loadNo = moveNo;
    }

    @Override
    public String getLoadNo() {
        return this.loadNo;
    }
}
