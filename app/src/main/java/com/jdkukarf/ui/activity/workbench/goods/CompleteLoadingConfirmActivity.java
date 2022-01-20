package com.jdkukarf.ui.activity.workbench.goods;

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
import com.jdkukarf.model.entity.CompleteLoadingEntity;
import com.jdkukarf.model.entity.ItemEntity;
import com.jdkukarf.ui.adapter.Adapter_ReceiveGood_Add;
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

    private Adapter_ReceiveGood_Add adapter;
    private LinearLayoutManager layoutManager;

    private String carNo = "";
    private String moveInWhCode = "";

    @Override
    protected int initContentView() {
        return R.layout.complete_order_loading;
    }

    @Override
    protected void initView() {
        //使序列号启用并聚焦
        requestSerialNumFocus();
        adapter = new Adapter_ReceiveGood_Add(this);
        layoutManager = new LinearLayoutManager(this);
        layoutManager.setOrientation(RecyclerView.VERTICAL);
        mRecyclerView.setItemAnimator(new DefaultItemAnimator());
        mRecyclerView.setLayoutManager(layoutManager);
        mRecyclerView.setAdapter(adapter);
    }

    @Override
    protected void initData() {
        setToolBarTitle("完工装车");

        // 获取上个页面传过来的参数，并提取车牌号和调入仓库等信息
        CompleteLoadingEntity inParam = (CompleteLoadingEntity) getIntent().getSerializableExtra("inParam");
        if (inParam != null) {
            carNo = inParam.getCarNo();
            moveInWhCode = inParam.getMoveInWhCode();
        }
    }

    @Override
    protected void setListener() {
        serialNumber.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override
            public boolean onEditorAction(TextView textView, int i, KeyEvent keyEvent) {
                if ((i == EditorInfo.IME_ACTION_UNSPECIFIED && (keyEvent != null && keyEvent.getKeyCode() == KeyEvent.KEYCODE_ENTER && keyEvent.getAction() == KeyEvent.ACTION_UP))
                        || i == EditorInfo.IME_ACTION_DONE) {
                    // todo 扫描序列号后逻辑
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
                break;
            }
            case R.id.comfireReceive: {//确认
                break;
            }
        }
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
}
