package com.jdkukarf.ui.activity.workbench.picking;

import android.annotation.SuppressLint;
import android.text.TextUtils;
import android.view.KeyEvent;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.Button;
import android.widget.TextView;

import com.alibaba.fastjson.JSON;
import com.bigkoo.pickerview.builder.TimePickerBuilder;
import com.bigkoo.pickerview.listener.OnTimeSelectListener;
import com.bigkoo.pickerview.view.TimePickerView;
import com.jakewharton.rxbinding2.view.RxView;
import com.jdkukarf.R;
import com.jdkukarf.model.base.BaseActivity;
import com.jdkukarf.model.entity.LoadingRecordEntity;
import com.jdkukarf.model.util.Utils;
import com.jdkukarf.presenter.LoadingRecordPresenter;
import com.jdkukarf.view.ILoadingRecordView;
import com.jdkukarf.widget.CleanEditText;

import java.util.Date;
import java.util.concurrent.TimeUnit;

import butterknife.BindView;
import butterknife.OnClick;
import io.reactivex.functions.Consumer;

/**
 * Author: Jimmy Zhou
 * Date:   2019/11/01
 * Description:装车记录
 */
public class LoadingRecordActivity extends BaseActivity implements ILoadingRecordView {

    @BindView(R.id.ed_reservationNo)
    CleanEditText ed_reservationNo;
    @BindView(R.id.tv_carNo)
    TextView tv_carNo;
    @BindView(R.id.tv_startTime)
    TextView tv_startTime;
    @BindView(R.id.tv_completionTime)
    TextView tv_completionTime;
    @BindView(R.id.btn_loadingFinished)
    Button btn_loadingFinished;

    private LoadingRecordPresenter loadingRecordPresenter;
    private LoadingRecordEntity loadingRecord;

    @Override
    protected int initContentView() {
        return R.layout.activity_loading_record;
    }

    @Override
    protected void initView() {
        setToolBarTitle(getString(R.string.LoadingRecord));
    }

    @Override
    protected void initData() {
        loadingRecordPresenter = new LoadingRecordPresenter(this);
    }

    @SuppressLint("CheckResult")
    @Override
    protected void setListener() {
        //预约单号
        ed_reservationNo.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override
            public boolean onEditorAction(TextView textView, int i, KeyEvent keyEvent) {
                if (i == EditorInfo.IME_ACTION_UNSPECIFIED || i == EditorInfo.IME_ACTION_DONE) {
                    requestFocus();
                    loadingRecordPresenter.getRfScanAppointNo();
                }
                return false;
            }
        });
        RxView.clicks(btn_loadingFinished)
                .throttleFirst(1, TimeUnit.SECONDS)
                .subscribe(new Consumer<Object>() {
                    @Override
                    public void accept(Object o) throws Exception {
                        loadingRecordPresenter.getRFLoadConfirm();
                    }
                });
    }

    @OnClick({R.id.tv_startTime, R.id.tv_completionTime})
    void onClick(View v) {
        switch (v.getId()) {
            case R.id.tv_startTime://开始时间
//                showTimePicker(tv_startTime);
                break;
            case R.id.tv_completionTime://结束时间
//                showTimePicker(tv_completionTime);
                break;
        }
    }

    public void showTimePicker(final TextView tv) {
        TimePickerView pvTime = new TimePickerBuilder(this, new OnTimeSelectListener() {
            @Override
            public void onTimeSelect(Date date, View v) {//选中事件回调
                tv.setText(Utils.getTime(date));
            }
        }).setType(new boolean[]{true, true, true, true, true, true})//分别对应年月日时分秒，默认全部显示
//                        .setLabel("","","","","","")
                .build();
        //注：根据需求来决定是否使用该方法（一般是精确到秒的情况），此项可以在弹出选择器的时候重新设置当前时间，
        // 避免在初始化之后由于时间已经设定，导致选中时间与当前时间不匹配的问题。
        // pvTime.setDate(Calendar.getInstance());
        pvTime.show();
    }

    public void requestFocus() {
        ed_reservationNo.postDelayed(new Runnable() {
            @Override
            public void run() {
                ed_reservationNo.clearFocus();
                ed_reservationNo.requestFocus();
            }
        }, 200);
    }

    @Override
    public String getAppointNo() {
        return ed_reservationNo.getText().toString().trim();
    }

    @Override
    public String getFlag() {
        if (loadingRecord != null) {
            return loadingRecord.getFlag();
        } else {
            return "";
        }
    }

    @Override
    public String getFmLdTime() {
        return tv_startTime.getText().toString().trim();
    }

    @Override
    public String getToLdTime() {
        if (TextUtils.isEmpty(tv_completionTime.getText().toString().trim()) ||
                getString(R.string.PleaseSelectCompletionTime).equals(tv_completionTime.getText().toString().trim())) {
            return Utils.getNetTimeYMDHMS();
        } else {
            return tv_completionTime.getText().toString().trim();
        }
    }

    @Override
    public void setViewData(String body) {
        loadingRecord = JSON.parseObject(body, LoadingRecordEntity.class);
        if (!TextUtils.isEmpty(loadingRecord.getVehicleNo())) {
            tv_carNo.setText(loadingRecord.getVehicleNo());
            //标识：1  开始装车 ,2 装车中 ,3 装车完成
            if ("1".equals(loadingRecord.getFlag())) {
                tv_startTime.setText(Utils.getNetTimeYMDHMS());
                tv_completionTime.setText(getString(R.string.PleaseSelectCompletionTime));
                btn_loadingFinished.setEnabled(true);
            } else if ("2".equals(loadingRecord.getFlag())) {
                tv_startTime.setText(loadingRecord.getFmLdTime());
                tv_completionTime.setText(getString(R.string.PleaseSelectCompletionTime));
                btn_loadingFinished.setEnabled(true);
            } else {
                tv_startTime.setText(loadingRecord.getFmLdTime());
                tv_completionTime.setText(loadingRecord.getToLdTime());
                btn_loadingFinished.setEnabled(false);
            }
        } else {
            showMsg(R.string.NoLicensePlateInformationAvailable);
            btn_loadingFinished.setEnabled(false);
        }

    }

    @Override
    public void cleanView() {
        ed_reservationNo.setText("");
        tv_carNo.setText("");
        tv_startTime.setText(R.string.SelectStartTime);
        tv_completionTime.setText(getString(R.string.PleaseSelectCompletionTime));
        btn_loadingFinished.setEnabled(false);
        requestFocus();
    }
}
