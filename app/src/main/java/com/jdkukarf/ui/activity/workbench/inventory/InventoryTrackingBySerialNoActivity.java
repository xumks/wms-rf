package com.jdkukarf.ui.activity.workbench.inventory;

import android.text.TextUtils;
import android.view.KeyEvent;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.Button;
import android.widget.TextView;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.jdkukarf.R;
import com.jdkukarf.model.base.BaseActivity;
import com.jdkukarf.model.util.Utils;
import com.jdkukarf.presenter.InventoryTrackingBySerialNoPresenter;
import com.jdkukarf.view.IInventTrackingBySerialNoView;
import com.jdkukarf.widget.CleanEditText;

import org.apache.http.message.BasicNameValuePair;

import butterknife.BindView;
import butterknife.OnClick;

/**
 * Description:序列号跟踪
 */
public class InventoryTrackingBySerialNoActivity extends BaseActivity implements IInventTrackingBySerialNoView {

    @BindView(R.id.serialNo)
    CleanEditText serialNo; //识别托盘
    @BindView(R.id.status)
    TextView status; //状态
    @BindView(R.id.whName)
    TextView whName; //仓库
    @BindView(R.id.locCode)
    TextView locCode; //库位
    @BindView(R.id.modelNo)
    TextView modelNo; //番号
    @BindView(R.id.def4)
    TextView def4; //货号
    @BindView(R.id.def5)
    TextView def5; //规格
    @BindView(R.id.def3)
    TextView def3; //型号
    @BindView(R.id.tv_serialStatus)
    TextView tv_serialStatus; //序列号状态
    @BindView(R.id.btn_tracking)
    Button btn_tracking;


    private Boolean isQuerySuccess = false;
    private InventoryTrackingBySerialNoPresenter inventoryTrackingBySerialNoPresenter;

    @Override
    protected int initContentView() {
        return R.layout.activity_inventory_tracking_by_serial_no;
    }

    @Override
    protected void initView() {
        setToolBarTitle(getString(R.string.SerialNumberTracking));
    }

    @Override
    protected void initData() {
        inventoryTrackingBySerialNoPresenter = new InventoryTrackingBySerialNoPresenter(this);
    }

    @Override
    protected void setListener() {
        serialNo.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override
            public boolean onEditorAction(TextView textView, int i, KeyEvent keyEvent) {
                if (i == EditorInfo.IME_ACTION_UNSPECIFIED || i == EditorInfo.IME_ACTION_DONE) {
                    if (TextUtils.isEmpty(serialNo.getText().toString().trim())) {
                        showMsg(R.string.PleaseScanOrEnterSerialNumber);
                        return false;
                    }
                    serialNo.postDelayed(new Runnable() {
                        @Override
                        public void run() {
                            serialNo.clearFocus();
                            serialNo.requestFocus();
                        }
                    }, 100);
                    inventoryTrackingBySerialNoPresenter.queryBySerialNo();
                }
                return false;
            }
        });
    }

    @OnClick({R.id.btn_tracking})
    void onClick(View v) {
        switch (v.getId()) {
            case R.id.btn_tracking://确认跟踪接口
                if (isQuerySuccess) {
                    inventoryTrackingBySerialNoPresenter.confirmTracking();
                } else {
                    showMsg(R.string.NoOutboundData);
                }
                break;
        }
    }

    /**
     * 跳转商品详情页面
     */
    @Override
    public void goToTrackingList(String body) {
        Utils.start_Activity(this, InventoryTrackingSOActivity.class,
                new BasicNameValuePair("orderNo", JSON.parseObject(body).getString("orderNo")),
                new BasicNameValuePair("logisticsNo", JSON.parseObject(body).getString("logisticsNo")));
    }

    @Override
    public void setViewData(String body) {
        JSONObject jsonObject = JSON.parseObject(body);
        status.setText(jsonObject.getString("status"));
        whName.setText(jsonObject.getString("whName"));
        locCode.setText(jsonObject.getString("locCode"));
        modelNo.setText(jsonObject.getString("modelNo"));
        def3.setText(jsonObject.getString("def3"));
        def4.setText(jsonObject.getString("def4"));
        def5.setText(jsonObject.getString("def5"));
        tv_serialStatus.setText(jsonObject.getString("serialStatus"));
    }


    @Override
    public String getSerialNo() {
        return serialNo.getText().toString().trim();
    }

    @Override
    public String getModelNo() {
        return modelNo.getText().toString().trim();
    }

    @Override
    public void setQueryStatus(boolean status) {
        isQuerySuccess = status;
    }

    @Override
    public void cleanDate() {
        setQueryStatus(false);
    }

}
