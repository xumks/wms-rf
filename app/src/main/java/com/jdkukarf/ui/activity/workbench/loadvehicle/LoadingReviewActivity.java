package com.jdkukarf.ui.activity.workbench.loadvehicle;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.view.KeyEvent;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.Button;
import android.widget.TextView;

import com.jdkukarf.R;
import com.jdkukarf.model.base.BaseActivity;
import com.jdkukarf.presenter.LoadingReviewPresenter;
import com.jdkukarf.view.ILoadingReviewView;
import com.jdkukarf.widget.CleanEditText;

import butterknife.BindView;
import butterknife.OnClick;

/**
 * Description:装车复核
 */
public class LoadingReviewActivity extends BaseActivity implements ILoadingReviewView {

    @BindView(R.id.tv_loadingNo)
    CleanEditText loadingNo;//装载号
    @BindView(R.id.et_serial_no)
    CleanEditText serialNo;//序列号
    @BindView(R.id.btn_query)
    Button btn_query;//按钮

    private LoadingReviewPresenter presenter;


    @Override
    protected int initContentView() {
        return R.layout.activity_loading_review;
    }

    @Override
    protected void initView() {
        setToolBarTitle(getResources().getString(R.string.loading_review));
    }

    @Override
    protected void initData() {
        presenter = new LoadingReviewPresenter(this);
    }

    @Override
    protected void setListener() {
        serialNo.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override
            public boolean onEditorAction(TextView v, int actionId, KeyEvent event) {
                if (actionId == EditorInfo.IME_ACTION_UNSPECIFIED || actionId == EditorInfo.IME_ACTION_DONE) {
                    presenter.queryBySerialNo(getSerialNo(), getLoadingNo());
                }
                return false;
            }
        });
        loadingNo.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override
            public boolean onEditorAction(TextView v, int actionId, KeyEvent event) {
                if (actionId == EditorInfo.IME_ACTION_UNSPECIFIED || actionId == EditorInfo.IME_ACTION_DONE) {
                    serialNo.requestFocus();
                }
                return false;
            }
        });
    }

    @OnClick({R.id.btn_query})
    void onClick(View v) {
        switch (v.getId()) {
            case R.id.btn_query://查询
                presenter.queryBySerialNo(getSerialNo(), getLoadingNo());
                break;
        }
    }
    @Override
    public String getSerialNo() {
        return null == serialNo ? "" : serialNo.getText().toString().trim();
    }
    @Override
    public String getLoadingNo() {
        return null == loadingNo ? "" : loadingNo.getText().toString().trim();
    }

    @Override
    public void playFailSound() {
        this.playErrorSoundPool();
    }

    @Override
    public void playSuccessSound() {
        this.playSuccessfulSoundPool();
    }

    @Override
    public void failConfirm(String msg) {
        playFailSound();
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("提示");
        builder.setMessage(msg + ",是否继续扫描?");
        builder.setCancelable(false);

//        builder.setNegativeButton("否", new DialogInterface.OnClickListener() {
//            @Override
//            public void onClick(DialogInterface dialog, int which) {
//                dialog.dismiss();
//            }
//        });
        builder.setPositiveButton("是", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                dialog.dismiss();
            }
        });
        builder.create().show();
    }

    @Override
    public boolean isPlaySoundPool() {
        return true;
    }

    @Override
    public void loadNoRequestFocus() {
        loadingNo.requestFocus();
    }
}
