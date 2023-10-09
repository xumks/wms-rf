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
import com.jdkukarf.model.entity.SerialDetailNewEntity;
import com.jdkukarf.model.util.Utils;
import com.jdkukarf.presenter.CompleteMovePresenter;
import com.jdkukarf.ui.adapter.Adapter_CompleteMove_Add;
import com.jdkukarf.view.ICompleteMoveView;
import com.jdkukarf.widget.CleanEditText;

import java.util.List;
import java.util.Map;

import butterknife.BindView;
import butterknife.OnClick;

public class CompleteMoveActivity extends BaseActivity implements ICompleteMoveView {
    //序列号
    @BindView(R.id.serialNumber)
    CleanEditText serialNumber;
    //已扫数据显示区
    @BindView(R.id.recycleView)
    RecyclerView mRecyclerView;
    //件数
    @BindView(R.id.numberCounts)
    TextView numberCounts;
    //确认收货
    @BindView(R.id.comfireReceive)
    Button comfireReceive;
    //序列号添加按钮
    @BindView(R.id.add)
    Button add;

    private CompleteMovePresenter completeMovePresenter;
    private Adapter_CompleteMove_Add adapter;
    private LinearLayoutManager layoutManager;
    private String moveNo = "";

    @Override
    protected int initContentView() {
        return R.layout.complete_order_move;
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

        adapter = new Adapter_CompleteMove_Add(this);
        layoutManager = new LinearLayoutManager(this);
        layoutManager.setOrientation(RecyclerView.VERTICAL);
        mRecyclerView.setItemAnimator(new DefaultItemAnimator());
        mRecyclerView.setLayoutManager(layoutManager);
        mRecyclerView.setAdapter(adapter);

        serialNumber.setText("");
        numberCounts.setText("0");
        moveNo="";
    }

    @Override
    public void initData() {
        setToolBarTitle(getString(R.string.CompleteMovement));

        completeMovePresenter = new CompleteMovePresenter(this);
    }

    @Override
    protected void setListener() {
        serialNumber.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override
            public boolean onEditorAction(TextView textView, int i, KeyEvent keyEvent) {
                if ((i == EditorInfo.IME_ACTION_UNSPECIFIED && (keyEvent != null && keyEvent.getKeyCode() == KeyEvent.KEYCODE_ENTER && keyEvent.getAction() == KeyEvent.ACTION_UP))
                        || i == EditorInfo.IME_ACTION_DONE) {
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
//                showMsg(R.string.TheSerialNumberHasBeenSuccessfullyRemoved);
//                removeAdaptData(position);
                SerialDetailNewEntity data = (SerialDetailNewEntity) adapter.getData().get(position);
                long jobId = data.getJobId();
                completeMovePresenter.removeMoveSerialByPk(jobId, position);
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
                initView();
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
        completeMovePresenter.checkSerialNo();
    }

    @Override
    public void addAdapterData(SerialDetailNewEntity entity) {
        String workCode = Utils.getWorkCode(getSerialNumber());
        String modelNo = Utils.getModelNo(getSerialNumber());
        String lotNum = Utils.getLotNum(getSerialNumber());

        //工单号
        if (!TextUtils.isEmpty(workCode)) {
            entity.setWorkNo(workCode);
        }
        //番号
        if (!TextUtils.isEmpty(modelNo)) {
            entity.setModelNo(modelNo);
        }
        //批次号
        if (!TextUtils.isEmpty(lotNum)) {
            entity.setLotNum(lotNum);
        }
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
    public void setMoveNo(String moveNo) {
        this.moveNo = moveNo;
    }

    @Override
    public String getMoveNo() {
        return this.moveNo;
    }

    @Override
    public List<Object> getAdapterData() {
        return adapter.getData();
    }
}
