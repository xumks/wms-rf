package com.jdkukarf.ui.activity.workbench.stock;

import android.text.TextUtils;
import android.view.KeyEvent;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.Button;
import android.widget.TextView;

import com.alibaba.fastjson.JSONObject;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.BaseViewHolder;
import com.jdkukarf.R;
import com.jdkukarf.model.base.BaseActivity;
import com.jdkukarf.model.entity.QueryTrayingResponseEntity;
import com.jdkukarf.model.util.Utils;
import com.jdkukarf.presenter.PalletMovePresenter;
import com.jdkukarf.view.IPalletMoveView;
import com.jdkukarf.view.IPalletMoveView;
import com.jdkukarf.widget.CleanEditText;

import java.util.ArrayList;
import java.util.List;

import androidx.annotation.NonNull;
import androidx.appcompat.widget.AppCompatTextView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import butterknife.BindView;
import butterknife.OnClick;

/**
 * Description:托盘移动
 */
public class PalletMoveActivity extends BaseActivity implements IPalletMoveView {

    @BindView(R.id.et_serial_no)
    CleanEditText etSerialNo; //序列号
    @BindView(R.id.et_pallet_code)
    CleanEditText etPalletCode; //托盘码
    @BindView(R.id.et_target_location)
    CleanEditText etTargetLocation; //目标库位
    @BindView(R.id.btn_query)
    Button btn_query;
    @BindView(R.id.btn_confirm)
    Button btn_confirm; //上架确认-按钮

    private PalletMovePresenter palletMovePresenter;

    @Override
    protected int initContentView() {
        return R.layout.activity_pallet_move;
    }

    @Override
    protected void initView() {
        setToolBarTitle(getString(R.string.TrayMovement));
        showList(null);
    }

    @Override
    protected void initData() {
        palletMovePresenter = new PalletMovePresenter(this);
    }

    @Override
    protected void setListener() {
        etSerialNo.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override
            public boolean onEditorAction(TextView textView, int i, KeyEvent keyEvent) {
                if (i == EditorInfo.IME_ACTION_UNSPECIFIED || i == EditorInfo.IME_ACTION_DONE) {
                    if (TextUtils.isEmpty(getSerialNo())) {
                        showMsg(R.string.ScanError);
                        return false;
                    }
                    etTargetLocation.requestFocus();
                    palletMovePresenter.queryTraying("",true,false);
                }
                return false;
            }
        });

        etPalletCode.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override
            public boolean onEditorAction(TextView textView, int i, KeyEvent keyEvent) {
                if (i == EditorInfo.IME_ACTION_UNSPECIFIED || i == EditorInfo.IME_ACTION_DONE) {
                    if (TextUtils.isEmpty(getPalletCode())) {
                        showMsg(R.string.FaultyTrayCodeIdentification);
                        return false;
                    }
                    etTargetLocation.requestFocus();
                    palletMovePresenter.queryTraying(getPalletCode(),false,false);
                }
                return false;
            }
        });

        etTargetLocation.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override
            public boolean onEditorAction(TextView textView, int i, KeyEvent keyEvent) {
                if (i == EditorInfo.IME_ACTION_UNSPECIFIED || i == EditorInfo.IME_ACTION_DONE) {
                    if (TextUtils.isEmpty(getTargetLocation())) {
                        showMsg(R.string.ScannedLocationError);
                        return false;
                    }
                    etTargetLocation.requestFocus();
                }
                return false;
            }
        });
    }

    @OnClick({R.id.btn_confirm,R.id.btn_query})
    void onClick(View v) {
        switch (v.getId()) {
            case R.id.btn_confirm://确认接口
                palletMovePresenter.updateLocStock();
                break;
            case R.id.btn_query://查看
                palletMovePresenter.queryTraying(getPalletCode(),false,true);
                break;
        }
    }

    @Override
    public String getSerialNo() {
        return etSerialNo.getText().toString().trim();
    }

    @Override
    public String getPalletCode() {
        return etPalletCode.getText().toString().trim();
    }

    @Override
    public String getTargetLocation() {
        return etTargetLocation.getText().toString().trim();
    }

    @Override
    public void setSerialNo(String serialNo) {
        etSerialNo.setText(serialNo);
    }

    @Override
    public void setPalletCode(String palletCode) {
        this.etPalletCode.setText(palletCode);
    }

    @Override
    public void cleanData() {
        etSerialNo.setText("");
        etPalletCode.setText("");
        etTargetLocation.setText("");
        showList(null);
    }

    @Override
    public void requestFocus() {
        etSerialNo.requestFocus();
    }

    @Override
    public void showList(QueryTrayingResponseEntity queryTrayingResponseEntity) {
        if (null == queryTrayingResponseEntity) {
            setPalletCode("");
        } else {
            setPalletCode(queryTrayingResponseEntity.getTrayCode());
        }
    }

    @Override
    public void goToDetailPallet(JSONObject jsonObject) {
        Utils.start_Activity(this, StockSearchDetailPalletActivity.class,
                Utils.getBasicNameValuePair("body", JSONObject.toJSONString(jsonObject)));
    }

}
