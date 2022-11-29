package com.jdkukarf.model.base;

import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.view.Window;

import com.jdkukarf.R;
import com.jdkukarf.global.Constants;
import com.jdkukarf.model.util.Utils;
import com.jdkukarf.model.util.okgohttp.NetUtils;
import com.jdkukarf.ui.activity.login.LoginActivity;
import com.jdkukarf.view.IBaseNetView;
import com.jdkukarf.view.interfaces.AlertDialogListener;
import com.jdkukarf.widget.ProgressDialogHandler;

import androidx.annotation.Nullable;
import butterknife.ButterKnife;
import butterknife.Unbinder;

/**
 * Author: Jimmy Zhou
 * Date:   2018/11/12
 * Description:
 */
public abstract class BaseNoToolBarActivity extends BaseSwipeBackActivity implements IBaseNetView, AlertDialogListener {

    private ProgressDialogHandler progressDialogHandler;
    Unbinder unbinder;

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (unbinder != null) {
            unbinder.unbind();
        }
    }

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        supportRequestWindowFeature(Window.FEATURE_NO_TITLE);
        super.onCreate(savedInstanceState);
        setContentView(initContentView());
        unbinder = ButterKnife.bind(this);
        initView();
        initData();
        setListener();
    }

    protected abstract int initContentView();

    protected abstract void initView();

    protected abstract void initData();

    protected abstract void setListener();

    @Override
    public void showProgress() {
        if (progressDialogHandler == null) {
            progressDialogHandler = new ProgressDialogHandler(this);
        }
        progressDialogHandler.showProgressDialog();
    }

    @Override
    public void hideProgress() {
        if (progressDialogHandler != null) {
            progressDialogHandler.dismissProgressDialog();
        }
    }

    @Override
    public void showMsg(String msg) {
        Utils.showLongToast(getApplicationContext(), msg);
    }

    @Override
    public void showMsgCode(int msg) {
        Utils.showLongToast(getApplicationContext(), msg);
    }

    @Override
    public String getHostUrl() {
        return Utils.getStringValue(this, Constants.HOSTURL);
    }

    @Override
    public boolean getIsNet() {
        return NetUtils.isNetConnected(this);
    }

    @Override
    public void toLogin(String msg){
        Utils utils = new Utils();
        utils.setDialogListener(this);
        Utils.showAlertDialog(this, "提示", msg, "确认", "", R.id.btn_confirmSerial);
    }

    @Override
    public void comfire(int id, DialogInterface dialog) {
        Intent intent = new Intent(this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        this.startActivity(intent);
        dialog.dismiss();
    }

    @Override
    public void cancle(int id, DialogInterface dialog) {
        dialog.dismiss();
    }

    @Override
    public void toZSK(String code ,String message ,String pageId ) {

    }
}
