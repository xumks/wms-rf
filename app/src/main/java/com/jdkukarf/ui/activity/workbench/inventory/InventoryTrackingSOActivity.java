package com.jdkukarf.ui.activity.workbench.inventory;

import com.jdkukarf.R;
import com.jdkukarf.model.base.BaseActivity;
import com.jdkukarf.widget.CleanEditText;

import butterknife.BindView;

/**
 * Description:跟踪SO和ASN
 */
public class InventoryTrackingSOActivity extends BaseActivity {

    @BindView(R.id.ed_logisticsNo)
    CleanEditText ed_logisticsNo;
    @BindView(R.id.ed_orderNo)
    CleanEditText ed_orderNo;

    @Override
    protected int initContentView() {
        return R.layout.activity_inventory_tracking_so;
    }

    @Override
    protected void initView() {
        setToolBarTitle(getString(R.string.TrackingSOandASN));
    }

    @Override
    protected void initData() {
        ed_orderNo.setText(getIntent().getStringExtra("orderNo"));
        ed_logisticsNo.setText(getIntent().getStringExtra("logisticsNo"));
    }

    @Override
    protected void setListener() {
    }

}
