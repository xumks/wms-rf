package com.jdkukarf.ui.activity.workbench.goods;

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
import com.jdkukarf.presenter.PrintLocPresent;
import com.jdkukarf.ui.adapter.Adapter_ReceiveGood_Add;
import com.jdkukarf.view.IPrintLocView;
import com.jdkukarf.widget.CleanEditText;

import java.util.ArrayList;
import java.util.List;

import butterknife.BindView;
import butterknife.OnClick;

/**
 * Created by yuxueqing on 2022-05-23
 * 库位补打
 */
public class PrintLocActivity extends BaseActivity implements IPrintLocView {

    @BindView(R.id.serialNumber)
    CleanEditText serialNumber;     //序列号
    @BindView(R.id.recycleView)
    RecyclerView mRecyclerView;
    @BindView(R.id.add)
    Button add;               //序列号添加按钮
    @BindView(R.id.comfireReceive)
    Button comfireReceive;          //确认收货
    @BindView(R.id.printLoc)
    Button printLoc;        //打印
    @BindView(R.id.numberCounts)
    TextView numberCounts;          //件数

    private Adapter_ReceiveGood_Add adapter;
    private LinearLayoutManager layoutManager;
    private PrintLocPresent printLocPresent;

    @Override
    public boolean isPlaySoundPool() {
        return true;
    }

    @Override
    protected int initContentView() {
        return R.layout.activity_print_loc;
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
        printLocPresent = new PrintLocPresent(this);

        setToolBarTitle("库位补打");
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

    @OnClick({R.id.add, R.id.comfireReceive})
    void onClick(View v) {
        switch (v.getId()) {
            case R.id.add: {//序列号加入
                setAdapterData();
                break;
            }
            case R.id.comfireReceive: {     //确认
                printLocPresent.comfire();
                break;
            }
        }
    }

    private void setAdapterData() {
        requestFocus();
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
            if (item instanceof SerialDetailEntity) {
                if (Utils.getSerialNum(getSerialNumber()).equals(((SerialDetailEntity) item).getSerialNo())) {
                    showMsg("该序列号已存在列表！");
                    playErrorSoundPool();
                    return;
                }
            }
        }
        printLocPresent.getWMSRF_RC_QueryOwnerCodeByWorkNoOrSerialNo();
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
    public List<Object> getAdapterData() {
        return adapter.getData();
    }

    @Override
    public void cleanData() {
        adapter.setNewData(new ArrayList());
        numberCounts.setText("0");
        setViewEnabled(true);
    }

    @Override
    public void setViewEnabled(boolean b) {
        serialNumber.setText("");
        comfireReceive.setEnabled(b);
        serialNumber.setEnabled(b);
        mRecyclerView.setEnabled(b);
        add.setEnabled(b);
        adapter.setRemove(b);
        adapter.notifyDataSetChanged();
    }

    public void addAdapterData(String ownerCode, String ownerName) {
        SerialDetailEntity entity = new SerialDetailEntity();
        entity.setOwnerCode(ownerCode);
        entity.setOwnerName(ownerName);
        entity.setSerialNo(Utils.getSerialNum(getSerialNumber()));//序列号
        entity.setWorkNo(Utils.getWorkCode(getSerialNumber()));//工单号
        entity.setModelNo(Utils.getModelNo(getSerialNumber()));//番号
        entity.setLotNum(Utils.getLotNum(getSerialNumber()));//批次号
        adapter.addData(entity);
        numberCounts.setText("" + adapter.getData().size());
    }
}
