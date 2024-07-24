package com.jdkukarf.ui.activity.workbench.stock;

import android.text.TextUtils;
import android.view.KeyEvent;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.Button;
import android.widget.TextView;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.flyco.tablayout.SegmentTabLayout;
import com.flyco.tablayout.listener.CustomTabEntity;
import com.flyco.tablayout.listener.OnTabSelectListener;
import com.jdkukarf.R;
import com.jdkukarf.model.base.BaseActivity;
import com.jdkukarf.model.util.Utils;
import com.jdkukarf.presenter.StockSearchPresenter;
import com.jdkukarf.view.IStockSearchView;
import com.jdkukarf.widget.CleanEditText;

import java.util.ArrayList;

import androidx.appcompat.widget.AppCompatTextView;
import androidx.appcompat.widget.LinearLayoutCompat;

import butterknife.BindView;
import butterknife.OnClick;

/**
 * Description:备货查询
 */
public class StockSearchActivity extends BaseActivity implements IStockSearchView {
    @BindView(R.id.segmentTabLayout)
    SegmentTabLayout segmentTabLayout;//tab
    @BindView(R.id.tv_label)
    AppCompatTextView tv_label;//label
    @BindView(R.id.et_content)
    CleanEditText et_content;//content
    @BindView(R.id.btn_next)
    Button btn_next;//按钮

    // 识别托盘
    @BindView(R.id.scan_pallet)
    LinearLayoutCompat scan_pallet_compat;
    @BindView(R.id.et_serial_no)
    CleanEditText etSerialNo;

    @BindView(R.id.llyt_appoint_no)
    LinearLayoutCompat llyt_appoint_no;//label
    @BindView(R.id.et_appoint_no)
    CleanEditText etAppointNo;

    ArrayList<CustomTabEntity> tabs = new ArrayList<>();

    private StockSearchPresenter stockSearchPresenter;

    @Override
    protected int initContentView() {
        return R.layout.activity_stock_search;
    }

    @Override
    protected void initView() {
        setToolBarTitle(getResources().getString(R.string.stock_search));
        String[] titles = new String[]{getString(R.string.SearchByPallet), getString(R.string.SearchByOrder), getString(R.string.SearchByLocation)};

        segmentTabLayout.setTabData(titles);
        selectTab(segmentTabLayout.getCurrentTab());
    }

    @Override
    protected void initData() {
        stockSearchPresenter = new StockSearchPresenter(this);
    }

    @Override
    protected void setListener() {
        segmentTabLayout.setOnTabSelectListener(new OnTabSelectListener() {
            @Override
            public void onTabSelect(int position) {
                selectTab(position);
                et_content.setText("");
                etSerialNo.setText("");
            }

            @Override
            public void onTabReselect(int position) {

            }
        });

        et_content.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override
            public boolean onEditorAction(TextView v, int actionId, KeyEvent event) {
                if (actionId == EditorInfo.IME_ACTION_UNSPECIFIED || actionId == EditorInfo.IME_ACTION_DONE) {
                    stockSearchPresenter.query(false);
                }
                return false;
            }
        });

        etAppointNo.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override
            public boolean onEditorAction(TextView v, int actionId, KeyEvent event) {
                if (actionId == EditorInfo.IME_ACTION_UNSPECIFIED || actionId == EditorInfo.IME_ACTION_DONE) {
                    stockSearchPresenter.query(false);
                }
                return false;
            }
        });

        etSerialNo.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override
            public boolean onEditorAction(TextView textView, int i, KeyEvent keyEvent) {
                if (i == EditorInfo.IME_ACTION_UNSPECIFIED || i == EditorInfo.IME_ACTION_DONE) {
                    if (TextUtils.isEmpty(getSerialNo())) {
                        showMsg(R.string.ScanError);
                        return false;
                    }
                    stockSearchPresenter.query(true);
                }
                return false;
            }
        });
    }

    @OnClick({R.id.btn_next})
    void onClick(View v) {
        switch (v.getId()) {
            case R.id.btn_next://下一步
                boolean isSerial = false;
                if (!TextUtils.isEmpty(getSerialNo())) {
                    isSerial = true;
                }

                stockSearchPresenter.query(isSerial);
                break;
        }
    }

    private void selectTab(int position) {
        // 控制识别托盘那行显示、隐藏
        if (position != 0) {
            scan_pallet_compat.setVisibility(View.GONE);
        } else {
            scan_pallet_compat.setVisibility(View.VISIBLE);
            setScanPalletOnFocus();
        }

        if (position == 1) {
            llyt_appoint_no.setVisibility(View.VISIBLE);
            tv_label.setText(getString(R.string.loading_no));
        } else if (position == 2) {
            llyt_appoint_no.setVisibility(View.GONE);
            tv_label.setText(getString(R.string.storehouse));
        } else if (position == 0) {
            llyt_appoint_no.setVisibility(View.GONE);
            tv_label.setText(getString(R.string.pallet_code1));
        }
    }

    @Override
    public int getSelectTab() {
        return null == segmentTabLayout ? -1 : segmentTabLayout.getCurrentTab();
    }

    @Override
    public String getContent() {
        return null == et_content ? "" : et_content.getText().toString().trim();
    }

    @Override
    public void setContent(String content) {
        et_content.setText(content);
    }

    @Override
    public void goToDetail(JSONObject jsonObject) {
        Utils.start_Activity(this, StockSearchDetailActivity.class,
                Utils.getBasicNameValuePair("type", getSelectTab()),
                Utils.getBasicNameValuePair("content", getContent()),
                Utils.getBasicNameValuePair("appointNo", getAppointNo()),
                Utils.getBasicNameValuePair("body", JSON.toJSONString(jsonObject)));
    }

    // 识别托盘获取焦点
    public void setScanPalletOnFocus() {
        getWindow().getDecorView().post(new Runnable() {
            public void run() {
                etSerialNo.clearFocus();
                etSerialNo.requestFocus();
            }
        });
    }

    @Override
    public String getSerialNo() {
        return etSerialNo.getText().toString().trim();
    }

    @Override
    public void goToDetailPallet(JSONObject jsonObject) {
        Utils.start_Activity(this, StockSearchDetailPalletActivity.class,
                Utils.getBasicNameValuePair("body", JSONObject.toJSONString(jsonObject)));
    }

    @Override
    public String getAppointNo() {
        return etAppointNo.getText().toString().trim();
    }

    @Override
    public boolean isPlaySoundPool() {
        return true;
    }
}
