package com.jdkukarf.ui.activity.workbench.move;

import android.text.TextUtils;
import android.view.KeyEvent;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.TextView;

import com.alibaba.fastjson.JSONObject;
import com.jdkukarf.R;
import com.jdkukarf.model.base.BaseActivity;
import com.jdkukarf.model.entity.TransferProductEntity;
import com.jdkukarf.model.util.Utils;
import com.jdkukarf.presenter.TransferByVirtualSerialNoPresent;
import com.jdkukarf.view.ITransferByVirtualSerialNoView;
import com.jdkukarf.widget.CleanEditText;

import org.apache.http.message.BasicNameValuePair;

import java.util.ArrayList;
import java.util.List;

import butterknife.BindView;
import butterknife.OnClick;
import cn.pedant.SweetAlert.SweetAlertDialog;

/**
 * Author: Jimmy Zhou
 * Date:   2019/06/14
 * Description:序列号虚拟移库
 */
public class TransferByVirtualSerialNoActivity extends BaseActivity implements ITransferByVirtualSerialNoView {

    @BindView(R.id.serialNumber)
    CleanEditText serialNumber;
    @BindView(R.id.skuName)
    CleanEditText skuName;
    @BindView(R.id.totalQty)
    CleanEditText totalQty;
    @BindView(R.id.toLoc)
    CleanEditText toLoc;

    private TransferByVirtualSerialNoPresent transferByVirtualSerialNoPresent;
    private List<TransferProductEntity> productList = new ArrayList();
    private Integer totalCount = 0; //商品总数量
    private boolean isVirtualStatus = false;

    @Override
    public boolean isPlaySoundPool() {
        return true;
    }

    @Override
    protected int initContentView() {
        return R.layout.activity_transfer_by_virtual_serial_no;
    }

    @Override
    protected void initView() {
        setToolBarTitle(getString(R.string.SerialNumberVirtualTransfer));
    }

    @Override
    protected void initData() {
        transferByVirtualSerialNoPresent = new TransferByVirtualSerialNoPresent(this);
    }

    @Override
    protected void setListener() {
        serialNumber.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override
            public boolean onEditorAction(TextView textView, int i, KeyEvent keyEvent) {
                if (i == EditorInfo.IME_ACTION_UNSPECIFIED || i == EditorInfo.IME_ACTION_DONE) {
                    if (TextUtils.isEmpty(getSerialNo())) {
                        showMsg(R.string.PleaseScanOrEnterSerialNumber);
                        return false;
                    }
                    transferByVirtualSerialNoPresent.getRfQueryMovementSerialByVt();
                    requestFocus();
                }
                return false;
            }
        });
    }


    @OnClick({R.id.btn_confirm, R.id.btn_querySerial})
    void onClick(View v) {
        switch (v.getId()) {
            case R.id.btn_querySerial://查看商品
                goToProductList();
                break;
            case R.id.btn_confirm://确认移动
                isVirtualStatus = false;
                if (getToLoc().isEmpty()) {
                    showMsg(R.string.PleaseScanOrEnterTargetLocation);
                    playErrorSoundPool();
                    return;
                }
                if (productList.size() == 0) {
                    showMsg(R.string.SerialNumberInfoNotAvailable);
                    playErrorSoundPool();
                    return;
                }
                for (TransferProductEntity item : getProductList()) {
                    item.setToLoc(getToLoc());
                    item.setToTraceId("*");
                    if ("1".equals(item.getMvStatus())) {
                        isVirtualStatus = true;
                    }
                }
                if (isVirtualStatus) {
                    new SweetAlertDialog(this, SweetAlertDialog.WARNING_TYPE)
                            .setTitleText(getString(R.string.AllocateLocationVirtualTransfer))
                            .setCancelText(getString(R.string.cancel))
                            .setConfirmText(getString(R.string.confirm))
                            .showCancelButton(true)
                            .setConfirmClickListener(new SweetAlertDialog.OnSweetClickListener() {
                                @Override
                                public void onClick(final SweetAlertDialog sDialog) {
                                    transferByVirtualSerialNoPresent.getRfSaveMovementSerialByVt();
                                    sDialog.dismiss();
                                }
                            })
                            .show();
                } else {
                    transferByVirtualSerialNoPresent.getRfSaveMovementSerialByVt();
                }
                break;
        }
    }

    public void requestFocus() {
        serialNumber.postDelayed(new Runnable() {
            @Override
            public void run() {
                serialNumber.clearFocus();
                serialNumber.requestFocus();
            }
        }, 200);
    }

    /**
     * 跳转商品详情页面
     */
    @Override
    public void goToProductList() {
        Utils.start_Activity(this, TransferBySerialNoProductListActivity.class,
                new BasicNameValuePair("data", JSONObject.toJSONString(productList)));
    }

    @Override
    public void addProduct(TransferProductEntity productEntity) {
        productList.add(productEntity);
        showMsg(getString(R.string.SerialNumber_) + productEntity.getSerialNo() +R.string.ProductAddSuccess);
        skuName.setText(productEntity.getSkuName());
        totalCount++;
        totalQty.setText(totalCount + "");
    }

    @Override
    public List<TransferProductEntity> getProductList() {
        return productList;
    }

    @Override
    public String getSerialNo() {
        return serialNumber.getText().toString().trim();
    }

    @Override
    public String getToLoc() {
        return toLoc.getText().toString().trim();
    }

    @Override
    public void cleanView() {
        serialNumber.setText("");
        skuName.setText("");
        totalQty.setText("");
        toLoc.setText("");
    }

    @Override
    public void cleanData() {
        cleanView();
        totalCount = 0;
        productList.clear();
        serialNumber.requestFocus();
    }
}
