package com.jdkukarf.ui.activity.personal;

import android.annotation.SuppressLint;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;

import com.alibaba.fastjson.JSONObject;
import com.jakewharton.rxbinding2.view.RxView;
import com.jdkukarf.R;
import com.jdkukarf.global.App;
import com.jdkukarf.global.Constants;
import com.jdkukarf.model.api.ApiServer;
import com.jdkukarf.model.base.BaseActivity;
import com.jdkukarf.model.util.Utils;
import com.jdkukarf.model.util.okgohttp.BaseObserver;
import com.jdkukarf.model.util.okgohttp.HttpRequest;
import com.jdkukarf.ui.activity.login.LoginActivity;
import com.jdkukarf.view.IBaseNetView;

import java.util.concurrent.TimeUnit;

import butterknife.BindView;
import io.reactivex.functions.Consumer;

/**
 * Author: Jimmy Zhou
 * Date:   2018/11/12
 * Description:修改密码
 */
public class MyPwdActivity extends BaseActivity implements IBaseNetView {

    @BindView(R.id.txtOldPassword)
    EditText txtOldPassword;
    @BindView(R.id.txtNewPassword)
    EditText txtNewPassword;
    @BindView(R.id.txtPassword)
    EditText txtPassword;
    @BindView(R.id.btnSubmit)
    Button btnSubmit;

    @Override
    protected int initContentView() {
        return R.layout.activity_my_pwd;
    }

    @Override
    protected void initView() {
        setToolBarTitle("修改密码");
    }

    @Override
    protected void initData() {
        App.getInstance().addActivity(this);
    }

    @SuppressLint("CheckResult")
    @Override
    protected void setListener() {
        RxView.clicks(btnSubmit)
                .throttleFirst(1, TimeUnit.SECONDS)
                .subscribe(new Consumer<Object>() {
                    @Override
                    public void accept(Object o) throws Exception {
                        onSubmit();
                    }
                });
    }

    /**
     * 提交处理
     */
    private void onSubmit() {

        String oldpassword = txtOldPassword.getText().toString().trim();
        String newpassword = txtNewPassword.getText().toString().trim();
        String password = txtPassword.getText().toString().trim();

        // 非空检查
        if (TextUtils.isEmpty(oldpassword)) {
            Utils.showLongToast(getApplicationContext(), "请输入旧密码！");
            return;
        }
        if (TextUtils.isEmpty(newpassword)) {
            Utils.showLongToast(getApplicationContext(), "请输入新密码！");
            return;
        }
        if (TextUtils.isEmpty(password)) {
            Utils.showLongToast(getApplicationContext(), "请输入确认新密码！");
            return;
        }
        if (txtNewPassword.length() < 6) {
            Utils.showLongToast(getApplicationContext(), "新密码长度不能少于6位");
            return;
        }
        if (txtPassword.length() < 6) {
            Utils.showLongToast(getApplicationContext(), "确认新密码长度不能少于6位");
            return;
        }
        if (!newpassword.equals(password)) {
            Utils.showLongToast(getApplicationContext(), "两次输入的新密码不一致！");
            return;
        }

        JSONObject jsonObject = new JSONObject();
        jsonObject.put("oldPassword", oldpassword);
        jsonObject.put("password", newpassword);
        jsonObject.put("userid", Utils.getStringValue(this, Constants.USERNAME));
        HttpRequest.postString(ApiServer.wsModifyPasswordNew, jsonObject)
                .subscribe(new BaseObserver<String>(this) {

                    @Override
                    protected void onSucceesBaseBean(String body) {
                    }

                    @Override
                    protected void onSuccees(String result) {
                        Utils.showLongToast(getApplicationContext(), "密码修改成功！");
                        //清掉SP
                        Utils.putStringValue(MyPwdActivity.this, Constants.USER, "");
                        Utils.putStringValue(MyPwdActivity.this, Constants.USERNAME, "");
                        Utils.putBooleanValue(MyPwdActivity.this, Constants.RememberPwd, false);
                        Utils.putStringValue(MyPwdActivity.this, Constants.PASSWORD, "");
                        Utils.putStringValue(MyPwdActivity.this, Constants.HOSTURL, "");
                        Utils.start_Activity(MyPwdActivity.this, LoginActivity.class);
                        finish();
                        App.getInstance().close();
                    }
                });

    }
}
