package com.jdkukarf.ui.activity.workbench.move;

import android.text.TextUtils;
import android.view.KeyEvent;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.TextView;

import com.alibaba.fastjson.JSON;
import com.jdkukarf.R;
import com.jdkukarf.model.base.BaseActivity;
import com.jdkukarf.model.entity.TransferDetailEntity;
import com.jdkukarf.model.util.Utils;
import com.jdkukarf.presenter.TransferEntireLocPresenter;
import com.jdkukarf.view.ITransferEntireLocView;
import com.jdkukarf.widget.CleanEditText;

import org.apache.http.message.BasicNameValuePair;

import java.util.List;

import butterknife.BindView;
import butterknife.OnClick;

/**
 * Author: Jimmy Zhou
 * Date:   2019/01/06
 * Description:整库位移库
 */
public class TransferEntireLocActivity extends BaseActivity implements ITransferEntireLocView {

    @BindView(R.id.fmLoc)
    CleanEditText fmLoc;
    @BindView(R.id.toLoc)
    CleanEditText toLoc;

    private TransferEntireLocPresenter transferEntireLocPresenter;
    List<TransferDetailEntity> detailEntityList;

    @Override
    protected int initContentView() {
        return R.layout.activity_transfer_entire_loc;
    }

    @Override
    protected void initView() {
        setToolBarTitle(getString(R.string.EntireLocationTransfer));
    }

    @Override
    protected void initData() {
        transferEntireLocPresenter = new TransferEntireLocPresenter(this);
    }

    @Override
    protected void setListener() {
        fmLoc.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override
            public boolean onEditorAction(TextView textView, int i, KeyEvent keyEvent) {
                if (i == EditorInfo.IME_ACTION_UNSPECIFIED || i == EditorInfo.IME_ACTION_DONE) {
                    if (TextUtils.isEmpty(fmLoc.getText().toString().trim())) {
                        showMsg(R.string.PleaseScanOrEnterSourceLocation);
                        return false;
                    }
                    toLoc.requestFocus();
                    transferEntireLocPresenter.queryMovement(false);
                }
                return false;
            }
        });
    }

    @OnClick({R.id.btn_queryMovement, R.id.btn_confirm})
    void onClick(View v) {
        switch (v.getId()) {
            case R.id.btn_queryMovement://根据库位号查询商品
                if (fmLoc.getText().toString().trim().isEmpty()) {
                    showMsg(R.string.PleaseScanOrEnterSourceLocation);
                    return;
                }
                transferEntireLocPresenter.queryMovement(true);
                break;
            case R.id.btn_confirm://确认移动
                if (fmLoc.getText().toString().trim().isEmpty()) {
                    showMsg(R.string.PleaseScanOrEnterSourceLocation);
                    return;
                }
                if (toLoc.getText().toString().trim().isEmpty()) {
                    showMsg(R.string.PleaseScanOrEnterTargetLocation);
                    return;
                }

                if (null == detailEntityList || detailEntityList.size() == 0) {
                    transferEntireLocPresenter.queryMovement(false);
                    showMsg(R.string.ConfirmSourceLocation);
                    return;
                } else {
                    transferEntireLocPresenter.saveMovement(detailEntityList);
                }
                break;
        }
    }

    /**
     * 跳转商品详情页面
     */
    @Override
    public void goToLocDetail(List<TransferDetailEntity> detailEntityList) {
        BasicNameValuePair pair = new BasicNameValuePair("data", JSON.toJSONString(detailEntityList));
        Utils.start_ActivityForResult(TransferEntireLocActivity.this, TransferEntireLocDetailActivity.class, 101, pair);
    }

    @Override
    public void setDetailEntityList(List<TransferDetailEntity> detailEntityList) {
        this.detailEntityList = detailEntityList;
    }

    @Override
    public String getFmLoc() {
        return fmLoc.getText().toString().trim();
    }

    @Override
    public String getToLoc() {
        return toLoc.getText().toString().trim();
    }

    @Override
    public void cleanData() {
        fmLoc.setText("");
        toLoc.setText("");
    }
}
