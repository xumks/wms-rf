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
import com.jdkukarf.presenter.TransferBySerialNoPresent;
import com.jdkukarf.view.ITransferBySerialNoView;
import com.jdkukarf.widget.CleanEditText;

import org.apache.http.message.BasicNameValuePair;

import java.util.ArrayList;
import java.util.List;

import butterknife.BindView;
import butterknife.OnClick;

/**
 * Author: Jimmy Zhou
 * Date:   2019/01/04
 * Description:序列号移库
 */
public class TransferBySerialNoActivity extends BaseActivity implements ITransferBySerialNoView {

    @BindView(R.id.serialNumber)
    CleanEditText serialNumber;
    @BindView(R.id.skuName)
    CleanEditText skuName;
    @BindView(R.id.totalQty)
    CleanEditText totalQty;
    @BindView(R.id.toLoc)
    CleanEditText toLoc;
    @BindView(R.id.toTraceId)
    CleanEditText toTraceId;

    private TransferBySerialNoPresent transferBySerialNoPresent;
    private List<TransferProductEntity> productList = new ArrayList();
    private Integer totalCount = 0; //商品总数量

    @Override
    public boolean isPlaySoundPool() {
        return true;
    }

    @Override
    protected int initContentView() {
        return R.layout.activity_transfer_by_serial_no;
    }

    @Override
    protected void initView() {
        serialNumber.postDelayed(new Runnable() {
            @Override
            public void run() {
                serialNumber.clearFocus();
                serialNumber.requestFocus();
            }
        }, 200);

        setToolBarTitle(getString(R.string.SerialNumberTransfer));
    }

    @Override
    protected void initData() {
        transferBySerialNoPresent = new TransferBySerialNoPresent(this);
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
                    transferBySerialNoPresent.queryProductList();
                    requestFocus();
                }
                return false;
            }
        });
        toLoc.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override
            public boolean onEditorAction(TextView textView, int i, KeyEvent keyEvent) {
                if (i == EditorInfo.IME_ACTION_UNSPECIFIED || i == EditorInfo.IME_ACTION_DONE) {
                    if (TextUtils.isEmpty(getToLoc())) {
                        showMsg(R.string.PleaseScanOrEnterTargetLocation);
                        playErrorSoundPool();
                        return false;
                    }
                    toTraceId.requestFocus();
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
                if (getToLoc().isEmpty()) {
                    showMsg(R.string.PleaseScanOrEnterTargetLocation);
                    playErrorSoundPool();
                    return;
                }
//                if(toTraceId.getText().toString().trim().isEmpty()) {
//                    showMsg("请输入目标跟踪号");
//                    return;
//                }
                if (productList.size() == 0) {
                    showMsg(R.string.SerialNumberInfoNotAvailable);
                    playErrorSoundPool();
                    return;
                }
                transferBySerialNoPresent.confirmMove();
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
        productEntity.setMvWeight(productEntity.getWeight());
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
    public String getToTraceId() {
        return toTraceId.getText().toString().trim();
    }

    @Override
    public void cleanView() {
        serialNumber.setText("");
        skuName.setText("");
        totalQty.setText(totalCount + "");
        toLoc.setText("");
        toTraceId.setText("");
    }

    @Override
    public void cleanData() {
        cleanView();
        totalQty.setText("");
        totalCount = 0;
        productList.clear();
        serialNumber.requestFocus();
    }
}
