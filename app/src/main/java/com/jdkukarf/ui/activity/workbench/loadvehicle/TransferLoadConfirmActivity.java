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
import com.jdkukarf.model.util.ArithUtil;
import com.jdkukarf.model.util.Utils;
import com.jdkukarf.presenter.TransferLoadConfirmPresenter;
import com.jdkukarf.ui.adapter.Adapter_CompleteLoad_Add;
import com.jdkukarf.ui.adapter.Adapter_TransferLoad_Add;
import com.jdkukarf.ui.adapter.Adapter_TrayInfo_Add;
import com.jdkukarf.view.ITransferLoadConfirmView;
import com.jdkukarf.widget.CleanEditText;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;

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
    //托盘信息显示区
    @BindView(R.id.trayInfoRecycleView)
    RecyclerView mTrayInfoRecycleView;
    //件数
    @BindView(R.id.numberCounts)
    TextView numberCounts;
    //板数
    @BindView(R.id.trayCounts)
    TextView trayCounts;
    //数量
    @BindView(R.id.serialNoQty)
    TextView serialNoQty;
    //装车确认
    @BindView(R.id.comfireReceive)
    Button comfireReceive;
    //序列号添加按钮（底部'确认'按钮）
    @BindView(R.id.add)
    Button add;
    //商品明细
    @BindView(R.id.skuInfo)
    Button skuInfoBtn;
    //托盘明细
    @BindView(R.id.trayInfo)
    Button trayInfoBtn;
    //托盘号扫描框
    @BindView(R.id.ed_trayNo)
    CleanEditText edTrayNo;

    private TransferLoadConfirmPresenter transferLoadConfirmPresenter;
    private Adapter_TransferLoad_Add adapter;
    private Adapter_TrayInfo_Add trayInfoAdapter;
    private LinearLayoutManager layoutManager;
    private LinearLayoutManager trayInfoLayoutManager;
    private String ldNo = "";
    private SerialDetailNewEntity serialDetailEntity = null;// 当非序列号管理产品时，校验后的数据保存到这里

    @Override
    protected int initContentView() {
        return R.layout.transfer_load_confirm;
    }

    @Override
    public void initView() {
        // 装载号框获取焦点
        getWindow().getDecorView().post(new Runnable() {
            public void run() {
                edLogisticsNo.clearFocus();
                edLogisticsNo.requestFocus();
            }
        });

        adapter = new Adapter_TransferLoad_Add(this);
        trayInfoAdapter = new Adapter_TrayInfo_Add(this);

        layoutManager = new LinearLayoutManager(this);
        layoutManager.setOrientation(RecyclerView.VERTICAL);

        mRecyclerView.setItemAnimator(new DefaultItemAnimator());
        mRecyclerView.setLayoutManager(layoutManager);
        mRecyclerView.setAdapter(adapter);

        trayInfoLayoutManager = new LinearLayoutManager(this);
        trayInfoLayoutManager.setOrientation(RecyclerView.VERTICAL);

        mTrayInfoRecycleView.setItemAnimator(new DefaultItemAnimator());
        mTrayInfoRecycleView.setLayoutManager(trayInfoLayoutManager);
        mTrayInfoRecycleView.setAdapter(trayInfoAdapter);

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
        // 扫描序列号
        serialNumber.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override
            public boolean onEditorAction(TextView textView, int i, KeyEvent keyEvent) {
                if ((i == EditorInfo.IME_ACTION_UNSPECIFIED && (keyEvent != null && keyEvent.getKeyCode() == KeyEvent.KEYCODE_ENTER && keyEvent.getAction() == KeyEvent.ACTION_UP))
                        || i == EditorInfo.IME_ACTION_DONE) {
                    requestSerialNumFocus();
                    setAdapterData(false);
                }
                return true;
            }
        });
        // 删除商品信息
        adapter.setOnItemChildClickListener(new BaseQuickAdapter.OnItemChildClickListener() {
            @Override
            public void onItemChildClick(BaseQuickAdapter adapter, View view, int position) {
                //删除后台数据
                SerialDetailNewEntity data = (SerialDetailNewEntity) adapter.getData().get(position);
                long jobId = data.getJobId();
                transferLoadConfirmPresenter.removeTransferLoadSerialByPk(jobId, position);
            }
        });
        // 删除托盘信息
        trayInfoAdapter.setOnItemChildClickListener(new BaseQuickAdapter.OnItemChildClickListener() {
            @Override
            public void onItemChildClick(BaseQuickAdapter adapter, View view, int position) {
                SerialDetailNewEntity data = (SerialDetailNewEntity) trayInfoAdapter.getData().get(position);
                if (data == null) {
                    showMsg("删除失败");
                    playErrorSoundPool();
                    return;
                }

                transferLoadConfirmPresenter.removeTrayInfoSerialByTrayNo(data, position);

            }
        });
        // 扫描装载号后自动聚焦到序列号框
        edLogisticsNo.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override
            public boolean onEditorAction(TextView textView, int i, KeyEvent keyEvent) {
                if ((i == EditorInfo.IME_ACTION_UNSPECIFIED && (keyEvent != null && keyEvent.getKeyCode() == KeyEvent.KEYCODE_ENTER && keyEvent.getAction() == KeyEvent.ACTION_UP)) || i == EditorInfo.IME_ACTION_DONE) {
                    requestSerialNumFocus();
                }
                return true;
            }
        });
        // 扫描托盘号
        edTrayNo.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override
            public boolean onEditorAction(TextView textView, int i, KeyEvent keyEvent) {
                if ((i == EditorInfo.IME_ACTION_UNSPECIFIED && (keyEvent != null && keyEvent.getKeyCode() == KeyEvent.KEYCODE_ENTER && keyEvent.getAction() == KeyEvent.ACTION_UP)) || i == EditorInfo.IME_ACTION_DONE) {
                    setAdapterData(false);
                }
                return true;
            }
        });
    }

    @OnClick({R.id.add, R.id.comfireReceive, R.id.skuInfo, R.id.trayInfo})
    void onClick(View v) {
        switch (v.getId()) {
            case R.id.add: {// 确认
                //
                setAdapterData(true);
                break;
            }
            case R.id.comfireReceive: {// 确认装车
                transferLoadConfirmPresenter.confirmLd();
                break;
            }
            case R.id.skuInfo: {
                mRecyclerView.setVisibility(View.VISIBLE);
                skuInfoBtn.setBackground(getResources().getDrawable(R.drawable.border1));
                skuInfoBtn.setTextColor(getResources().getColor(R.color.black));

                mTrayInfoRecycleView.setVisibility(View.GONE);
                trayInfoBtn.setBackground(getResources().getDrawable(R.color.text_color_hint));
                trayInfoBtn.setTextColor(getResources().getColor(R.color.white));
                break;
            }
            case R.id.trayInfo: {
                mRecyclerView.setVisibility(View.GONE);
                skuInfoBtn.setBackground(getResources().getDrawable(R.color.text_color_hint));
                skuInfoBtn.setTextColor(getResources().getColor(R.color.white));

                mTrayInfoRecycleView.setVisibility(View.VISIBLE);
                trayInfoBtn.setBackground(getResources().getDrawable(R.drawable.border1));
                trayInfoBtn.setTextColor(getResources().getColor(R.color.black));
                break;
            }
        }
    }

    // 非序列号管理产品，手动向适配器加入数据
    @Override
    public void addAdapterDataManual(SerialDetailNewEntity serialDetailEntity, Boolean addFlag) {
        Double goodsQuantity = Utils.getGoodsQuantity(this.getSerialNumber());
        if (goodsQuantity == 0D) {
            goodsQuantity = 1D;
        }
        this.enableQtyAndConfirm();
        this.setSerialDetailEntity(serialDetailEntity);
        this.setQty(goodsQuantity.intValue());

        if (addFlag) {
            addAdapterData(serialDetailEntity);
            this.disableQtyAndConfirm();
            this.setQty(1);
        }
    }

    @Override
    public String getSerialNumber() {
        return serialNumber.getText().toString().trim();
    }

    @Override
    public String getTrayNo() {
        return edTrayNo.getText().toString().trim();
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

    // 托盘号获取焦点
    @Override
    public void requestTrayNoFocus() {
        edTrayNo.setEnabled(true);
        getWindow().getDecorView().post(new Runnable() {
            public void run() {
                edTrayNo.clearFocus();
                edTrayNo.requestFocus();
            }
        });
    }

    @Override
    public Integer getQty() {
        return Integer.valueOf(serialNoQty.getText().toString().trim());
    }

    public void setQty(Integer qty) {
        serialNoQty.setText(qty + "");
    }

    private void setAdapterData(Boolean addFlag) {
        if (!TextUtils.isEmpty(getTrayNo())) {
            this.requestTrayNoFocus();
        } else {
            this.requestSerialNumFocus();
        }

        if (TextUtils.isEmpty(getEdLogisticsNo())) {
            showMsg("请先扫描或输入装载号！");
            playErrorSoundPool();
            return;
        }
        if (TextUtils.isEmpty(getSerialNumber()) && TextUtils.isEmpty(getTrayNo())) {
            showMsg("请先扫描或输入序列号或托盘号！");
            playErrorSoundPool();
            return;
        }
        if (!TextUtils.isEmpty(getSerialNumber()) && TextUtils.isEmpty(Utils.getSerialNum(getSerialNumber()))) {
            showMsg("您输入的序列号有误！");
            playErrorSoundPool();
            return;
        }

        // 当只扫描托盘号时，不管是序列号或非序列号直接保存
        if (TextUtils.isEmpty(getSerialNumber()) && !TextUtils.isEmpty(getTrayNo())) {
            addFlag = true;
        }

        // 检查序列号
        transferLoadConfirmPresenter.checkSerialNo(addFlag);
    }

    @Override
    public void addAdapterData(SerialDetailNewEntity entity) {
        List<Object> list = adapter.getData();
        if (list != null && list.size() > 0 && entity != null && !entity.isSerial()) {
            List<SerialDetailNewEntity> items = new ArrayList<>();
            for (int i = 0; i < list.size(); i++) {
                Object item = list.get(i);
                SerialDetailNewEntity one = (SerialDetailNewEntity) item;
                if (entity.getSkuCode().equals(one.getSkuCode())) {
                    Double qty = one.qty + entity.qty;
                    one.setQty(qty);
                    list.set(i, one);
                    adapter.setData(i, one);
                    numberCounts.setText("" + getAdaptSumQty());
                    return;
                }
            }
        }

        adapter.addData(entity);
        numberCounts.setText("" + getAdaptSumQty());

        List<Object> trayInfoAdapterDataList = trayInfoAdapter.getData();
        if (trayInfoAdapterDataList != null && trayInfoAdapterDataList.size() > 0) {
            for (Object obj : trayInfoAdapterDataList) {
                SerialDetailNewEntity item = (SerialDetailNewEntity) obj;
                if (!TextUtils.isEmpty(entity.getTraceId()) && !entity.getTraceId().equals(item.getTraceId())) {
                    trayInfoAdapter.addData(entity);
                    trayCounts.setText(trayInfoAdapter.getData().size() + "");
                }
            }
        } else {
            trayInfoAdapter.addData(entity);
            trayCounts.setText(trayInfoAdapter.getData().size() + "");
        }
    }

    public Double getAdaptSumQty() {
        Double sumQty = 0D;
        List<Object> list = adapter.getData();
        if (list != null && list.size() > 0) {
            for (int i = 0; i < list.size(); i++) {
                Object item = list.get(i);
                SerialDetailNewEntity one = (SerialDetailNewEntity) item;
                sumQty = ArithUtil.add(sumQty, one.getQty());
            }
        }

        return sumQty;
    }


    // 删除适配器中数据
    @Override
    public void removeAdaptData(int position) {
        adapter.remove(position);
        numberCounts.setText("" + getAdaptSumQty());
        this.requestSerialNumFocus();
    }

    // 删除商品信息
    @Override
    public void removeSkuAdaptData(String traceId) {
        if (TextUtils.isEmpty(traceId)) {
            return;
        }
        List<Object> list = adapter.getData();
        if (list.isEmpty()) {
            return;
        }

        List<SerialDetailNewEntity> skuAdaptData = new ArrayList<>();
        for (Object obj : list) {
            SerialDetailNewEntity item = (SerialDetailNewEntity) obj;
            if (TextUtils.isEmpty(item.getTraceId())) {
                skuAdaptData.add(item);
            } else if (!TextUtils.isEmpty(item.getTraceId()) && !traceId.equals(item.getTraceId())) {
                skuAdaptData.add(item);
            }
        }

        if (skuAdaptData.isEmpty()) {
            adapter.setNewData(null);
            numberCounts.setText("" + 0);
            return;
        }

        adapter.setNewData(Collections.singletonList(skuAdaptData));
        numberCounts.setText("" + getAdaptSumQty());
    }

    // 删除托盘信息
    @Override
    public void removeTrayAdaptData(int position) {
        trayInfoAdapter.remove(position);
        trayCounts.setText("" + trayInfoAdapter.getData().size());
    }

    @Override
    public void removeTrayAdaptDataByIds(Set<String> traceIds) {
        if (traceIds.isEmpty()) {
            return;
        }

        List<Object> adapterData = adapter.getData();
        if (adapterData.isEmpty()) {
            trayInfoAdapter.setNewData(null);
            trayCounts.setText("" + 0);
            return;
        }

        int traceCount = 0;
        for (Object obj : adapterData) {
            SerialDetailNewEntity item = (SerialDetailNewEntity) obj;
            if (!TextUtils.isEmpty(item.getTraceId()) && traceIds.contains(item.getTraceId())) {
                traceCount += 1;
            }
        }

        if (traceCount >= 1) {
            return;
        }

        List<Object> list = trayInfoAdapter.getData();
        if (list.isEmpty()) {
            return;
        }

        List<SerialDetailNewEntity> trayAdaptData = new ArrayList<>();
        for (Object obj : list) {
            SerialDetailNewEntity item = (SerialDetailNewEntity) obj;
            if (TextUtils.isEmpty(item.getTraceId())) {
                trayAdaptData.add(item);
            } else if (!TextUtils.isEmpty(item.getTraceId()) && !traceIds.contains(item.getTraceId())) {
                trayAdaptData.add(item);
            }
        }

        if (trayAdaptData.isEmpty()) {
            trayInfoAdapter.setNewData(null);
            trayCounts.setText("" + 0);
            return;
        }

        trayInfoAdapter.setNewData(Collections.singletonList(trayAdaptData));
        trayCounts.setText("" + trayInfoAdapter.getData().size());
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

    public SerialDetailNewEntity getSerialDetailEntity() {
        return serialDetailEntity;
    }

    public void setSerialDetailEntity(SerialDetailNewEntity serialDetailEntity) {
        this.serialDetailEntity = serialDetailEntity;
    }

    @Override
    public void toLastPage() {
        initView();
        //回到调拨装车确认前页面
        Bundle bundle = new Bundle();
        bundle.putString(Constants.BROADCAST_CODE, "clean");
        Intent i = new Intent(Constants.BROADCAST_ACTION);
        i.putExtras(bundle);
        sendBroadcast(i);
        Utils.start_Activity(this, TransferLoadActivity.class);
    }
}
