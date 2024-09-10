package com.jdkukarf.ui.activity.workbench.inventory;

import android.annotation.SuppressLint;
import android.text.TextUtils;
import android.view.KeyEvent;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.Button;
import android.widget.TextView;

import com.alibaba.fastjson.JSON;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.jakewharton.rxbinding2.widget.RxTextView;
import com.jdkukarf.R;
import com.jdkukarf.global.Constants;
import com.jdkukarf.model.base.BaseActivity;
import com.jdkukarf.model.entity.DataEntity;
import com.jdkukarf.model.entity.ItemEntity;
import com.jdkukarf.model.util.Utils;
import com.jdkukarf.presenter.InventorySearchPresenter;
import com.jdkukarf.presenter.NumberPickingPresenter;
import com.jdkukarf.ui.activity.workbench.picking.NumberPickingComfireActivity;
import com.jdkukarf.view.IInventorySearchView;
import com.jdkukarf.view.INumberPickingView;
import com.jdkukarf.widget.CleanEditText;
import com.jdkukarf.widget.ListSelectDialog;

import java.util.List;

import butterknife.BindView;
import butterknife.OnClick;
import io.reactivex.functions.Consumer;

/**
 * Created by  on 2020/6/3.
 * 库存查询页面
 */
public class InventorySearchActivity extends BaseActivity implements IInventorySearchView {
    @BindView(R.id.ed_location)
    CleanEditText ed_location;//库位
    @BindView(R.id.ed_barcode)
    CleanEditText ed_barcode;//条码
    @BindView(R.id.btn_next)
    Button btn_next;//下一步

    private InventorySearchPresenter inventorySearchPresenter;

    @Override
    protected int initContentView() {
        return R.layout.activity_inventory_search;
    }

    @Override
    protected void initView() {
        setToolBarTitle(getString(R.string.InventoryQuery));

        getWindow().getDecorView().post(new Runnable() {
            public void run() {
                ed_location.requestFocus();
            }
        });
    }

    @Override
    protected void initData() {
        inventorySearchPresenter = new InventorySearchPresenter(this);
    }

    @SuppressLint("CheckResult")
    @Override
    protected void setListener() {
        //RF扫描调用事件
        ed_location.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override
            public boolean onEditorAction(TextView textView, int i, KeyEvent keyEvent) {
                if (i == EditorInfo.IME_ACTION_UNSPECIFIED || i == EditorInfo.IME_ACTION_DONE) {
                    startNumberPickingComfire();
                    commodityNoRequestFocus();
                }
                return false;
            }
        });

        RxTextView.textChanges(ed_location).subscribe(new Consumer<CharSequence>() {
            @Override
            public void accept(CharSequence charSequence) throws Exception {
                if (!TextUtils.isEmpty(getLocation()) && !TextUtils.isEmpty(getBarcode())) {
                    ed_barcode.setText("");
                }
            }
        });

        ed_barcode.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override
            public boolean onEditorAction(TextView textView, int i, KeyEvent keyEvent) {
                if (i == EditorInfo.IME_ACTION_UNSPECIFIED || i == EditorInfo.IME_ACTION_DONE) {
                    startNumberPickingComfire();
                    commodityNoRequestFocus();
                }
                return false;
            }
        });

        RxTextView.textChanges(ed_barcode).subscribe(new Consumer<CharSequence>() {
            @Override
            public void accept(CharSequence charSequence) throws Exception {
                if (!TextUtils.isEmpty(getLocation()) && !TextUtils.isEmpty(getBarcode())) {
                    ed_location.setText("");
                }
            }
        });

    }

    public void commodityNoRequestFocus() {
        if (!TextUtils.isEmpty(getLocation())) {
            ed_location.postDelayed(new Runnable() {
                @Override
                public void run() {
                    ed_location.clearFocus();
                    ed_location.requestFocus();
                }
            }, 200);
        }

        if (!TextUtils.isEmpty(getBarcode())){
            ed_barcode.postDelayed(new Runnable() {
                @Override
                public void run() {
                    ed_barcode.clearFocus();
                    ed_barcode.requestFocus();
                }
            }, 200);
        }
    }

    @OnClick({R.id.btn_next})
    void onClick(View v) {
        switch (v.getId()) {
            case R.id.btn_next://下一步
                startNumberPickingComfire();
                break;
        }
    }


    @Override
    public String getLocation() {
        return ed_location.getText().toString().trim();
    }

    @Override
    public String getBarcode() {
        return ed_barcode.getText().toString().trim();
    }

    @Override
    public String getProjectId() {
        DataEntity dataEntity = JSON.parseObject(Utils.getStringValue(getApplicationContext(), Constants.USER), DataEntity.class);
        return dataEntity.getDefaultWareHouseCode();
    }

    @Override
    public void setBody(String body) {
        if (!TextUtils.isEmpty(body)) {

            Utils.start_Activity(this, InventorySearchDetailActivity.class,
                    Utils.getBasicNameValuePair("location", getLocation()),
                    Utils.getBasicNameValuePair("barcode", Utils.getProductCode(getBarcode())),
                    Utils.getBasicNameValuePair("qrCode", getBarcode())
            );
        }
    }


    public void startNumberPickingComfire() {
        inventorySearchPresenter.getWMSRF_PK_GetPick();

    }
}