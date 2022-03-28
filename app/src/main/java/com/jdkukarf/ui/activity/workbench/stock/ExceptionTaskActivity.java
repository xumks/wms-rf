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
    CleanEditText trayCode; //

    @BindView(R.id.et_box_code)
    CleanEditText locCode; //

    @BindView(R.id.et_task_type)
    CleanEditText taskType; //


    @BindView(R.id.et_target_location)
    CleanEditText toLocCode; //

    @BindView(R.id.et_target_floor)
    CleanEditText toZoneFloor; //

    @BindView(R.id.btn_confirm)
    Button btn_confirm; //上架确认-按钮

    private ExceptionTaskPresenter exceptionTaskPresenter;

    @Override
    protected int initContentView() {
        return R.layout.activity_exception_task;
    }

    @Override
    protected void initView() {
        setToolBarTitle("AGV过度区异常件");

        if(App.isDebug)
        {
            serialNo.setText("TESTJD");
            trayCode.setText("test001");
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
                        showMsg("您扫描的预约单号有误！");
                        return false;
                    }
                    serialNo.requestFocus();
                }
                return false;
            }
        });

        trayCode.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override
            public boolean onEditorAction(TextView textView, int i, KeyEvent keyEvent) {
                if (i == EditorInfo.IME_ACTION_UNSPECIFIED || i == EditorInfo.IME_ACTION_DONE) {
                    if (TextUtils.isEmpty(getPalletCode())) {
                        showMsg("您扫描的托盘码有误！");
                        trayCode.requestFocus();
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
                exceptionTaskPresenter.cancelTask(getPalletCode(), false, true);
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
    public String getTrayCode() {
        return trayCode.getText().toString().trim();
    }


    @Override
    public void setPalletCode(String palletCode) {
        this.serialNo.setText(palletCode);
    }

    @Override
    public void setTrayCode(String trayCode) {
        this.trayCode.setText(trayCode);
    }

    @Override
    public void cleanData() {
        serialNo.setText("");
    }

    @Override
    public void requestFocus() {
        serialNo.requestFocus();
    }


}
