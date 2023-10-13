package com.jdkukarf.ui.activity.workbench.replenish;

import static java.math.BigDecimal.ROUND_FLOOR;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import androidx.recyclerview.widget.DefaultItemAnimator;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.LinearSnapHelper;
import androidx.recyclerview.widget.RecyclerView;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.jdkukarf.R;
import com.jdkukarf.global.Constants;
import com.jdkukarf.model.base.BaseActivity;
import com.jdkukarf.model.request.SaveTaskRequest;
import com.jdkukarf.model.response.PackageConfigsBean;
import com.jdkukarf.model.response.QueryTaskResponse;
import com.jdkukarf.model.util.CalculateUtils;
import com.jdkukarf.model.util.SPUtils;
import com.jdkukarf.model.util.Utils;
import com.jdkukarf.presenter.StandardRpConfirmPresenter;
import com.jdkukarf.ui.adapter.Adapter_RPInfo_Add;
import com.jdkukarf.view.IStandardRPConfirmView;
import com.jdkukarf.widget.CleanDecimalEditText;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import butterknife.BindView;
import butterknife.OnClick;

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
    @BindView(R.id.comfireReceive)
    Button comfireReceive;

    private Adapter_RPInfo_Add adapterRpInfoAdd;
    private LinearLayoutManager layoutManager;
    private LinearSnapHelper snapHelper;//整个水平滑动
    private int currentPosition = 1;//当前显示的position
    private QueryTaskResponse queryTaskResponse;//获取的补货明细

    private Map<String, QueryTaskResponse.TaskDetailResponseBean> map = new LinkedHashMap<>();
    private StandardRpConfirmPresenter standardRpConfirmPresenter;
    int decimalQuantity;

    @Override
    protected int initContentView() {
        return R.layout.standard_rp_confirm;
    }

    @Override
    public void initView() {

    }

    @Override
    public void initData() {
        setToolBarTitle(getString(R.string.StandardReplenishmentDetails));

        standardRpConfirmPresenter = new StandardRpConfirmPresenter(this);

        decimalQuantity = SPUtils.getSharedIntData(Constants.DECIMAL_QUANTITY, getApplicationContext());

        initAdataper();
        initPageData(true, 0);
    }

    @Override
    protected void setListener() {
        adapterRpInfoAdd.setOnItemChildClickListener((adapter, view, position) -> {
            switch (view.getId()) {
                case R.id.iv_arrow_left:
//                    resetAdapterData(currentPosition - 1);
                    currentPosition -= 1;
                    adapterRpInfoAdd.setCurrentPosition(currentPosition);
                    initPageData(false, 0);
                    break;
                case R.id.iv_arrow_right:
//                    resetAdapterData(currentPosition + 1);
                    currentPosition += 1;
                    adapterRpInfoAdd.setCurrentPosition(currentPosition);
                    initPageData(false, 0);
                    break;
                default:
                    break;
            }
        });


    }

    @OnClick({R.id.comfireReceive})
    void onClick(View v) {
        switch (v.getId()) {
            case R.id.comfireReceive: {// 补货确认
                saveTask();
                break;
            }
        }
    }

    private void saveTask() {
        SaveTaskRequest saveTaskRequest = getSaveTaskRequest();
        if (saveTaskRequest == null) {
            return;
        }
        standardRpConfirmPresenter.saveTask(saveTaskRequest);
    }

    private SaveTaskRequest getSaveTaskRequest() {
        int currentUom = 0;//包装单位当前选中的pos
        String[] values;//包装单位值数组

        List<QueryTaskResponse> adapterRpInfoAddData = JSON.parseArray(JSON.toJSONString(adapterRpInfoAdd.getData()), QueryTaskResponse.class);
        List<QueryTaskResponse.TaskDetailResponseBean> taskDetailResponse = adapterRpInfoAddData.get(0).getTaskDetailResponse();
        QueryTaskResponse.TaskDetailResponseBean taskDetailResponseBean = taskDetailResponse.get(0);
        SaveTaskRequest saveTaskRequest = null;

        View view = snapHelper.findSnapView(layoutManager);

        CleanDecimalEditText cetReplenishGoodNum = view.findViewById(R.id.cet_replenish_good_num);
        EditText cetSourceSinkLocation = view.findViewById(R.id.cet_source_sink_location);
        EditText cetSourceTrackingNo = view.findViewById(R.id.cet_source_tracking_no);
        EditText cetTargetLibrary = view.findViewById(R.id.cet_target_library);
        EditText cetTargetTrackingNo = view.findViewById(R.id.cet_target_tracking_no);
        //计划源跟踪号
        TextView planSourceTrackingNo = view.findViewById(R.id.tv_source_tracking_no);
//        Spinner spinner = view.findViewById(R.id.spinner_packing_unit);
        currentUom = 0;

        Double planEa = taskDetailResponseBean.getQtyRpEa();
        Double tempEa = CalculateUtils.stringToDouble(cetReplenishGoodNum.toString()) * taskDetailResponseBean.getPackageConfigs().get(currentUom).getContainerValue();

        if (TextUtils.isEmpty(cetReplenishGoodNum.getText().toString().trim())) {
            Utils.showLongToast(getApplicationContext(), getString(R.string.EnterReplenishmentQuantity));
            return null;
        } else if (planEa < tempEa) {
            Utils.showLongToast(getApplicationContext(), getString(R.string.ReplenishmentQuantityExceedsPlanQuantity));
            cetReplenishGoodNum.requestFocus();
        }
        // modified by yuxueqing on 2022/11/14
        // 计划源跟踪号为*，则源库位不能为空
        else if (TextUtils.isEmpty(cetSourceSinkLocation.getText().toString().trim()) && "*".equals(planSourceTrackingNo.getText().toString().trim())) {
            Utils.showLongToast(getApplicationContext(), getString(R.string.ScanOrInputSourceLocation3));
            cetSourceSinkLocation.requestFocus();
            return null;
        }
        // modified by yuxueqing on 2022/11/14
        // 计划源跟踪号为*，则源库位不能为空
        else if ("*".equals(planSourceTrackingNo.getText().toString().trim()) && !cetSourceSinkLocation.getText().toString().trim().equals(queryTaskResponse.getTaskDetailResponse().get(0).getFmLoc())) {
            Utils.showLongToast(getApplicationContext(), getString(R.string.SourceLocationMustMatchPlanSourceLocation));
            cetSourceSinkLocation.requestFocus();
            return null;
        } else if (!TextUtils.isEmpty(cetSourceTrackingNo.getText().toString().trim()) && !cetSourceTrackingNo.getText().toString().trim().equals(queryTaskResponse.getTaskDetailResponse().get(0).getFmId())) {
            Utils.showLongToast(getApplicationContext(), getString(R.string.SourceTrackingNumberMustMatchPlanTrackingNumber));
            cetSourceTrackingNo.requestFocus();
            return null;
        } else if (TextUtils.isEmpty(cetTargetLibrary.getText().toString().trim())) {
            Utils.showLongToast(getApplicationContext(), getString(R.string.PleaseScanOrEnterTargetLocation2));
            cetTargetLibrary.requestFocus();
            return null;
        } else if (!cetTargetLibrary.getText().toString().trim().equals(queryTaskResponse.getTaskDetailResponse().get(0).getToLoc())) {
            Utils.showLongToast(getApplicationContext(), getString(R.string.TargetLocationMustMatchPlanTargetLocation));
            cetTargetLibrary.requestFocus();
            return null;
        } else if (!TextUtils.isEmpty(cetTargetTrackingNo.getText().toString().trim()) && !cetTargetTrackingNo.getText().toString().trim().equals(queryTaskResponse.getTaskDetailResponse().get(0).getToId())) {
            Utils.showLongToast(getApplicationContext(), getString(R.string.TargetTrackingNumberMustMatchPlanTrackingNumber));
            cetTargetTrackingNo.requestFocus();
            return null;
        } else {
            saveTaskRequest = JSONObject.toJavaObject(JSONObject.parseObject(JSONObject.toJSON(queryTaskResponse.getTaskDetailResponse().get(0)).toString().trim()), SaveTaskRequest.class);
            saveTaskRequest.setToUom(queryTaskResponse.getTaskDetailResponse().get(0).getPackageConfigs().get(currentUom).getPackageCode());
            saveTaskRequest.setToUomDesc(queryTaskResponse.getTaskDetailResponse().get(0).getPackageConfigs().get(currentUom).getPackageName());
            saveTaskRequest.setUom(queryTaskResponse.getTaskDetailResponse().get(0).getPackageConfigs().get(currentUom).getPackageCode());
            values = judgeNum(cetReplenishGoodNum.getText().toString().trim(), currentUom, queryTaskResponse.getTaskDetailResponse().get(0).getPackageConfigs());
            saveTaskRequest.setToQtyRpUom(Double.parseDouble(values[currentUom]));
            Double valueEA = CalculateUtils.stringToDouble(values[currentUom]) * queryTaskResponse.getTaskDetailResponse().get(0).getPackageConfigs().get(currentUom).getContainerValue();
            saveTaskRequest.setToQtyRpEa(Double.parseDouble(CalculateUtils.keepDecimal(valueEA, decimalQuantity)));
        }
        return saveTaskRequest;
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
        //回到前一个页面
        Bundle bundle = new Bundle();
        bundle.putString(Constants.BROADCAST_CODE, "clean");
        Intent i = new Intent(Constants.BROADCAST_ACTION);
        i.putExtras(bundle);
        sendBroadcast(i);
        Utils.start_Activity(this, StrandardRPActivity.class);
    }

    @Override
    public void initAdataper() {
        adapterRpInfoAdd = new Adapter_RPInfo_Add(this);

        layoutManager = new LinearLayoutManager(this);
        layoutManager.setOrientation(RecyclerView.VERTICAL);

        mRecyclerView.setItemAnimator(new DefaultItemAnimator());
        mRecyclerView.setLayoutManager(layoutManager);
        mRecyclerView.setAdapter(adapterRpInfoAdd);

        snapHelper = new LinearSnapHelper();
        snapHelper.attachToRecyclerView(this.mRecyclerView);
    }

    @Override
    public void initPageData(boolean resetPosition, int addOrSub) {
        String jsonObjectStr = getIntent().getSerializableExtra("inParam").toString();
        if (TextUtils.isEmpty(jsonObjectStr)) {
            toLastPage();
            return;
        }

        if (resetPosition) {
            currentPosition = 1;
            adapterRpInfoAdd.setCurrentPosition(currentPosition);
        }

        if (adapterRpInfoAdd.isMax() && addOrSub != 0) {
            currentPosition += addOrSub;
            if (currentPosition <= 0) {
                currentPosition = 1;
            }
            adapterRpInfoAdd.setCurrentPosition(currentPosition);
        }

        standardRpConfirmPresenter.getRpTasks(jsonObjectStr, currentPosition);
    }

    @Override
    public void initAdataperData(String rpInfoStr) {
//        String rpInfoStr = getIntent().getSerializableExtra("inParam").toString();

        if (TextUtils.isEmpty(rpInfoStr)) {
            showMsg(R.string.FailedToRetrieveReplenishmentInformation);
            toLastPage();
            return;
        }

        queryTaskResponse = JSONObject.toJavaObject(JSONObject.parseObject(JSONObject.toJSON(rpInfoStr).toString().trim()), QueryTaskResponse.class);
        if (null == queryTaskResponse) {
            showMsg(R.string.FailedToRetrieveReplenishmentInformation);
            toLastPage();
            return;
        }

//        map = new LinkedHashMap<>();
//        for (int i = 0; i < queryTaskResponse.getTaskDetailResponse().size(); i++) {
//            map.put("position_" + i, queryTaskResponse.getTaskDetailResponse().get(i));
//        }

        adapterRpInfoAdd.setNewData(new ArrayList<>());
        adapterRpInfoAdd.addData(queryTaskResponse);

        tvNumberFirst.setText(queryTaskResponse.getTotalNumber().toString().trim());
        tvNumberSecond.setText(queryTaskResponse.getCompleteNumber().toString().trim());

        int currentPage = queryTaskResponse.getCurrentPage();
        int totalNumber = queryTaskResponse.getTotalNumber().intValue();
        int completeNumber = queryTaskResponse.getCompleteNumber().intValue();
        // 需要执行的补货任务数
        int needRpNumber = totalNumber - completeNumber;

        // 如果需要needRpNumber==1，则不显示上下页按钮
        if (needRpNumber == 1) {
            adapterRpInfoAdd.setMin(true);
            adapterRpInfoAdd.setMax(true);
            return;
        }
        // 如果 当前页不是第一页，且当前页不是最后一页，则上下页按钮都显示
        else if (currentPage > 1 && currentPage < needRpNumber) {
            adapterRpInfoAdd.setMin(false);
            adapterRpInfoAdd.setMax(false);
            return;
        }
        // 如果 当前页不是第一页，且当前页是最后一页，则显示上页按钮，不显示下页按钮
        else if (currentPage > 1 && currentPage == needRpNumber) {
            adapterRpInfoAdd.setMin(false);
            adapterRpInfoAdd.setMax(true);
            return;
        }
        // 如果 当前页是第一页，且当前页不是最后一页，则显示下页按钮
        else if (currentPage == 1 && currentPage < needRpNumber) {
            adapterRpInfoAdd.setMin(true);
            adapterRpInfoAdd.setMax(false);
            return;
        }
    }

    @Deprecated
    public void resetAdapterData(int position) {
        QueryTaskResponse tmp = queryTaskResponse;

        List<QueryTaskResponse.TaskDetailResponseBean> responseList = new ArrayList<>();
        responseList.add(map.get("position_" + position));

        tmp.setTaskDetailResponse(responseList);

        // 如果不是第一页，则从后台重新获取数据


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

    private String[] judgeNum(String inputValue, int spinnerPos, List<PackageConfigsBean> packageConfigsBeen) {
        String[] values = new String[packageConfigsBeen.size()];
        BigDecimal inputBigDecimal = new BigDecimal(inputValue);
        BigDecimal valueEA = inputBigDecimal.multiply(BigDecimal.valueOf(packageConfigsBeen.get(spinnerPos).getContainerValue()));
        for (int pos = 0; pos < values.length; pos++) {
            values[pos] = "" + CalculateUtils.keepDecimal(Double.parseDouble(valueEA.divide(BigDecimal.valueOf(packageConfigsBeen.get(pos).getContainerValue()), decimalQuantity, ROUND_FLOOR).toString().trim()), decimalQuantity);
        }

        return values;
    }

    @Override
    public Adapter_RPInfo_Add getAdapterRpInfoAdd() {
        return adapterRpInfoAdd;
    }
}
