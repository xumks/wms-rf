package com.jdkukarf.ui.activity.workbench.loadvehicle;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.KeyEvent;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.Button;
import android.widget.TextView;

import androidx.recyclerview.widget.DefaultItemAnimator;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.jdkukarf.R;
import com.jdkukarf.global.Constants;
import com.jdkukarf.model.base.BaseActivity;
import com.jdkukarf.model.entity.SerialDetailNewEntity;
import com.jdkukarf.model.entity.TransferLoadEntity;
import com.jdkukarf.model.util.Utils;
import com.jdkukarf.presenter.TransferLoadConfirmPresenter;
import com.jdkukarf.ui.adapter.Adapter_CompleteLoad_Add;
import com.jdkukarf.view.ITransferLoadConfirmView;
import com.jdkukarf.widget.CleanEditText;

import butterknife.BindView;
import butterknife.OnClick;

/**
 * Description: 调拨装车确认
 *
 * @author yuxueqing
 * @date 2022-02-16 16:25
 */
public class TransferLoadConfirmActivity extends BaseActivity implements ITransferLoadConfirmView {
    //序列号
    @BindView(R.id.serialNumber)
    CleanEditText serialNumber;
    //装车单号
    @BindView(R.id.ed_loadNo)
    CleanEditText edLoadNo;
    //装载号
    @BindView(R.id.ed_logisticsNo)
    CleanEditText edLogisticsNo;
    //已扫数据显示区
    @BindView(R.id.recycleView)
    RecyclerView mRecyclerView;
    //件数
    @BindView(R.id.numberCounts)
    TextView numberCounts;
    //数量
    @BindView(R.id.serialNoQty)
    TextView serialNoQty;
    //装车确认
    @BindView(R.id.comfireReceive)
    Button comfireReceive;
    //序列号添加按钮（底部'确认'按钮）
    @BindView(R.id.add)
    Button add;

    private TransferLoadConfirmPresenter transferLoadConfirmPresenter;
    private Adapter_CompleteLoad_Add adapter;
    private LinearLayoutManager layoutManager;
    private String ldNo = "";

    @Override
    protected int initContentView() {
        return R.layout.transfer_load_confirm;
    }

    @Override
    public void initView() {
        // 序列号框获取焦点
        getWindow().getDecorView().post(new Runnable() {
            public void run() {
                edLogisticsNo.clearFocus();
                edLogisticsNo.requestFocus();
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
        ldNo = "";
    }

    @Override
    public void initData() {
        setToolBarTitle("调拨装车");

        transferLoadConfirmPresenter = new TransferLoadConfirmPresenter(this);

        TransferLoadEntity transferLoadEntity = (TransferLoadEntity) getIntent().getSerializableExtra("inParam");
        if (transferLoadEntity == null) {
            showMsg("获取数据异常！");
            return;
        }

        edLoadNo.setText(transferLoadEntity.getLdNo());
        ldNo = transferLoadEntity.getLdNo();
    }

    @Override
    protected void setListener() {
        serialNumber.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override
            public boolean onEditorAction(TextView textView, int i, KeyEvent keyEvent) {
                if ((i == EditorInfo.IME_ACTION_UNSPECIFIED && (keyEvent != null && keyEvent.getKeyCode() == KeyEvent.KEYCODE_ENTER && keyEvent.getAction() == KeyEvent.ACTION_UP)) || i == EditorInfo.IME_ACTION_DONE) {
                    setAdapterData(false);
                }
                return false;
            }
        });
        adapter.setOnItemChildClickListener(new BaseQuickAdapter.OnItemChildClickListener() {
            @Override
            public void onItemChildClick(BaseQuickAdapter adapter, View view, int position) {
                //删除后台数据
                SerialDetailNewEntity data = (SerialDetailNewEntity) adapter.getData().get(position);
                long jobId = data.getJobId();
                transferLoadConfirmPresenter.removeTransferLoadSerialByPk(jobId, position);
            }
        });
        edLogisticsNo.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override
            public boolean onEditorAction(TextView textView, int i, KeyEvent keyEvent) {
                if ((i == EditorInfo.IME_ACTION_UNSPECIFIED && (keyEvent != null && keyEvent.getKeyCode() == KeyEvent.KEYCODE_ENTER && keyEvent.getAction() == KeyEvent.ACTION_UP)) || i == EditorInfo.IME_ACTION_DONE) {
                    requestSerialNumFocus();
                }
                return false;
            }
        });
    }

    @OnClick({R.id.add, R.id.comfireReceive})
    void onClick(View v) {
        switch (v.getId()) {
            case R.id.add: {// 序列号加入
                setAdapterData(true);
                break;
            }
            case R.id.comfireReceive: {// 确认
                initView();
                //回到调拨装车确认前页面
                Bundle bundle = new Bundle();
                bundle.putString(Constants.BROADCAST_CODE, "clean");
                Intent i = new Intent(Constants.BROADCAST_ACTION);
                i.putExtras(bundle);
                sendBroadcast(i);
                Utils.start_Activity(this, TransferLoadActivity.class);
                break;
            }
        }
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

    private void setAdapterData(Boolean addFlag) {
        requestSerialNumFocus();
        if (TextUtils.isEmpty(getEdLogisticsNo())) {
            showMsg("请先扫描或输入装载号！");
            playErrorSoundPool();
            return;
        }
        if (TextUtils.isEmpty(getSerialNumber())) {
            showMsg("请先扫描或输入序列号！");
            playErrorSoundPool();
            return;
        }
        if (TextUtils.isEmpty(Utils.getSerialNum(getSerialNumber()))) {
            showMsg("您输入的序列号有误！");
            playErrorSoundPool();
            return;
        }
        for (Object item : adapter.getData()) {
            if (item instanceof SerialDetailNewEntity) {
                if (Utils.getSerialNum(getSerialNumber()).equals(((SerialDetailNewEntity) item).getSerialNo())) {
                    showMsg("该序列号已存在列表！");
                    playErrorSoundPool();
                    return;
                }
            }
        }
        // 检查序列号
        transferLoadConfirmPresenter.checkSerialNo(addFlag);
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
    public void setLdNo(String ldNo) {
        this.ldNo = ldNo;
    }

    @Override
    public String getLdNo() {
        return this.ldNo;
    }

    @Override
    public String getEdLogisticsNo() {
        return edLogisticsNo.getText().toString().trim();
    }

    @Override
    public void disableQtyAndConfirm() {
        add.setEnabled(false);
        serialNoQty.setEnabled(false);
    }

    @Override
    public void enableQtyAndConfirm() {
        add.setEnabled(true);
        serialNoQty.setEnabled(true);
    }
}
