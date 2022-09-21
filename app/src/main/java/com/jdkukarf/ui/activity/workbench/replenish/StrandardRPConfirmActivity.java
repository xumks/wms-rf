package com.jdkukarf.ui.activity.workbench.replenish;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.view.ViewParent;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.recyclerview.widget.DefaultItemAnimator;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.LinearSnapHelper;
import androidx.recyclerview.widget.RecyclerView;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.jdkukarf.R;
import com.jdkukarf.global.Constants;
import com.jdkukarf.model.base.BaseActivity;
import com.jdkukarf.model.entity.SerialDetailNewEntity;
import com.jdkukarf.model.response.QueryTaskResponse;
import com.jdkukarf.model.util.Utils;
import com.jdkukarf.ui.adapter.Adapter_RPInfo_Add;
import com.jdkukarf.view.IStandardRPConfirmView;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import butterknife.BindView;

/**
 * 标准补货-详情
 * created by jonny on 2022-09-20
 */
public class StrandardRPConfirmActivity extends BaseActivity implements IStandardRPConfirmView {
    @BindView(R.id.tv_number_first)
    TextView tvNumberFirst;
    @BindView(R.id.tv_number_second)
    TextView tvNumberSecond;
    @BindView(R.id.recyclerview)
    RecyclerView mRecyclerView;

    private Adapter_RPInfo_Add adapterRpInfoAdd;
    private LinearLayoutManager layoutManager;
    private LinearSnapHelper snapHelper;//整个水平滑动
    private int currentPosition = 0;//当前显示的position
    private QueryTaskResponse queryTaskResponse;

    private Map<String, QueryTaskResponse.TaskDetailResponseBean> map = new LinkedHashMap<>();

    @Override
    protected int initContentView() {
        return R.layout.standard_rp_confirm;
    }

    @Override
    public void initView() {
        initAdataper();
        initAdataperData();
    }

    @Override
    public void initData() {
        setToolBarTitle("标准补货-详情");
    }

    @Override
    protected void setListener() {
        adapterRpInfoAdd.setOnItemChildClickListener((adapter, view, position) -> {
            switch (view.getId()) {
                case R.id.iv_arrow_left:
                    resetAdapterData(currentPosition - 1);
                    currentPosition -= 1;
                    break;
                case R.id.iv_arrow_right:
                    resetAdapterData(currentPosition + 1);
                    currentPosition += 1;
                    break;
                default:
                    break;
            }
        });

    }

    @Override
    public boolean isPlaySoundPool() {
        return true;
    }

    /**
     * 回到标准补货界面
     */
    @Override
    public void toLastPage() {
        initView();
        //回到调拨装车确认前页面
        Bundle bundle = new Bundle();
        bundle.putString(Constants.BROADCAST_CODE, "clean");
        Intent i = new Intent(Constants.BROADCAST_ACTION);
        i.putExtras(bundle);
        sendBroadcast(i);
        Utils.start_Activity(this, StrandardRPActivity.class);
    }

    private void initAdataper() {
        adapterRpInfoAdd = new Adapter_RPInfo_Add(this);

        layoutManager = new LinearLayoutManager(this);
        layoutManager.setOrientation(RecyclerView.VERTICAL);

        mRecyclerView.setItemAnimator(new DefaultItemAnimator());
        mRecyclerView.setLayoutManager(layoutManager);
        mRecyclerView.setAdapter(adapterRpInfoAdd);

        snapHelper = new LinearSnapHelper();
        snapHelper.attachToRecyclerView(this.mRecyclerView);
    }

    private void initAdataperData() {
        String rpInfoStr = getIntent().getSerializableExtra("inParam").toString();
        if (TextUtils.isEmpty(rpInfoStr)) {
            showMsg("未获取到补货信息！");
            return;
        }

        queryTaskResponse = JSONObject.toJavaObject(JSONObject.parseObject(JSONObject.toJSON(rpInfoStr).toString().trim()), QueryTaskResponse.class);


        for (int i = 0; i < queryTaskResponse.getTaskDetailResponse().size(); i++) {
            map.put("position_" + i, queryTaskResponse.getTaskDetailResponse().get(i));
        }

        tvNumberFirst.setText(queryTaskResponse.getTotalNumber().toString().trim());
        tvNumberSecond.setText(queryTaskResponse.getCompleteNumber().toString().trim());

        this.resetAdapterData(0);
    }

    public void resetAdapterData(int position) {
        QueryTaskResponse tmp = queryTaskResponse;

        List<QueryTaskResponse.TaskDetailResponseBean> responseList = new ArrayList<>();
        responseList.add(map.get("position_" + position));

        tmp.setTaskDetailResponse(responseList);
        adapterRpInfoAdd.setNewData(new ArrayList<>());
        adapterRpInfoAdd.addData(tmp);

        adapterRpInfoAdd.setMin(false);
        adapterRpInfoAdd.setMax(false);

        if (map.size() == 1) {
            adapterRpInfoAdd.setMin(true);
            adapterRpInfoAdd.setMax(true);
            return;
        }

        if (0 < position && position < (map.size() - 1)) {
            adapterRpInfoAdd.setMin(false);
            adapterRpInfoAdd.setMax(false);
            return;
        }

        if (position == map.size() - 1) {
            adapterRpInfoAdd.setMin(false);
            adapterRpInfoAdd.setMax(true);
            return;
        }

        if (position == 0) {
            adapterRpInfoAdd.setMin(true);
            adapterRpInfoAdd.setMax(false);
            return;
        }
    }

    /**
     * 获取当前显示的position
     */
    private void getPosition() {
        View view = snapHelper.findSnapView(layoutManager);
        TextView tvPageNumber = view.findViewById(R.id.tv_page_number);
        String pageNumber = tvPageNumber.getText().toString().trim();
        currentPosition = Integer.parseInt(pageNumber.substring(0, pageNumber.indexOf("/"))) - 1;
    }
}
