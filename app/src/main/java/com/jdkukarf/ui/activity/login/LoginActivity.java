package com.jdkukarf.ui.activity.login;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.AlertDialog;
import android.app.ProgressDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.provider.Settings;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.view.WindowManager;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.RequiresApi;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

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
import com.jdkukarf.model.util.updateUtil.UpdateService;
import com.jdkukarf.presenter.LoginPresenter;
import com.jdkukarf.ui.activity.home.HomePageActivity;
import com.jdkukarf.view.ILoginView;
import com.tencent.bugly.beta.Beta;

import org.json.JSONException;

import java.text.ParseException;
import java.util.Date;
import java.util.Objects;
import java.util.concurrent.TimeUnit;

import butterknife.BindView;
import butterknife.OnClick;
import cn.pedant.SweetAlert.SweetAlertDialog;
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
    public static ProgressDialog progressdialog; //自动更新下载进度条

    String[] permissions = {Manifest.permission.READ_EXTERNAL_STORAGE, Manifest.permission.WRITE_EXTERNAL_STORAGE};
    private int REQUEST_PERMISSION_CODE = 1000;
    private AlertDialog alertDialog;

    private static boolean langFlag = false;

    @Override
    protected void onStart() {
        super.onStart();
        Beta.checkUpgrade(false, true);
        requestPermission();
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

        setLanguage(Utils.getIntValue(LoginActivity.this, Constants.LANGUAGE_CODE));
//        checkVersion();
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
                        loginPresenter.checkVersion();
//                        loginPresenter.onLogin();
                    }
                });

        spinnerLanguage.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (position != Utils.getIntValue(LoginActivity.this, Constants.LANGUAGE_CODE)) {
                    // 设置语言
                    if (position == 0) {
                        Constants.SYSTEM_LANGUAGE = "zh";
                    } else if (position == 1) {
                        Constants.SYSTEM_LANGUAGE = "en";
                    } else if (position == 2) {
                        Constants.SYSTEM_LANGUAGE = "vi";
                    } else if (position == 3) {
                        Constants.SYSTEM_LANGUAGE = "es";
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

                    if (!langFlag) {
                        // 设置语言
                        if (languageSpinnerPos == 0) {
                            Constants.SYSTEM_LANGUAGE = "zh";
                        } else if (languageSpinnerPos == 1) {
                            Constants.SYSTEM_LANGUAGE = "en";
                        } else if (languageSpinnerPos == 2) {
                            Constants.SYSTEM_LANGUAGE = "vi";
                        }

                        AppLanguageUtil.changeAppLanguage(LoginActivity.this, Constants.getSystemLanguage());
                        recreate();

                        Utils.putIntValue(LoginActivity.this, Constants.LANGUAGE_CODE, getSpinnerLanguagePos());
                        langFlag = true;
                    }
                }
            }
        });
    }

//    public void checkVersion() {
//        loginPresenter.checkVersion();
//    }

    public void apkDownload(String data) {
        int loc_Code = Utils.getVersionCode(this);
        String versionName = Utils.getVersionName(this);
        String projectCode = getFirstPartBeforeDash(versionName);

        Log.e("getVersionCode", Utils.getVersionCode(this) + "");
        Log.e("getVersionName", Utils.getVersionName(this) + "");
        try {
            org.json.JSONObject json = new org.json.JSONObject(data);
            //线上版本
            String online_ver = json.get("version").toString();
            String online_project_code = json.get("project_code").toString();
            String must = "0";
            try {
                must = json.get("must").toString();
            } catch (JSONException e) {
                Log.e("是否强制更新", "未配置");
                must = null;
            }

            String startDataTimeStr = "";
            try {
                startDataTimeStr = json.get("start_dateTime").toString();
            } catch (JSONException e) {
                Log.e("更新启动时间", "格式不正确或未配置");
                startDataTimeStr = "2022-10-15 23:59:59";
            }

            // 服务器指定更新时间>当前时间，则不更新,配置的格式不正确，则立马生效
            Date startDataTime;
            try {
                startDataTime = Utils.stringToDate(startDataTimeStr, "yyyy-MM-dd HH:mm:ss");
            } catch (ParseException e) {
                e.printStackTrace();
                startDataTime = new Date();
            }

            Date nowDateTime = new Date();
            boolean after = startDataTime.after(nowDateTime);
            if (after) {
                return;
            }

            String[] splitVersion_online = new String[0];
            if (online_ver.contains("-")) {
                splitVersion_online = online_ver.split("-");
            }
            if (splitVersion_online.length < 2) {
                Toast.makeText(this, getString(R.string.VersionErrorContactITDepartment), Toast.LENGTH_SHORT).show();
                return;
            }
            int online_code = Integer.parseInt(splitVersion_online[1]);

            Log.e("Version 当前", loc_Code + "-- 线上" + online_code);
            if (loc_Code >= online_code && Objects.equals(projectCode, online_project_code)) {
//                Toasty.success(context, "已是最新版本").show();
                return ;
            } else {
                String finalMust = must;
                new SweetAlertDialog(this, SweetAlertDialog.NORMAL_TYPE)
                        .setTitleText(getString(R.string.DetectedNewVersionPleaseUpdate))
                        .setCancelText(getString(R.string.cancel))
                        .setConfirmText(getString(R.string.UpdateNow))
                        .showCancelButton(true)
                        .setConfirmClickListener(new SweetAlertDialog.OnSweetClickListener() {
                            @Override
                            public void onClick(final SweetAlertDialog sDialog) {
                                boolean haveInstallPermission;
                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) { //版本
                                    //先判断是否有安装未知来源应用的权限
                                    haveInstallPermission = getPackageManager().canRequestPackageInstalls();
                                    if (!haveInstallPermission) {
                                        //弹框提示用户手动打开
                                        sDialog.dismiss();
                                        toInstallPermissionSettingIntent();
                                        return;
                                    } else {
                                        sDialog.dismiss();
                                        startService();
                                    }
                                } else {
                                    sDialog.dismiss();
                                    startService();
                                }
                            }
                        })
                        .setCancelClickListener(new SweetAlertDialog.OnSweetClickListener() {
                            @Override
                            public void onClick(SweetAlertDialog sDialog) {
                                if ("1".equals(finalMust)) {
                                    finish();
                                }
                                sDialog.dismiss();
                            }
                        })
                        .show();
            }
        } catch (JSONException e) {
            e.printStackTrace();
        }
    }


    private void startService() {
        Intent intent = new Intent(LoginActivity.this, UpdateService.class);
        intent.putExtra("apkUrl", ApiServer.AutoUpdateUrl);
        startService(intent);
        Toast.makeText(this, getString(R.string.DownloadingInstallationPleaseWait), Toast.LENGTH_SHORT).show();

        progressdialog = new ProgressDialog(this);
        progressdialog.setTitle(getString(R.string.DownloadNewVersion));
        progressdialog.setProgressStyle(ProgressDialog.STYLE_HORIZONTAL);
        progressdialog.setProgress(0);
        progressdialog.setCancelable(false); //设置返回键 失效
        progressdialog.show();
    }

    /**
     * 开启安装未知来源权限
     */
    @RequiresApi(api = Build.VERSION_CODES.O)
    private void toInstallPermissionSettingIntent() {
        Uri packageURI = Uri.parse("package:" + getPackageName());
        Intent intent = new Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES, packageURI);
        startActivityForResult(intent, 0);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode == RESULT_OK && requestCode == 0) {
            startService();
        }
    }

    private void requestPermission() {
        if (Build.VERSION.SDK_INT >= 23) {
            if (ContextCompat.checkSelfPermission(LoginActivity.this,
                    permissions[0])
                    == PackageManager.PERMISSION_GRANTED) {
                //授予权限
                Log.i("requestPermission:", "用户之前已经授予了权限！");
            } else {
                //未获得权限
                Log.i("requestPermission:", "未获得权限，现在申请！");
                requestPermissions(permissions
                        , REQUEST_PERMISSION_CODE);
            }
        }

    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == REQUEST_PERMISSION_CODE) {
            if (grantResults.length > 0
                    && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                Log.i("onPermissionsResult:", "权限" + permissions[0] + "申请成功");
                // permission was granted, yay! Do the
                // contacts-related task you need to do.
//                exportExcel(InventoryExcelActivity.this, filePath, null);
            } else {
                Log.i("onPermissionsResult:", "用户拒绝了权限申请");
                AlertDialog.Builder builder = new AlertDialog.Builder(LoginActivity.this);
                builder.setTitle("permission")
                        .setMessage(getString(R.string.ClickAllowToUseOurApp))
                        .setPositiveButton(getString(R.string.GoToAllow), new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialog, int id) {
                                if (alertDialog != null && alertDialog.isShowing()) {
                                    alertDialog.dismiss();
                                }
                                ActivityCompat.requestPermissions(LoginActivity.this,
                                        new String[]{Manifest.permission.WRITE_EXTERNAL_STORAGE}, 1);
                            }
                        });
                alertDialog = builder.create();
                alertDialog.setCanceledOnTouchOutside(false);
                alertDialog.show();
                // permission denied, boo! Disable the
                // functionality that depends on this permission.
            }
        }
    }

    @Override
    public boolean checkAutoUpdate(String data) {
        int loc_Code = Utils.getVersionCode(this);
        String versionName = Utils.getVersionName(this);
        String projectCode = getFirstPartBeforeDash(versionName);
        Log.e("getVersionCode", Utils.getVersionCode(this) + "");
        Log.e("getVersionName", Utils.getVersionName(this) + "");
        try {
            org.json.JSONObject json = new org.json.JSONObject(data);
            //线上版本
            String online_ver = json.get("version").toString();
            String online_project_code = json.get("project_code").toString();

            String startDataTimeStr = "";
            try {
                startDataTimeStr = json.get("start_dateTime").toString();
            } catch (JSONException e) {
                Log.e("更新启动时间", "格式不正确或未配置");
                startDataTimeStr = "2022-10-15 23:59:59";
            }

            // 服务器指定更新时间>当前时间，则不更新,配置的格式不正确，则立马生效
            Date startDataTime;
            try {
                startDataTime = Utils.stringToDate(startDataTimeStr, "yyyy-MM-dd HH:mm:ss");
            } catch (ParseException e) {
                e.printStackTrace();
                startDataTime = new Date();
            }

            Date nowDateTime = new Date();
            boolean after = startDataTime.after(nowDateTime);
            if (after) {
                return false;
            }

            String[] splitVersion_online = new String[0];
            if (online_ver.contains("-")) {
                splitVersion_online = online_ver.split("-");
            }
            if (splitVersion_online.length < 2) {
                Toast.makeText(this, getString(R.string.VersionErrorContactITDepartment), Toast.LENGTH_SHORT).show();
                return false;
            }
            int online_code = Integer.parseInt(splitVersion_online[1]);

            Log.e("Version 当前", loc_Code + "-- 线上" + online_code);
            if (loc_Code >= online_code && Objects.equals(projectCode, online_project_code)) {
//                Toasty.success(context, "已是最新版本").show();
                return false;
            }
            return true;
        } catch (Exception e) {
            return false;
        }
    }
    private String getFirstPartBeforeDash(String str) {
        int index = str.indexOf('_');

        if (index != -1) {
            return str.substring(0, index);
        } else {
            return "";
        }
    }
}
