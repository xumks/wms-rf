package com.jdkukarf.ui.activity.workbench.delivery;

import android.text.TextUtils;
import android.view.KeyEvent;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.TextView;

import com.jdkukarf.R;
import com.jdkukarf.model.base.BaseActivity;
import com.jdkukarf.presenter.DeliverGoodsPresenter;
import com.jdkukarf.view.IDeliveryGoodsView;
import com.jdkukarf.widget.CleanEditText;

import butterknife.BindView;
import butterknife.OnClick;

/**
 * Description:发货详情页-按订单发货
 */
public class DeliverGoodsActivity extends BaseActivity implements IDeliveryGoodsView {

    @BindView(R.id.soNo)
    CleanEditText soNo;
    @BindView(R.id.ownerName)
    CleanEditText ownerName;
    @BindView(R.id.shipmentAmount)
    CleanEditText shipmentAmount;

    private Boolean isQuerySuccess = false;
    private DeliverGoodsPresenter deliverGoodsPresenter;

    @Override
    protected int initContentView() {
        return R.layout.activity_delivery_goods;
    }

    @Override
    protected void initView() {
        setToolBarTitle(getString(R.string.ShipByOrder));
    }

    @Override
    protected void initData() {
        deliverGoodsPresenter = new DeliverGoodsPresenter(this);
    }

    @Override
    protected void setListener() {
        soNo.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override
            public boolean onEditorAction(TextView textView, int i, KeyEvent keyEvent) {
                if (i == EditorInfo.IME_ACTION_UNSPECIFIED || i == EditorInfo.IME_ACTION_DONE) {
                    if (TextUtils.isEmpty(getSoNo())) {
                        showMsg(R.string.ScanOrEnterReceiptNumber);
                        return false;
                    }
                    cleanDate(false);
                    deliverGoodsPresenter.querySoNo();
                }
                return false;
            }
        });
    }


    @OnClick({R.id.btn_confirm})
    void onClick(View v) {
        switch (v.getId()) {
//            case R.id.soNo://根据出库单号添加商品
//                cleanDate(false);
//                deliverGoodsPresenter.querySoNo();
//                break;
            case R.id.btn_confirm://确认移动
                if (isQuerySuccess) {
                    deliverGoodsPresenter.confirmDelivery();
                } else {
                    showMsg(R.string.NoOutboundData);
                }
                break;
        }
    }

    @Override
    public String getSoNo() {
        return soNo.getText().toString().trim();
    }

    @Override
    public void setQueryStatus(boolean status) {
        isQuerySuccess = status;
    }

    @Override
    public void setOwnerName(String ownerName) {
        this.ownerName.setText(ownerName);
    }

    @Override
    public void setShipmentAmount(String shipmentAmount) {
        this.shipmentAmount.setText(shipmentAmount);
    }

    @Override
    public void cleanDate(boolean isAll) {
        if (isAll) {
            soNo.setText("");
        }
        setQueryStatus(false);
        ownerName.setText("");
        shipmentAmount.setText("");
    }

}
