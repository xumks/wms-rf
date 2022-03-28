package com.jdkukarf.ui.activity.workbench.stock;

import android.text.TextUtils;
import android.view.KeyEvent;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.Button;
import android.widget.TextView;

import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.alibaba.fastjson.JSON;
import com.jdkukarf.R;
import com.jdkukarf.model.base.BaseActivity;
import com.jdkukarf.model.entity.AdvAsndetailsEntity;
import com.jdkukarf.model.util.Utils;
import com.jdkukarf.presenter.PutGoodsGoPresenter;
import com.jdkukarf.presenter.PutGoodsTaskPresenter;
import com.jdkukarf.ui.adapter.Adapter_GoodsSelectListItem;
import com.jdkukarf.ui.adapter.Adapter_GoodsSelectTaskListItem;
import com.jdkukarf.view.IPutGoodsTaskView;
import com.jdkukarf.view.ITaskCancelView;
import com.jdkukarf.widget.CleanEditText;

import java.util.List;

import butterknife.BindView;
import butterknife.OnClick;

/**
 * Description:托盘移动
 */
public class PutGoodsTaskActivity extends BaseActivity implements IPutGoodsTaskView {

    @BindView(R.id.tv_orderNo)
    TextView tv_orderNo; //

    @BindView(R.id.tv_car_no)
    TextView tv_car_no; //

    @BindView(R.id.tv_loading_port)
    TextView tvLoadingPort; //

    @BindView(R.id.tv_leftTorrCnt)
    TextView tv_leftTorrCnt; //

    @BindView(R.id.tv_selectGoodsCnt)
    TextView tv_selectGoodsCnt; //


    @BindView(R.id.btn_confirm)
    Button btn_confirm; //上架确认-按钮
    @BindView(R.id.tv_hint)
    TextView tv_hint;
    @BindView(R.id.recyclerview)
    RecyclerView mRecyclerView;


    private PutGoodsTaskPresenter putGoodsTaskPresenter;
    private Adapter_GoodsSelectTaskListItem adapter;
    private String palletCode;
    private String loadPort ;
    private String loadPortName;

    @Override
    protected int initContentView() {
        return R.layout.activity_put_goods_task;
    }

    @Override
    protected void initView() {
        setToolBarTitle("装车任务");

        palletCode = getIntent().getStringExtra("palletCode");
        loadPort = getIntent().getStringExtra("loadPort");
        loadPortName = getIntent().getStringExtra("loadPortName");

        tv_orderNo.setText(palletCode);
        tvLoadingPort.setText(loadPortName);

        adapter = new Adapter_GoodsSelectTaskListItem(R.layout.item_blind_select, this);

        mRecyclerView.setAdapter(adapter);
        mRecyclerView.setLayoutManager(new GridLayoutManager(this, 1));
    }

    @Override
    protected void initData() {
        putGoodsTaskPresenter = new PutGoodsTaskPresenter(this);
        putGoodsTaskPresenter.loadData();
        List<AdvAsndetailsEntity> advAsndetails = JSON.parseArray(
                getIntent().getStringExtra("item"), AdvAsndetailsEntity.class);

        if (advAsndetails ==null || advAsndetails.size() == 0) {
            mRecyclerView.setVisibility(View.GONE);
            tv_hint.setVisibility(View.VISIBLE);
            tv_hint.setText("暂无箱号数据");
        } else {
            adapter.addData(advAsndetails);
        }
    }

    @Override
    protected void setListener() {
//        etOrderCode.setOnEditorActionListener(new TextView.OnEditorActionListener() {
//            @Override
//            public boolean onEditorAction(TextView textView, int i, KeyEvent keyEvent) {
//                if (i == EditorInfo.IME_ACTION_UNSPECIFIED || i == EditorInfo.IME_ACTION_DONE) {
//                    if (TextUtils.isEmpty(getPalletCode())) {
//                        showMsg("您扫描的预约单号有误！");
//                        return false;
//                    }
//                    putGoodsTaskPresenter.cancelTask("", true, false);
//                }
//                return false;
//            }
//        });

    }

    @OnClick({R.id.btn_confirm })
    void onClick(View v) {
        switch (v.getId()) {
            case R.id.btn_confirm://确认接口
//                putGoodsTaskPresenter.cancelTask(getPalletCode(), false, true);
                break;
        }
    }


    @Override
    public String getPalletCode() {
        return palletCode;
    }
}
