package com.jdkukarf.ui.activity.workbench.stock;

import android.text.TextUtils;
import android.view.KeyEvent;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.Button;
import android.widget.TextView;

import com.jdkukarf.R;
import com.jdkukarf.global.App;
import com.jdkukarf.model.base.BaseActivity;
import com.jdkukarf.presenter.ExceptionTaskPresenter;
import com.jdkukarf.presenter.TaskCancelPresenter;
import com.jdkukarf.view.IExceptionTaskView;
import com.jdkukarf.widget.CleanEditText;

import butterknife.BindView;
import butterknife.OnClick;

/**
 * Description:托盘移动
 */
public class ExceptionTaskActivity extends BaseActivity implements IExceptionTaskView {

    @BindView(R.id.et_pallet_code)
    CleanEditText serialNo ; //

    @BindView(R.id.et_bar_code)
    CleanEditText et_trayCode; //

    @BindView(R.id.et_box_code)
    CleanEditText et_locCode; //

    @BindView(R.id.et_task_type)
    CleanEditText et_taskType; //


    @BindView(R.id.et_target_location)
    CleanEditText et_toLocCode; //

    @BindView(R.id.et_target_floor)
    CleanEditText et_toZoneFloor; //

    @BindView(R.id.btn_confirm)
    Button btn_confirm; //上架确认-按钮

    private ExceptionTaskPresenter exceptionTaskPresenter;

    private String areaCode;
    private String locCode;
    private String logisticNo;
    private int returnCode;
    private String returnMessage;
    private int taskLoadSequence;
    private String taskType;
    private String toLocCode;
    private String toZoneCode;
    private String toZoneFloor;
    private String trayCode;
    private String zoneCode;
    private String zoneFloor;

    @Override
    public void setAreaCode(String areaCode) {
        this.areaCode = areaCode;
    }
    @Override
    public String getAreaCode() {
        return areaCode;
    }

    @Override
    public void setLocCode(String locCode) {
        this.locCode = locCode;
        this.et_locCode.setText(locCode);
    }
    @Override
    public String getLocCode() {
        return locCode;
    }

    @Override
    public void setLogisticNo(String logisticNo) {
        this.logisticNo = logisticNo;
    }
    @Override
    public String getLogisticNo() {
        return logisticNo;
    }

    @Override
    public void setReturnCode(int returnCode) {
        this.returnCode = returnCode;
    }
    @Override
    public int getReturnCode() {
        return returnCode;
    }

    @Override
    public void setReturnMessage(String returnMessage) {
        this.returnMessage = returnMessage;
    }
    @Override
    public String getReturnMessage() {
        return returnMessage;
    }

    @Override
    public void setTaskLoadSequence(int taskLoadSequence) {
        this.taskLoadSequence = taskLoadSequence;
    }
    @Override
    public int getTaskLoadSequence() {
        return taskLoadSequence;
    }

    @Override
    public void setTaskType(String taskType) {
        this.taskType = taskType;
        this.et_taskType.setText(taskType);
    }
    @Override
    public String getTaskType() {
        return taskType;
    }

    @Override
    public void setToLocCode(String toLocCode) {
        this.toLocCode = toLocCode;
        et_toLocCode.setText(toLocCode);
    }
    @Override
    public String getToLocCode() {
        return toLocCode;
    }

    @Override
    public void setToZoneCode(String toZoneCode) {
        this.toZoneCode = toZoneCode;
    }
    @Override
    public String getToZoneCode() {
        return toZoneCode;
    }

    @Override
    public void setToZoneFloor(String toZoneFloor) {
        this.toZoneFloor = toZoneFloor;
        this.et_toZoneFloor.setText(toZoneFloor);
    }
    @Override
    public String getToZoneFloor() {
        return toZoneFloor;
    }

    @Override
    public void setTrayCode(String trayCode) {
        this.trayCode = trayCode;
        this.et_trayCode.setText(trayCode);
    }

    @Override
    public String getTrayCode() {
        trayCode = et_trayCode.getText().toString().trim();
        return trayCode;
    }

    @Override
    public void setZoneCode(String zoneCode) {
        this.zoneCode = zoneCode;
    }
    @Override
    public String getZoneCode() {
        return zoneCode;
    }

    @Override
    public void setZoneFloor(String zoneFloor) {
        this.zoneFloor = zoneFloor;
    }
    @Override
    public String getZoneFloor() {
        return zoneFloor;
    }


    @Override
    protected int initContentView() {
        return R.layout.activity_exception_task;
    }

    @Override
    protected void initView() {
        setToolBarTitle(getString(R.string.AGVTransitionZoneException));

        if(App.isDebug)
        {
            serialNo.setText("JDN2108310002177/1");
            et_trayCode.setText("test001");
        }
    }

    @Override
    protected void initData() {
        exceptionTaskPresenter = new ExceptionTaskPresenter(this);
    }

    @Override
    protected void setListener() {
        serialNo.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override
            public boolean onEditorAction(TextView textView, int i, KeyEvent keyEvent) {
                if (i == EditorInfo.IME_ACTION_UNSPECIFIED || i == EditorInfo.IME_ACTION_DONE) {
                    if (TextUtils.isEmpty(getPalletCode())) {
                        showMsg(R.string.ScanCorrectSerialNumber);
                        return false;
                    }
//                    serialNo.requestFocus();
                    exceptionTaskPresenter.getMoveTask(getPalletCode(),getTrayCode());
                }
                return false;
            }
        });

        et_trayCode.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override
            public boolean onEditorAction(TextView textView, int i, KeyEvent keyEvent) {
                if (i == EditorInfo.IME_ACTION_UNSPECIFIED || i == EditorInfo.IME_ACTION_DONE) {
                    if (TextUtils.isEmpty(getTrayCode())) {
                        showMsg(R.string.FaultyTrayCodeIdentification);
                        et_trayCode.requestFocus();
                        return false;
                    }

                    exceptionTaskPresenter.getMoveTask(getPalletCode(),getTrayCode());
                }
                return false;
            }
        });

    }

    @OnClick({R.id.btn_confirm})
    void onClick(View v) {
        switch (v.getId()) {
            case R.id.btn_confirm://确认接口
                exceptionTaskPresenter.moveTask(getPalletCode(), getTrayCode());
                break;
            case R.id.btn_clean://
                serialNo.setText("");
                break;
        }
    }


    @Override
    public String getPalletCode() {
        return serialNo.getText().toString().trim();
    }


    @Override
    public void setPalletCode(String palletCode) {
        this.et_trayCode.setText(palletCode);
    }

    @Override
    public void cleanData() {
        serialNo.setText("");
        et_locCode.setText("");
        et_toZoneFloor.setText("");
        et_toLocCode.setText("");
        et_trayCode.setText("");
        et_taskType.setText("");
    }

    @Override
    public void requestFocus() {
        serialNo.requestFocus();
    }


}
