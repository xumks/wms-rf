package com.jdkukarf.ui.activity.login;

import android.annotation.SuppressLint;
import android.text.TextUtils;
import android.view.View;
import android.view.WindowManager;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.Spinner;

import com.alibaba.fastjson.JSON;
import com.jakewharton.rxbinding2.view.RxView;
import com.jakewharton.rxbinding2.widget.RxTextView;
import com.jdkukarf.R;
import com.jdkukarf.global.App;
import com.jdkukarf.global.Constants;
import com.jdkukarf.model.api.ApiServer;
import com.jdkukarf.model.base.BaseNoToolBarActivity;
import com.jdkukarf.model.entity.DataEntity;
import com.jdkukarf.model.util.AppLanguageUtil;
import com.jdkukarf.model.util.Utils;
import com.jdkukarf.presenter.LoginPresenter;
import com.jdkukarf.ui.activity.home.HomePageActivity;
import com.jdkukarf.view.ILoginView;
import com.tencent.bugly.beta.Beta;

import java.util.concurrent.TimeUnit;

import butterknife.BindView;
import butterknife.OnClick;
import io.reactivex.functions.Consumer;

/**
 * Author: Jimmy Zhou
 * Date:   2018/11/12
 * Description:登陆界面:可实现用户登录和用户注册
 */
public class LoginActivity extends BaseNoToolBarActivity implements ILoginView {

    @BindView(R.id.txtPhone)
    EditText txtPhone;
    @BindView(R.id.txtPassword)
    EditText txtPassword;
    @BindView(R.id.chkRememberPwd)
    CheckBox chkRememberPwd;
    @BindView(R.id.btnLogin)
    Button btnLogin;
    @BindView(R.id.spinner_language)
    Spinner spinnerLanguage;
    private LoginPresenter loginPresenter;

    @Override
    protected void onStart() {
        super.onStart();
        Beta.checkUpgrade(false, true);
    }

    @Override
    protected int initContentView() {
        return R.layout.activity_login;
    }

    @Override
    protected void initView() {
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN,
                WindowManager.LayoutParams.FLAG_FULLSCREEN);
        mSwipeBackLayout.setEnableGesture(false);
    }

    @Override
    protected void initData() {
        if (!Utils.getVersionName(this).equals(Utils.getStringValue(this, Constants.VERSION))) {
            Utils.putStringValue(this, Constants.VERSION, Utils.getVersionName(this));
            Utils.putStringValue(this, Constants.HOSTURL, "");
        }
        App.getInstance().addActivity(this);
        loginPresenter = new LoginPresenter(this);
        txtPhone.setText(Utils.getStringValue(this, Constants.USERNAME));

        chkRememberPwd.setChecked(Utils.getBooleanValue(this, Constants.RememberPwd));
        if (Utils.getBooleanValue(this, Constants.RememberPwd)) {
            txtPassword.setText(Utils.getStringValue(this, Constants.PASSWORD));
        } else {
            txtPassword.setText("");
        }

        if(App.isDebug)
        {
            txtPhone.setText("TESTJD");
            txtPhone.setText("HLGHG");
            txtPhone.setText("HLGJD");
            txtPassword.setText("123456");
        }

        setLanguage(Utils.getIntValue(LoginActivity.this,Constants.LANGUAGE_CODE));
    }

    @SuppressLint("CheckResult")
    @Override
    protected void setListener() {
        RxTextView.textChanges(txtPhone)
                .subscribe(new Consumer<CharSequence>() {
                    @Override
                    public void accept(CharSequence charSequence) throws Exception {
                        if (charSequence.length() == 0) {
                            txtPassword.setText("");
                        }
                    }
                });
        RxView.clicks(btnLogin)
                .throttleFirst(10, TimeUnit.SECONDS)
                .subscribe(new Consumer<Object>() {
                    @Override
                    public void accept(Object o) throws Exception {
                        loginPresenter.onLogin();
                    }
                });

        spinnerLanguage.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (position != Utils.getIntValue(LoginActivity.this,Constants.LANGUAGE_CODE)) {
                    // 设置语言
                    if (position == 0) {
                        Constants.SYSTEM_LANGUAGE = "zh";
                    } else {
                        Constants.SYSTEM_LANGUAGE = "en";
                    }

                    AppLanguageUtil.changeAppLanguage(LoginActivity.this, Constants.getSystemLanguage());
                    recreate();

                    Utils.putIntValue(LoginActivity.this, Constants.LANGUAGE_CODE, getSpinnerLanguagePos());
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {

            }
        });

    }

    @OnClick({R.id.lblServer})
    void onClick(View v) {
        switch (v.getId()) {
            case R.id.lblServer://设置服务器地址
                goToServer();
                break;
        }
    }

    @Override
    public void saveUserPhoneAndPws() {
        Utils.putStringValue(LoginActivity.this, Constants.PHONE, getPhone());
        Utils.putStringValue(LoginActivity.this, Constants.PASSWORD, getPassWord());
        Utils.putBooleanValue(LoginActivity.this, Constants.RememberPwd, getChkRememberPwd());
    }

    @Override
    public String getPhone() {
        return txtPhone.getText().toString().trim();
    }

    @Override
    public String getPassWord() {
        return txtPassword.getText().toString().trim();
    }

    @Override
    public boolean getChkRememberPwd() {
        return chkRememberPwd.isChecked();
    }

    @Override
    public void goToServer() {
        Utils.start_Activity(this, ServerChangeActivity.class);
    }

    @Override
    public void goToHome() {
        Utils.start_Activity(this, HomePageActivity.class);
    }

    @Override
    public void saveUserInfo(final String result) {
        new Thread(new Runnable() {
            @Override
            public void run() {
                DataEntity dataEntity = JSON.parseObject(result, DataEntity.class);
                Constants.REPLACESKU = dataEntity.getReplaceSku();
                Utils.putStringValue(LoginActivity.this, Constants.USER, result);
                Utils.putStringValue(LoginActivity.this, Constants.USERNAME, dataEntity.getUserName());
            }
        }).start();

    }

    @Override
    public void saveHostUrl() {
        if (!TextUtils.isEmpty(Utils.getStringValue(this, Constants.HOSTURL))) {
            ApiServer.HostUrl = Utils.getStringValue(this, Constants.HOSTURL);
        } else {
            if (App.isDebug) {
                //测试环境
                ApiServer.HostUrl = Constants.HostUrlTest;
                Utils.putStringValue(this, Constants.HOSTURL, Constants.HostUrlTest);
            } else {
                //生产环境
                ApiServer.HostUrl = Constants.HostUrlProduction;
                Utils.putStringValue(this, Constants.HOSTURL, Constants.HostUrlProduction);
            }
        }
    }

    public int getSpinnerLanguagePos() {
        return spinnerLanguage.getSelectedItemPosition();
    }

    public void setLanguage(final int languageSpinnerPos) {
        spinnerLanguage.post(new Runnable() {
            @Override
            public void run() {
                // 设置语言
                if (spinnerLanguage.getAdapter().getCount() > languageSpinnerPos) {
                    //将要选择的pos != 已经选择的pos && 下拉选项个数>将要选择的pos(避免异常)
                    spinnerLanguage.setSelection(languageSpinnerPos);
                }
            }
        });
    }
}
