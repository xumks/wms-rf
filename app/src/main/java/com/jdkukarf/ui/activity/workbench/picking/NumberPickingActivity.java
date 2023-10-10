package com.jdkukarf.ui.activity.workbench.picking;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.KeyEvent;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.Button;
import android.widget.TextView;

import com.alibaba.fastjson.JSON;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.jdkukarf.R;
import com.jdkukarf.global.Constants;
import com.jdkukarf.model.base.BaseActivity;
import com.jdkukarf.model.entity.ItemEntity;
import com.jdkukarf.model.util.Utils;
import com.jdkukarf.presenter.NumberPickingPresenter;
import com.jdkukarf.view.INumberPickingView;
import com.jdkukarf.widget.CleanEditText;
import com.jdkukarf.widget.ListSelectDialog;

import java.util.List;

import butterknife.BindView;
import butterknife.OnClick;

/**
 * Created by 89005386 on 2019/1/7.
 * 序列号拣货页面
 */
public class NumberPickingActivity extends BaseActivity implements INumberPickingView {

    @BindView(R.id.tv_loadingPort)
    TextView tv_loadingPort;
    @BindView(R.id.ed_outBill)
    CleanEditText ed_outBill;//出库单号
    @BindView(R.id.ed_loadingNo)
    CleanEditText ed_loadingNo;//装载号
    @BindView(R.id.ed_waveNo)
    CleanEditText ed_waveNo;// 波次号
    @BindView(R.id.btn_confirm)
    Button btn_confirm;//确认装车口
    @BindView(R.id.btn_next)
    Button btn_next;//下一步

    private NumberPickingPresenter numberPickingPresenter;
    private List<ItemEntity> itemEntityList;
    private String body;
    private String loadPortCode;

    private BroadcastReceiver mBroadcastReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            String action = intent.getAction();
            if (action.equals(Constants.BROADCAST_ACTION)) {
                Bundle extras = intent.getExtras();
                if (extras != null) {
                    String message = extras.getString(Constants.BROADCAST_CODE);
                    if (message.contains("clean")) {
//                        cleanData();
                    }
                }
            }
        }

    };

    public void registerBoradcastReceiver() {
        IntentFilter myIntentFilter = new IntentFilter();
        myIntentFilter.addAction(Constants.BROADCAST_ACTION);
        //注册广播
        registerReceiver(mBroadcastReceiver, myIntentFilter);
    }

    @Override
    protected int initContentView() {
        return R.layout.activity_number_picking;
    }

    @Override
    protected void initView() {
        setToolBarTitle(getResources().getString(R.string.number_picking));

        getWindow().getDecorView().post(new Runnable() {
            public void run() {
                ed_loadingNo.requestFocus();
            }
        });
    }

    @Override
    protected void initData() {
        numberPickingPresenter = new NumberPickingPresenter(this);
        numberPickingPresenter.getWMSRF_RC_QuerySelectBox();
        registerBoradcastReceiver();
    }

    @Override
    protected void setListener() {
        //RF扫描调用事件
        ed_outBill.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override
            public boolean onEditorAction(TextView textView, int i, KeyEvent keyEvent) {
                if (i == EditorInfo.IME_ACTION_UNSPECIFIED || i == EditorInfo.IME_ACTION_DONE) {
                    ed_loadingNo.setText("");
                    startNumberPickingComfire();
                }
                return false;
            }
        });
        ed_loadingNo.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override
            public boolean onEditorAction(TextView textView, int i, KeyEvent keyEvent) {
                if (i == EditorInfo.IME_ACTION_UNSPECIFIED || i == EditorInfo.IME_ACTION_DONE) {
                    ed_outBill.setText("");
                    startNumberPickingComfire();
                }
                return false;
            }
        });

        // 扫描波次号
        ed_waveNo.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override
            public boolean onEditorAction(TextView textView, int i, KeyEvent keyEvent) {
                if (i == EditorInfo.IME_ACTION_UNSPECIFIED || i == EditorInfo.IME_ACTION_DONE) {
                    startNumberPickingComfire();
                }
                return false;
            }
        });
    }

    @OnClick({R.id.btn_confirm, R.id.btn_next, R.id.tv_loadingPort})
    void onClick(View v) {
        switch (v.getId()) {
            case R.id.btn_confirm://确认装车口
                numberPickingPresenter.getRfSaveLoadPort();
                break;
            case R.id.btn_next://下一步
                numberPickingPresenter.getWMSRF_PK_GetPick();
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
                dialog.dismiss();
            }
        });
        dialog.show();
    }

    @Override
    public String getOutBill() {
        return ed_outBill.getText().toString().trim();
    }

    @Override
    public String getLogisticNo() {
        return ed_loadingNo.getText().toString().trim();
    }

    @Override
    public String getLoadPort() {
        return loadPortCode;
    }

    @Override
    public String getWaveNo() {
        return ed_waveNo.getText().toString().trim();
    }

    @Override
    public void selectAll() {
        ed_outBill.postDelayed(new Runnable() {
            @Override
            public void run() {
                if (ed_outBill.hasFocus()) {
                    ed_outBill.clearFocus();
                    ed_outBill.requestFocus();
                } else {
                    ed_loadingNo.clearFocus();
                    ed_loadingNo.requestFocus();
                }
            }
        }, 200);
    }

    @Override
    public void setBody(String body) {
        if (itemEntityList == null || itemEntityList.size() == 0) {
            showMsg(R.string.PleaseContactAdministratorToConfigureLoadingDock);
            return;
        }
        this.body = body;
        String loadPort = JSON.parseObject(body).getString("loadPort");//装车口编码

        // 是否允许选择装车口
        String optional = JSON.parseObject(body).getString("optional");
        if (TextUtils.equals("Y", optional)) {
            setBtnNextEnable(true);
            setBtnConfirmEnable(false);
        } else {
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
        }

        if (!TextUtils.isEmpty(body)) {
            Constants.BIGDATA = body;
            Utils.start_Activity(this, NumberPickingComfireActivity.class,
                    Utils.getBasicNameValuePair("outBill", getOutBill()),
                    Utils.getBasicNameValuePair("waveNo", getWaveNo()),
                    Utils.getBasicNameValuePair("logisticNo", getLogisticNo()));
            ed_loadingNo.requestFocus();
        }
    }

    @Override
    public void setItemData(List<ItemEntity> itemEntity) {
        itemEntityList = itemEntity;
        if (itemEntityList == null || itemEntityList.size() == 0) {
            showMsg(R.string.FailedToRetrieveLoadingDockInformation);
        }
    }

    @Override
    public void setBtnNextEnable(boolean b) {
        btn_next.setEnabled(b);
    }

    @Override
    public void setBtnConfirmEnable(boolean b) {
        tv_loadingPort.setEnabled(b);
        btn_confirm.setEnabled(b);
    }

    public void startNumberPickingComfire() {

        numberPickingPresenter.getWMSRF_PK_GetPick();

    }

    private void cleanData(){
        ed_outBill.setText("");
        ed_loadingNo.setText("");
        tv_loadingPort.setText(getString(R.string.SelectLoadingDock));
        setBtnNextEnable(false);
        setBtnConfirmEnable(true);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (mBroadcastReceiver != null) {
            unregisterReceiver(mBroadcastReceiver);
        }
    }
}