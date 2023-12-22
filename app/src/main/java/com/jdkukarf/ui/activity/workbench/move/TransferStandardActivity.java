package com.jdkukarf.ui.activity.workbench.move;

import android.content.Intent;
import android.text.TextUtils;
import android.view.KeyEvent;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.Button;
import android.widget.TextView;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.jdkukarf.R;
import com.jdkukarf.global.Constants;
import com.jdkukarf.model.base.BaseActivity;
import com.jdkukarf.model.entity.OwnerDetailResponseEntity;
import com.jdkukarf.model.entity.TransferDetailEntity;
import com.jdkukarf.model.util.Utils;
import com.jdkukarf.presenter.TransferStandardPresenter;
import com.jdkukarf.ui.activity.workbench.goods.NoSingleBlindSelectActivity;
import com.jdkukarf.view.ITransferStandardView;
import com.jdkukarf.widget.CleanEditText;

import org.apache.http.message.BasicNameValuePair;

import java.util.List;

import butterknife.BindView;
import butterknife.OnClick;

/**
 * Author: Jimmy Zhou
 * Date:   2019/01/08
 * Description:标准移库
 */
public class TransferStandardActivity extends BaseActivity implements ITransferStandardView {

    @BindView(R.id.btn_skuName)
    Button btn_skuName;//商品选择-按钮
    @BindView(R.id.btn_ebcuNameCn)
    Button btn_ebcuNameCn;//货主选择-按钮
    @BindView(R.id.btn_confirm)
    Button btn_confirm;//确认移动-按钮
    @BindView(R.id.fmLoc)
    CleanEditText fmLoc;//源库位
    @BindView(R.id.skuName)
    CleanEditText skuName;//商品名称
    @BindView(R.id.ebcuNameCn)
    CleanEditText ebcuNameCn;//货主
    @BindView(R.id.toQtyUom)
    CleanEditText toQtyUom;//移动数
    @BindView(R.id.toLoc)
    CleanEditText toLoc;//目标库位

    private TransferStandardPresenter transferStandardPresenter;
    private TransferDetailEntity returnDetailEntity;
    private OwnerDetailResponseEntity shipper;

    @Override
    protected int initContentView() {
        return R.layout.activity_transfer_standard;
    }

    @Override
    protected void initView() {
        setToolBarTitle(getString(R.string.StandardTransfer));
    }

    @Override
    protected void initData() {
        transferStandardPresenter = new TransferStandardPresenter(this);
    }

    @Override
    protected void setListener() {
        skuName.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override
            public boolean onEditorAction(TextView textView, int i, KeyEvent keyEvent) {
                if (i == EditorInfo.IME_ACTION_UNSPECIFIED || i == EditorInfo.IME_ACTION_DONE) {
                    if (getFmLoc().isEmpty()) {
                        showMsg(R.string.EnterSourceLocation);
                        return false;
                    }
                    //跳转SKU查询页面
                    transferStandardPresenter.getProductList(getFmLoc().trim(),false);
                }
                return false;
            }
        });
    }

    @OnClick({R.id.btn_skuName, R.id.btn_ebcuNameCn, R.id.btn_confirm,})
    void onClick(View v) {
        switch (v.getId()) {
            case R.id.btn_skuName://根据商品名称查询
                if (getFmLoc().isEmpty()) {
                    showMsg(R.string.EnterSourceLocation);
                    return;
                }
                //跳转SKU查询页面
                transferStandardPresenter.getProductList(getFmLoc().trim(),true);
                break;
            case R.id.btn_ebcuNameCn://货主选择
                Utils.start_ActivityForResult(this, NoSingleBlindSelectActivity.class, Constants.SHIPPER_CODE,
                        new BasicNameValuePair("title", getString(R.string.SelectOwner)));
                break;
            case R.id.btn_confirm://确认移动
                if (getToLoc().isEmpty()) {
                    showMsg(R.string.EnterTargetLocation);
                    return;
                }
                if (null == returnDetailEntity) {
                    showMsg(R.string.NoSourceLocationInfo);
                    return;
                }
                if (getToQtyUom().isEmpty()) {
                    showMsg(R.string.EnterQuantity_);
                    return;
                }
                if (Double.parseDouble(getToQtyUom()) > returnDetailEntity.getQtyAvailable()) {
                    showMsg(R.string.QuantityCannotExceedAvailableQuantity);
                    return;
                }
                transferStandardPresenter.saveMovement(returnDetailEntity);
                break;
        }
    }


    /**
     * 跳转商品详情页面
     */
    @Override
    public void goToSkuActivity(List<TransferDetailEntity> productList) {
        Utils.start_ActivityForResult(this, TransferStandardSkuActivity.class, 101,
                new BasicNameValuePair("data", JSONObject.toJSONString(productList)));
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (data != null) {
            switch (requestCode) {
                case Constants.SHIPPER_CODE:
                    shipper = (OwnerDetailResponseEntity) data.getSerializableExtra("ownerDetail");
                    ebcuNameCn.setText(shipper.getEbcuNameCn());
                    break;
                case 101:
                    try {
                        returnDetailEntity = JSON.parseObject(data.getExtras().getString("result"), TransferDetailEntity.class);
                        setReturnInfo(returnDetailEntity);
                    } catch (Exception e) {
                    }
                    break;

            }
        }
    }

    @Override
    public void fillData(TransferDetailEntity entity){
        returnDetailEntity = entity;
        setReturnInfo(entity);
    }

    //设置页面回返数据
    @Override
    public void setReturnInfo(TransferDetailEntity entity) {
        fmLoc.setText(entity.getLocCode());
//        fmTraceId.setText(entity.getLocCode());//源跟踪号
        skuName.setText(entity.getSkuName());
        ebcuNameCn.setText(entity.getOwnerName());
        toQtyUom.setText(entity.getQtyUom().toString().trim());//移动数
    }

    @Override
    public void cleanData() {
        fmLoc.setText("");
        skuName.setText("");
        ebcuNameCn.setText("");
        toQtyUom.setText("");
        toLoc.setText("");
        returnDetailEntity = null;
    }

    public void requestFocus() {
        fmLoc.postDelayed(new Runnable() {
            @Override
            public void run() {
                fmLoc.clearFocus();
                fmLoc.requestFocus();
            }
        }, 100);
    }

    @Override
    public String getToLoc() {
        return toLoc.getText().toString().trim();
    }

    @Override
    public String getFmLoc() {
        return fmLoc.getText().toString().trim();
    }

    @Override
    public String getSkuName() {
        return skuName.getText().toString().trim();
    }

    @Override
    public String getEbcuNameCn() {
        return ebcuNameCn.getText().toString().trim();
    }

    @Override
    public String getToQtyUom() {
        return toQtyUom.getText().toString().trim();
    }

    @Override
    public String getOwnerCode() {
        if (shipper == null) {
            return returnDetailEntity.getOwnerCode();
        } else {
            if (shipper.getEbcuNameCn().equals(getEbcuNameCn())) {
                return shipper.getPmCode();
            } else {
                showMsg(R.string.OwnerMismatchPleaseSelectAgain);
                return "";
            }
        }
    }

}

