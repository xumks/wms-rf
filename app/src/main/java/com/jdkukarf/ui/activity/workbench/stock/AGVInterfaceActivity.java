package com.jdkukarf.ui.activity.workbench.stock;

import android.text.TextUtils;
import android.view.KeyEvent;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.Button;
import android.widget.TextView;

import com.alibaba.fastjson.JSONObject;
import com.jdkukarf.R;
import com.jdkukarf.global.App;
import com.jdkukarf.model.base.BaseActivity;
import com.jdkukarf.model.entity.QueryTrayingResponseEntity;
import com.jdkukarf.model.util.Utils;
import com.jdkukarf.presenter.AGVInterfacePresenter;
import com.jdkukarf.view.IAGVInterfaceView;
import com.jdkukarf.widget.CleanEditText;

import butterknife.BindView;
import butterknife.OnClick;

/**
 * Description:托盘移动
 */
public class AGVInterfaceActivity extends BaseActivity implements IAGVInterfaceView {

    @BindView(R.id.et_serial_no)
    CleanEditText etSerialNo; //序列号

    @BindView(R.id.et_pallet_code)
    CleanEditText etPalletCode; //托盘码

    @BindView(R.id.et_inter_code)
    CleanEditText etInterCode; //
    @BindView(R.id.et_recommend_location)
    CleanEditText etRecommendLocation; //库位

    @BindView(R.id.et_current_floor)
    CleanEditText etCurrentFloor;

    @BindView(R.id.btn_inter_query)
    Button btn_query;
    @BindView(R.id.btn_confirm)
    Button btn_confirm; //上架确认-按钮

    private AGVInterfacePresenter agvInterfacePresenter;

    @Override
    protected int initContentView() {
        return R.layout.activity_agv_interface;
    }

    @Override
    protected void initView() {
        setToolBarTitle("AGV接货扫码");
        showList(null);

        if (App.isDebug) {
            etSerialNo.setText("JDN2108310002177/1");
            etPalletCode.setText("T0200000030");
            etInterCode.setText("4-01-1");
        }
    }

    @Override
    protected void initData() {
        agvInterfacePresenter = new AGVInterfacePresenter(this);
    }

    @Override
    protected void setListener() {
        etSerialNo.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override
            public boolean onEditorAction(TextView textView, int i, KeyEvent keyEvent) {
                if (i == EditorInfo.IME_ACTION_UNSPECIFIED || i == EditorInfo.IME_ACTION_DONE) {
                    if (TextUtils.isEmpty(getSerialNo())) {
                        showMsg("您扫描的识别托盘有误！");
                        return false;
                    }
                    etRecommendLocation.requestFocus();
//                    agvInterfacePresenter.queryTraying("",true,false);
                }
                return false;
            }
        });

        etPalletCode.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override
            public boolean onEditorAction(TextView textView, int i, KeyEvent keyEvent) {
                if (i == EditorInfo.IME_ACTION_UNSPECIFIED || i == EditorInfo.IME_ACTION_DONE) {
                    if (TextUtils.isEmpty(getSerialNo())) {
                        showMsg("您扫描的识别托盘有误！");
                        return false;
                    }
                    etPalletCode.requestFocus();
                }
                return false;
            }
        });

        etInterCode.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override
            public boolean onEditorAction(TextView textView, int i, KeyEvent keyEvent) {
                if (i == EditorInfo.IME_ACTION_UNSPECIFIED || i == EditorInfo.IME_ACTION_DONE) {
                    if (TextUtils.isEmpty(getPalletCode())) {
                        showMsg("您扫描的托盘码有误！");
                        return false;
                    }
                    etInterCode.requestFocus();
                    agvInterfacePresenter.queryInterTraying(AGVInterfaceActivity.this, false, false);
                }
                return false;
            }
        });

        etRecommendLocation.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override
            public boolean onEditorAction(TextView textView, int i, KeyEvent keyEvent) {
                if (i == EditorInfo.IME_ACTION_UNSPECIFIED || i == EditorInfo.IME_ACTION_DONE) {
                    if (TextUtils.isEmpty(getTargetLocation())) {
                        showMsg("您扫描的目标库位有误！");
                        return false;
                    }
                    etRecommendLocation.requestFocus();
                }
                return false;
            }
        });
    }

    @OnClick({R.id.btn_confirm, R.id.btn_query})
    void onClick(View v) {
        switch (v.getId()) {
            case R.id.btn_confirm://确认接口
                agvInterfacePresenter.updateLocStock();
                break;
            case R.id.btn_query://查看
                agvInterfacePresenter.queryTraying(getPalletCode(), false, true);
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
    public String getInterCode() {
        return etInterCode.getText().toString().trim();
    }

    @Override
    public String getCurrentFloor() {
        return etCurrentFloor.getText().toString().trim();
    }

    @Override
    public String getTargetLocation() {
        return etRecommendLocation.getText().toString().trim();
    }

    @Override
    public void setSerialNo(String serialNo) {
        etSerialNo.setText(serialNo);
    }

    @Override
    public void setPalletCode(String palletCode) {
        this.etInterCode.setText(palletCode);
    }

    @Override
    public void setCurrnetFoor(String currnetFoor) {

    }

    @Override
    public void setRecommendLocation(String recommendLocation) {

    }

    @Override
    public void cleanData() {
        etSerialNo.setText("");
        etInterCode.setText("");
        etRecommendLocation.setText("");
        showList(null);
    }

    @Override
    public void requestFocus() {
        etSerialNo.requestFocus();
    }

    @Override
    public void showList(QueryTrayingResponseEntity queryTrayingResponseEntity) {
        if (null == queryTrayingResponseEntity) {
            setPalletCode("");
        } else {
            setPalletCode(queryTrayingResponseEntity.getTrayCode());
        }
    }

    @Override
    public void goToDetailPallet(JSONObject jsonObject) {
        Utils.start_Activity(this, StockSearchDetailPalletActivity.class,
                Utils.getBasicNameValuePair("body", JSONObject.toJSONString(jsonObject)));
    }

}
