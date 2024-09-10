package com.jdkukarf.ui.activity.workbench.stock;

import android.view.KeyEvent;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.Button;
import android.widget.TextView;

import com.alibaba.fastjson.JSONObject;
import com.jdkukarf.R;
import com.jdkukarf.model.base.BaseActivity;
import com.jdkukarf.model.util.Utils;
import com.jdkukarf.presenter.PalletChangePresenter;
import com.jdkukarf.ui.activity.workbench.goods.ReceiveGoodAddActivity;
import com.jdkukarf.view.IPalletChangeView;
import com.jdkukarf.widget.CleanEditText;

import butterknife.BindView;
import butterknife.OnClick;

/**
 * 组盘变更
 */
public class PalletChangeActivity extends BaseActivity implements IPalletChangeView {

    @BindView(R.id.et_serial_no)
    CleanEditText etSerialNo; //识别托盘
    @BindView(R.id.et_pallet_code)
    CleanEditText etPalletCode; //托盘码
    @BindView(R.id.add)
    Button add;                        //商品添加
    @BindView(R.id.remove)
    Button remove;                    //商品删除

    private PalletChangePresenter palletChangePresenter;
    public static final int CODE_100 = 100;    //跳转到商品加入页面
    public static final int CODE_200 = 200;    //跳转到商品删除页面
    public static final int CODE_300 = 300;    //查询不跳转
    public static final String RECEIVE_ENTITY = "entity";

    @Override
    protected int initContentView() {
        return R.layout.activity_pallet_change;
    }

    @Override
    protected void initView() {
        setToolBarTitle(getString(R.string.TrayConfigurationChange));
        setButtons(false);
    }

    @Override
    protected void initData() {
        palletChangePresenter = new PalletChangePresenter(this);
    }

    @Override
    protected void setListener() {
        //识别托盘
        etSerialNo.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override
            public boolean onEditorAction(TextView textView, int i, KeyEvent keyEvent) {
                if (i == EditorInfo.IME_ACTION_UNSPECIFIED || i == EditorInfo.IME_ACTION_DONE) {
                    palletChangePresenter.queryTraying(true);           //查询识别托盘
                }
                return false;
            }
        });
        //托盘码
        etPalletCode.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override
            public boolean onEditorAction(TextView textView, int i, KeyEvent keyEvent) {
                if (i == EditorInfo.IME_ACTION_UNSPECIFIED || i == EditorInfo.IME_ACTION_DONE) {
                    palletChangePresenter.queryTraying(false);           //查询托盘码
                }
                return false;
            }
        });
    }

    @OnClick({R.id.add, R.id.remove})
    void onClick(View v) {
        switch (v.getId()) {
            case R.id.add://商品加入
                startActivity(CODE_100);
                break;
            case R.id.remove://商品删除
                startActivity(CODE_200);
                break;
        }
    }

    @Override
    public String getSerialNo() {
        return etSerialNo.getText().toString().trim();
    }

    @Override
    public String getPalletCode() {
        return etPalletCode.getText().toString().trim();
    }

    @Override
    public void setSerialNo(String serialNo) {
        etSerialNo.setText(serialNo);
    }

    @Override
    public void setPalletCode(String s) {
        etPalletCode.setText(s);
        etPalletCode.setSelection(etPalletCode.length());
    }

    //跳转至指定的页面
    @Override
    public void startActivity(int code) {
        Utils.start_Activity(this, PalletChangeAddActivity.class,
                Utils.getBasicNameValuePair("type", code),
                Utils.getBasicNameValuePair("trayCode", getPalletCode()),
                Utils.getBasicNameValuePair("logisticNo", palletChangePresenter.getLogisticNo()));
    }

    @Override
    public void setButtons(boolean isEnable) {
        add.setEnabled(isEnable);
        remove.setEnabled(isEnable);
    }

    @Override
    public void requestFocus(boolean isSerialNo) {
        if (isSerialNo){
            etSerialNo.clearFocus();
            etSerialNo.requestFocus();
        }else{
            etPalletCode.clearFocus();
            etPalletCode.requestFocus();
        }
    }

}
