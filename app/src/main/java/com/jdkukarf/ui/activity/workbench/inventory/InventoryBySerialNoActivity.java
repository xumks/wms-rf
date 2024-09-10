package com.jdkukarf.ui.activity.workbench.inventory;

import android.text.TextUtils;
import android.view.KeyEvent;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.TextView;

import com.jdkukarf.R;
import com.jdkukarf.model.base.BaseActivity;
import com.jdkukarf.model.util.Utils;
import com.jdkukarf.presenter.InventoryBySerialNoPresenter;
import com.jdkukarf.view.IInventBySerialNoView;
import com.jdkukarf.widget.CleanEditText;

import org.apache.http.message.BasicNameValuePair;

import butterknife.BindView;
import butterknife.OnClick;

/**
 * Description:序列号盘点
 */
public class InventoryBySerialNoActivity extends BaseActivity implements IInventBySerialNoView {

    @BindView(R.id.ed_countNo)
    CleanEditText ed_countNo; //盘点单号
    @BindView(R.id.ed_locCode)
    CleanEditText ed_locCode; //库位

    private InventoryBySerialNoPresenter inventoryBySerialNoPresenter;

    @Override
    protected int initContentView() {
        return R.layout.activity_inventory_by_serial_no;
    }

    @Override
    protected void initView() {
        setToolBarTitle(getString(R.string.SerialNumberInventory));
    }

    @Override
    protected void initData() {
        inventoryBySerialNoPresenter = new InventoryBySerialNoPresenter(this);
    }

    @Override
    protected void setListener() {
        ed_countNo.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override
            public boolean onEditorAction(TextView textView, int i, KeyEvent keyEvent) {
                if (i == EditorInfo.IME_ACTION_UNSPECIFIED || i == EditorInfo.IME_ACTION_DONE) {
                    if (TextUtils.isEmpty(getCountNo())) {
                        showMsg(R.string.ScanOrInputInventoryNumber);
                        return false;
                    }
                    ed_locCode.requestFocus();
                }
                return false;
            }
        });
    }

    @OnClick({R.id.btn_next})
    void onClick(View v) {
        switch (v.getId()) {
            case R.id.btn_next://确认跟踪接口
                inventoryBySerialNoPresenter.confirmTracking();
                break;
        }
    }

    /**
     * 跳转序列号盘点页面
     */
    @Override
    public void nextStep() {
        Utils.start_Activity(InventoryBySerialNoActivity.this, InventoryBySerialNoSecondActivity.class,
                new BasicNameValuePair("countNo", getCountNo()),
                new BasicNameValuePair("locCode", getLocCode()));
    }

    @Override
    public String getCountNo() {
        return ed_countNo.getText().toString().trim();
    }

    @Override
    public String getLocCode() {
        return ed_locCode.getText().toString().trim();
    }

}
