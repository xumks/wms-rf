package com.jdkukarf.model.base;

import android.app.Activity;
import android.content.DialogInterface;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.MenuItem;
import android.view.View;
import android.view.Window;
import android.widget.TextView;

import com.jdkukarf.R;
import com.jdkukarf.global.Constants;
import com.jdkukarf.model.util.SoundPoolUtil;
import com.jdkukarf.model.util.Utils;
import com.jdkukarf.model.util.okgohttp.NetUtils;
import com.jdkukarf.ui.activity.login.LoginActivity;
import com.jdkukarf.ui.activity.personal.WebViewActivity;
import com.jdkukarf.view.IBaseNetView;
import com.jdkukarf.view.interfaces.AlertDialogListener;
import com.jdkukarf.widget.InfoDialog;
import com.jdkukarf.widget.ProgressDialogHandler;
import com.jdkukarf.widget.ToolBarHelper;

import androidx.annotation.Nullable;
import androidx.annotation.RequiresApi;
import androidx.appcompat.widget.Toolbar;

import java.util.Timer;
import java.util.TimerTask;

import butterknife.ButterKnife;
import butterknife.Unbinder;

/**
 * Author: Jimmy Zhou
 * Date:   2018/11/12
 * Description:
 */
public abstract class BaseActivity extends BaseSwipeBackActivity implements IBaseNetView, AlertDialogListener {

    private ProgressDialogHandler progressDialogHandler;
    public Toolbar toolbar;
    private ToolBarHelper mToolBarHelper;
    private TextView tv_toolBar_title;
    private SoundPoolUtil soundPoolUtil;
    Unbinder unbinder;
    private final String TAG = "BASE_ACTIVITY";
    @Override
    protected void onDestroy() {
        super.onDestroy();
        SoundPoolUtil.newInstance().releaseFileDescriptor();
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
        Log.i(TAG, "当前启动的Activity名称为: " + getClass().getSimpleName());
    }

    protected abstract int initContentView();

    protected abstract void initView();

    protected abstract void initData();

    protected abstract void setListener();

    @Override
    public void setContentView(int layoutResID) {
        mToolBarHelper = new ToolBarHelper(this, layoutResID);
        toolbar = mToolBarHelper.getToolBar();
        tv_toolBar_title = (TextView) toolbar.findViewById(R.id.tool_bar_title);
        setContentView(mToolBarHelper.getContentView());
        /*把 toolbar 设置到Activity 中*/
        setSupportActionBar(toolbar);
        /*自定义的一些操作*/
        onCreateCustomToolBar(toolbar);
        getSupportActionBar().setDisplayShowTitleEnabled(false);
    }

    public void onCreateCustomToolBar(Toolbar toolbar) {
        toolbar.setContentInsetsRelative(0, 0);
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    public TextView getToolBarRight() {
        return (TextView) toolbar.findViewById(R.id.tool_bar_right);
    }

    public void setToolBarRightl(View.OnClickListener l) {
        toolbar.findViewById(R.id.tool_bar_right).setOnClickListener(l);
    }

    //设置toolbar标题
    public void setToolBarTitle(String title) {
        tv_toolBar_title.setText(title);
    }

    //设置toolbar返回键
    @RequiresApi(api = Build.VERSION_CODES.LOLLIPOP)
    public void isShowBack(boolean isShow) {
        if (!isShow) {
            toolbar.setNavigationIcon(null);
        }
    }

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
    public void showMsg(int msgId) {
        String msg = getResources().getString(msgId);
        showMsg(msg);
    }

    @Override
    public String getMsg(int msgId) {
        return getString(msgId);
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

    public boolean isPlaySoundPool() {
        return false;
    }

    public void playErrorSoundPool() {
        if (isPlaySoundPool()) {
            if (soundPoolUtil == null) {
                soundPoolUtil = SoundPoolUtil.newInstance();
            }
            soundPoolUtil.playSoundPool(R.raw.jinggao, this);
        }
    }

    public void playSuccessfulSoundPool() {
        if (isPlaySoundPool()) {
            if (soundPoolUtil == null) {
                soundPoolUtil = SoundPoolUtil.newInstance();
            }
            soundPoolUtil.playSoundPool(R.raw.chenggong, this);
        }
    }

    @Override
    public void toLogin(String msg){
        Utils utils = new Utils();
        utils.setDialogListener(this);
        Utils.showAlertDialog(this, getString(R.string.Prompt), msg, getString(R.string.comfire), "", R.id.btn_confirmSerial);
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
    public void toZSK(String code ,String message ,String pageId) {
        Activity ac = this;
        InfoDialog dialog = new InfoDialog(this, message,"");
//        dialog.setCancelButtonClickListener(new DialogInterface.OnClickListener() { //取消不需要
//            @Override
//            public void onClick(DialogInterface dialog, int which) {
//                WebViewActivity.toWebViewActivity(ac,null,"https://www.baidu.com");
//                dialog.dismiss();
//            }
//        });
        dialog.setTitle(getString(R.string.error_code)+code);
        dialog.setContent(message);
        dialog.setConfirmButtonText(getString(R.string.view_solution));
        dialog.setConfirmButtonClickListener(new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                //跳转到浏览器
                Uri uri = Uri.parse("https://confuence-sso.kukahome.com/pages/viewpage.action?pageId="+pageId);
                Intent intent = new Intent(Intent.ACTION_VIEW, uri);
                startActivity(intent);
                //跳转APP内部webview
//               WebViewActivity.toWebViewActivity(ac,null,""https://confuence-sso.kukahome.com/pages/viewpage.action?pageId="+pageId");
                dialog.dismiss();
            }
        });
        dialog.show();
        // 三秒后弹框隐藏
        final Timer t = new Timer();
        t.schedule(new TimerTask() {
            public void run() {
                dialog.dismiss();
                t.cancel();
            }
        }, 3000);

    }
}
