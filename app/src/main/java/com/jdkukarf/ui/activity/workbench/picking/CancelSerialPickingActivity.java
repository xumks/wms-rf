package com.jdkukarf.ui.activity.workbench.picking;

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
import com.jdkukarf.model.base.BaseActivity;
import com.jdkukarf.model.entity.SerialDetailEntity;
import com.jdkukarf.model.util.Utils;
import com.jdkukarf.presenter.CancelSerialPickingPresent;
import com.jdkukarf.ui.adapter.Adapter_ReceiveGood_Add;
import com.jdkukarf.view.ICancelSerialPickingView;
import com.jdkukarf.widget.CleanEditText;

import java.util.ArrayList;
import java.util.List;

import butterknife.BindView;
import butterknife.OnClick;

/**
 * 序列号取消拣货
 * created by yuxueqing on 2023-08-10
 */
public class CancelSerialPickingActivity extends BaseActivity implements ICancelSerialPickingView {
    @BindView(R.id.recycleView)
    RecyclerView mRecyclerView;

    // 序列号
    @BindView(R.id.serialNumber)
    CleanEditText serialNumber;

    // 上架库位
    @BindView(R.id.locCode)
    CleanEditText locCode;

    // 序列号添加按钮
    @BindView(R.id.add)
    Button add;

    // 确认收货
    @BindView(R.id.comfireCancelPicking)
    Button comfireCancelPicking;

    // 件数
    @BindView(R.id.numberCounts)
    TextView numberCounts;

    private Adapter_ReceiveGood_Add adapter;
    private LinearLayoutManager layoutManager;
    private CancelSerialPickingPresent cancelSerialPickingPresent;

    @Override
    protected int initContentView() {
        return R.layout.activity_cancel_serial_picking;
    }

    @Override
    protected void initView() {
        adapter = new Adapter_ReceiveGood_Add(this);
        layoutManager = new LinearLayoutManager(this);
        layoutManager.setOrientation(RecyclerView.VERTICAL);
        mRecyclerView.setItemAnimator(new DefaultItemAnimator());
        mRecyclerView.setLayoutManager(layoutManager);
        mRecyclerView.setAdapter(adapter);
    }

    @Override
    protected void initData() {
        cancelSerialPickingPresent = new CancelSerialPickingPresent(this);
        setToolBarTitle(getString(R.string.SerialNumberCancellationOfPicking));
    }

    @Override
    protected void setListener() {
        serialNumber.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override
            public boolean onEditorAction(TextView textView, int i, KeyEvent keyEvent) {
                if (i == EditorInfo.IME_ACTION_UNSPECIFIED || i == EditorInfo.IME_ACTION_DONE) {
                    setAdapterData();
                }
                return false;
            }
        });
        adapter.setOnItemChildClickListener(new BaseQuickAdapter.OnItemChildClickListener() {
            @Override
            public void onItemChildClick(BaseQuickAdapter adapter, View view, int position) {
                adapter.remove(position);
                numberCounts.setText("" + adapter.getData().size());
            }
        });
    }

    @OnClick({R.id.add, R.id.comfireCancelPicking})
    void onClick(View v) {
        switch (v.getId()) {
            case R.id.add: {//序列号加入
                setAdapterData();
                break;
            }
            case R.id.comfireCancelPicking: {     //确认
                cancelSerialPickingPresent.comfireCancelPicking();
                break;
            }
        }
    }

    private void setAdapterData() {
        requestFocus();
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
            if (item instanceof SerialDetailEntity) {
                if (Utils.getSerialNum(getSerialNumber()).equals(((SerialDetailEntity) item).getSerialNo())) {
                    showMsg(R.string.SerialNumberExistsInList);
                    playErrorSoundPool();
                    return;
                }
            }
        }
        cancelSerialPickingPresent.WMSRF_SERIAL_CANCEL_PICKING_SCAN();
    }

    public void requestFocus() {
        serialNumber.postDelayed(new Runnable() {
            @Override
            public void run() {
                serialNumber.clearFocus();
                serialNumber.requestFocus();
            }
        }, 100);
    }

    @Override
    public String getSerialNumber() {
        return serialNumber.getText().toString().trim();
    }

    @Override
    public String getLocCode() {
        return locCode.getText().toString().trim();
    }

    @Override
    public List<Object> getAdapterData() {
        return adapter.getData();
    }

    public void addAdapterData(SerialDetailEntity serialDetailEntity) {
        SerialDetailEntity entity = new SerialDetailEntity();
        entity.setSerialNo(serialDetailEntity.getSerialNo());//序列号
        entity.setWorkNo(Utils.getWorkCode(getSerialNumber()));//工单号
        entity.setModelNo(Utils.getModelNo(getSerialNumber()));//番号
        entity.setLotNum(Utils.getLotNum(getSerialNumber()));//批次号
        entity.setAllocId(serialDetailEntity.getAllocId());
        entity.setSkuCode(serialDetailEntity.skuCode);
        entity.setSoNo(serialDetailEntity.getSoNo());
        adapter.addData(entity);
        numberCounts.setText("" + adapter.getData().size());
        playSuccessfulSoundPool();
    }

    @Override
    public boolean isPlaySoundPool() {
        return true;
    }

    @Override
    public void cleanView() {
        serialNumber.setText("");
        numberCounts.setText(numberCounts + "");
        locCode.setText("");
    }

    @Override
    public void cleanData() {
        cleanView();
        adapter.setNewData(new ArrayList<>());
        numberCounts.setText("");
        serialNumber.requestFocus();
    }
}
