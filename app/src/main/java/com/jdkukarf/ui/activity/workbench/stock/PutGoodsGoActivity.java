package com.jdkukarf.ui.activity.workbench.stock;

import android.content.DialogInterface;
import android.content.Intent;
import android.text.TextUtils;
import android.view.KeyEvent;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.Button;
import android.widget.TextView;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.jdkukarf.R;
import com.jdkukarf.global.App;
import com.jdkukarf.model.base.BaseActivity;
import com.jdkukarf.model.entity.ItemEntity;
import com.jdkukarf.model.entity.QueryTrayingResponseEntity;
import com.jdkukarf.model.util.Utils;
import com.jdkukarf.presenter.PutGoodsGoPresenter;
import com.jdkukarf.ui.activity.login.LoginActivity;
import com.jdkukarf.view.IPutGoodsGoView;
import com.jdkukarf.widget.CleanEditText;
import com.jdkukarf.widget.ListSelectDialog;

import java.util.List;

import butterknife.BindView;
import butterknife.OnClick;

/**
 * Description:托盘移动
 */
public class PutGoodsGoActivity extends BaseActivity implements IPutGoodsGoView {

    @BindView(R.id.et_book_order)
    CleanEditText etBookOrder; //
    @BindView(R.id.tv_loadingPort)
    TextView tv_loadingPort;
    @BindView(R.id.btn_clean)
    Button btn_clean;
    @BindView(R.id.btn_confirm)
    Button btn_confirm; //上架确认-按钮

    private List<ItemEntity> itemEntityList;
    private String body;
    private String loadPortCode;
    private PutGoodsGoPresenter putGoodsGoPresenter;
    private String loadPortName;

    @Override
    protected int initContentView() {
        return R.layout.activity_put_goos_go;
    }

    @Override
    protected void initView() {
        setToolBarTitle(getString(R.string.LoadingDownstairs));
        showList(null);

        if (App.isDebug) {
            etBookOrder.setText("20210923004");
        }
    }

    @Override
    protected void initData() {
        putGoodsGoPresenter = new PutGoodsGoPresenter(this, this);
        putGoodsGoPresenter.getWMSRF_RC_QuerySelectBox();
    }

    @Override
    protected void setListener() {

        etBookOrder.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override
            public boolean onEditorAction(TextView textView, int i, KeyEvent keyEvent) {
                if (i == EditorInfo.IME_ACTION_UNSPECIFIED || i == EditorInfo.IME_ACTION_DONE) {
                    if (TextUtils.isEmpty(getPalletCode())) {
                        showMsg(R.string.InvalidBookingNumber);
                        return false;
                    }
                    tv_loadingPort.requestFocus();
                    putGoodsGoPresenter.rfQueryLoadOrder(PutGoodsGoActivity.this, false, false);
                }
                return false;
            }
        });

        tv_loadingPort.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override
            public boolean onEditorAction(TextView textView, int i, KeyEvent keyEvent) {
                if (i == EditorInfo.IME_ACTION_UNSPECIFIED || i == EditorInfo.IME_ACTION_DONE) {
                    if (TextUtils.isEmpty(getLoadPort())) {
                        showMsg(R.string.InvalidLoadingDock);
                        return false;
                    }
                    tv_loadingPort.requestFocus();
                }
                return false;
            }
        });
    }

    @OnClick({R.id.btn_confirm, R.id.btn_clean, R.id.tv_loadingPort})
    void onClick(View v) {
        switch (v.getId()) {
            case R.id.btn_confirm://确认接口
//                putGoodsGoPresenter.updateLocStock();
                putGoodsGoPresenter.queryTraying(PutGoodsGoActivity.this, false, true);
                break;
            case R.id.btn_clean://
                etBookOrder.setText("");
                break;
            case R.id.tv_loadingPort://装车口
                if (itemEntityList == null || itemEntityList.size() == 0) {
                    showMsg(R.string.FailedToRetrieveLoadingDockInformation);
                } else {
                    showListSelectDialog();
                }
                break;
        }
    }

    public void showListSelectDialog() {
        final ListSelectDialog dialog = new ListSelectDialog(this, getString(R.string.SelectLoadingDock2), itemEntityList);
        dialog.setCanceledOnTouchOutside(false);
        dialog.setItemClickListener(new BaseQuickAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(BaseQuickAdapter adapter, View view, int position) {
                tv_loadingPort.setText(itemEntityList.get(position).getName());
                loadPortCode = itemEntityList.get(position).getCode();
                loadPortName = itemEntityList.get(position).getName();
                dialog.dismiss();
            }
        });
        dialog.show();
    }

    @Override
    public String getPalletCode() {
        return etBookOrder.getText().toString().trim();
    }

    @Override
    public String getLoadPort() {
        return loadPortCode;
    }

    @Override
    public void setPalletCode(String palletCode) {
        this.etBookOrder.setText(palletCode);
    }

    @Override
    public void setLoadPort(String loadPort) {
        this.tv_loadingPort.setText(loadPort);
    }

    @Override
    public void setBody(String body) {
        if (itemEntityList == null || itemEntityList.size() == 0) {
            showMsg(R.string.PleaseContactAdministratorToConfigureLoadingDock);
            return;
        }
        this.body = body;
        String loadPort = JSON.parseObject(body).getString("loadPort");//装车口编码
        if (!TextUtils.isEmpty(loadPort)) {
            setBtnNextEnable(true);
            setBtnConfirmEnable(true);
            String temp = loadPort;
            for (ItemEntity itemEntity : itemEntityList) {
                if (itemEntity.getCode().equals(loadPort)) {
                    temp = itemEntity.getName();
                    loadPortCode = itemEntity.getCode();
                    break;
                }
            }
            tv_loadingPort.setText(temp);
            loadPortCode = loadPort;
        } else {
            showMsg(R.string.SelectLoadingDock);
            tv_loadingPort.setText(getString(R.string.SelectLoadingDock));
            setBtnNextEnable(false);
            setBtnConfirmEnable(true);
            return;
        }
//        if (!TextUtils.isEmpty(body)) {
//            Constants.BIGDATA = body;
//            Utils.start_Activity(this, NumberPickingComfireActivity.class,
//                    Utils.getBasicNameValuePair("outBill", getOutBill()),
//                    Utils.getBasicNameValuePair("logisticNo", getLogisticNo()));
//            ed_loadingNo.requestFocus();
//        }
    }


    @Override
    public void comfire(int id, DialogInterface dialog) {
        Intent intent = new Intent(this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        this.startActivity(intent);
        dialog.dismiss();
    }

    @Override
    public void setBtnNextEnable(boolean b) {
        btn_confirm.setEnabled(b);
    }

    @Override
    public void setBtnConfirmEnable(boolean b) {
        tv_loadingPort.setEnabled(b);
        btn_confirm.setEnabled(b);
    }

    @Override
    public String getLoadPortName() {
        return loadPortName;
    }

    @Override
    public void setItemData(List<ItemEntity> itemEntity) {
        itemEntityList = itemEntity;
        if (itemEntityList == null || itemEntityList.size() == 0) {
            showMsg(R.string.FailedToRetrieveLoadingDockInformation);
        }
    }

    @Override
    public void cleanData() {
        etBookOrder.setText("");
        tv_loadingPort.setText("");
        showList(null);
    }

    @Override
    public void requestFocus() {
        etBookOrder.requestFocus();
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
