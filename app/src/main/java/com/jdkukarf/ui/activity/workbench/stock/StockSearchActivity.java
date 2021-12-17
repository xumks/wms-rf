package com.jdkukarf.ui.activity.workbench.stock;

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

    ArrayList<CustomTabEntity> tabs = new ArrayList<>();
    String[] titles = new String[]{"按单查询", "按库位查询"};

    private StockSearchPresenter stockSearchPresenter;

    @Override
    protected int initContentView() {
        return R.layout.activity_stock_search;
    }

    @Override
    protected void initView() {
        setToolBarTitle(getResources().getString(R.string.stock_search));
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
            }

            @Override
            public void onTabReselect(int position) {

            }
        });

        et_content.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override
            public boolean onEditorAction(TextView v, int actionId, KeyEvent event) {
                if (actionId == EditorInfo.IME_ACTION_UNSPECIFIED || actionId == EditorInfo.IME_ACTION_DONE) {
                    stockSearchPresenter.query();
                }
                return false;
            }
        });
    }

    @OnClick({R.id.btn_next})
    void onClick(View v) {
        switch (v.getId()) {
            case R.id.btn_next://下一步
                stockSearchPresenter.query();
                break;
        }
    }

    private void selectTab(int position) {
        if (position == 0) {
            tv_label.setText(getString(R.string.loading_no));
        } else if (position == 1) {
            tv_label.setText(getString(R.string.storehouse));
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
    public void goToDetail(JSONObject jsonObject) {
        Utils.start_Activity(this, StockSearchDetailActivity.class,
                Utils.getBasicNameValuePair("type", getSelectTab()),
                Utils.getBasicNameValuePair("content", getContent()),
                Utils.getBasicNameValuePair("body", JSON.toJSONString(jsonObject)));
    }
}
