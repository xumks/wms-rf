package com.jdkukarf.ui.activity.workbench.stock;

import android.text.TextUtils;
import android.view.KeyEvent;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.Button;
import android.widget.TextView;

import com.alibaba.fastjson.JSONObject;
import com.jdkukarf.R;
import com.jdkukarf.model.base.BaseActivity;
import com.jdkukarf.model.entity.QueryTrayingResponseEntity;
import com.jdkukarf.model.util.Utils;
import com.jdkukarf.presenter.TaskCancelPresenter;
import com.jdkukarf.view.ITaskCancelView;
import com.jdkukarf.widget.CleanEditText;

import butterknife.BindView;
import butterknife.OnClick;

/**
 * Description:托盘移动
 */
public class TaskCancelActivity extends BaseActivity implements ITaskCancelView {

    @BindView(R.id.et_order_code)
    CleanEditText etOrderCode; //预约单号
    @BindView(R.id.btn_clean)
    Button btn_clean;
    @BindView(R.id.btn_confirm)
    Button btn_confirm; //上架确认-按钮

    private TaskCancelPresenter taskCancelPresenter;

    @Override
    protected int initContentView() {
        return R.layout.activity_task_cancel;
    }

    @Override
    protected void initView() {
        setToolBarTitle(getString(R.string.task_cancel));
    }

    @Override
    protected void initData() {
        taskCancelPresenter = new TaskCancelPresenter(this);
    }

    @Override
    protected void setListener() {
        etOrderCode.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override
            public boolean onEditorAction(TextView textView, int i, KeyEvent keyEvent) {
                if (i == EditorInfo.IME_ACTION_UNSPECIFIED || i == EditorInfo.IME_ACTION_DONE) {
                    if (TextUtils.isEmpty(getPalletCode())) {
                        showMsg(R.string.InvalidBookingNumber);
                        return false;
                    }
                    etOrderCode.requestFocus();
                    taskCancelPresenter.cancelTask("", true, false);
                }
                return false;
            }
        });

    }

    @OnClick({R.id.btn_confirm, R.id.btn_clean})
    void onClick(View v) {
        switch (v.getId()) {
            case R.id.btn_confirm://确认接口
                taskCancelPresenter.cancelTask(getPalletCode(), false, true);
                break;
            case R.id.btn_clean://
                etOrderCode.setText("");
                break;
        }
    }


    @Override
    public String getPalletCode() {
        return etOrderCode.getText().toString().trim();
    }


    @Override
    public void setPalletCode(String palletCode) {
        this.etOrderCode.setText(palletCode);
    }

    @Override
    public void cleanData() {
        etOrderCode.setText("");
    }

    @Override
    public void requestFocus() {
        etOrderCode.requestFocus();
    }


}
