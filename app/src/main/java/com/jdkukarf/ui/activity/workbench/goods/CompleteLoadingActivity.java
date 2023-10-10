package com.jdkukarf.ui.activity.workbench.goods;

import android.annotation.SuppressLint;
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
import com.jakewharton.rxbinding2.view.RxView;
import com.jdkukarf.R;
import com.jdkukarf.global.Constants;
import com.jdkukarf.model.base.BaseActivity;
import com.jdkukarf.model.entity.CompleteLoadingEntity;
import com.jdkukarf.model.entity.ItemEntity;
import com.jdkukarf.model.util.Utils;
import com.jdkukarf.presenter.CompleteLoadingPresenter;
import com.jdkukarf.ui.activity.workbench.delivery.DeliverSapBlindActivity;
import com.jdkukarf.view.ICompleteLoadView;
import com.jdkukarf.widget.CleanEditText;
import com.jdkukarf.widget.ListSelectDialog;

import org.apache.http.message.BasicNameValuePair;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

import butterknife.BindView;
import butterknife.OnClick;
import io.reactivex.functions.Consumer;

public class CompleteLoadingActivity extends BaseActivity implements ICompleteLoadView {
    // 调入仓库
    @BindView(R.id.tv_trwh)
    TextView tv_trwh;
    // 车牌号
    @BindView(R.id.ed_carNo)
    CleanEditText ed_carNo;
    // 下一步
    @BindView(R.id.btn_next)
    Button btn_next;

    private CompleteLoadingPresenter completeLoadingPresenter;
    private List<ItemEntity> moveInWhList = new ArrayList<ItemEntity>();
    private String moveInWhCode = "";
    private CompleteLoadingEntity completeLoadingEntity = new CompleteLoadingEntity();
    private String loadNo = "";

    private BroadcastReceiver mBroadcastReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            String action = intent.getAction();
            if (action.equals(Constants.BROADCAST_ACTION)) {
                Bundle extras = intent.getExtras();
                if (extras != null) {
                    String message = extras.getString(Constants.BROADCAST_CODE);
                    if (message.contains("clean")) {
                        cleanData();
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
        return R.layout.complete_order_loading;
    }

    @Override
    public void initView() {
        setToolBarTitle(getString(R.string.StartLoadingAfterCompletion));

        //车牌号获取焦点
        getWindow().getDecorView().post(new Runnable() {
            public void run() {
                ed_carNo.requestFocus();
            }
        });
    }

    @Override
    protected void initData() {
        completeLoadingPresenter = new CompleteLoadingPresenter(this);
        // 获取调入仓库下拉框数据
        completeLoadingPresenter.getSelectBox();

        registerBoradcastReceiver();
    }

    @SuppressLint("CheckResult")
    @Override
    protected void setListener() {
        //车牌号 RF扫描调用事件
        ed_carNo.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override
            public boolean onEditorAction(TextView textView, int i, KeyEvent keyEvent) {
                if (i == EditorInfo.IME_ACTION_UNSPECIFIED || i == EditorInfo.IME_ACTION_DONE) {
                }
                return false;
            }
        });

        RxView.clicks(tv_trwh)
                .throttleFirst(300, TimeUnit.MILLISECONDS)
                .subscribe(new Consumer<Object>() {
                    @Override
                    public void accept(Object o) throws Exception {
                        showListSelectDialog(moveInWhList);
                        btn_next.setEnabled(true);
                    }
                });

        RxView.clicks(btn_next)
                .throttleFirst(1, TimeUnit.SECONDS)
                .subscribe(new Consumer<Object>() {
                    @Override
                    public void accept(Object o) throws Exception {
                        String carNo = getCarNo();

                        if (TextUtils.isEmpty(carNo)) {
                            Utils.showLongToast(getApplicationContext(), getString(R.string.PleaseEnterLicensePlate));
                            return;
                        }

                        // 调后端接口，生成header信息
                        completeLoadingPresenter.nextStep();
                    }
                });
    }

    @Override
    public void openConfirmActivity() {
        completeLoadingEntity.setLoadNo(this.getLoadNo());

        Utils.start_Activity(this, CompleteLoadingConfirmActivity.class, new BasicNameValuePair("inParam", JSON.toJSONString(completeLoadingEntity)));
    }

    @Override
    public void initSelectData(ArrayList<ItemEntity> itemEntityList) {
        ArrayList<ItemEntity> list = new ArrayList<>();
        // 获取当前仓库
        String defaultWareHouseId = Utils.getDefaultWareHouseId(CompleteLoadingActivity.this);
        String[] orgIdAndWareHouseId = defaultWareHouseId.split("_");
        if (orgIdAndWareHouseId != null && orgIdAndWareHouseId.length > 0) {
            String userOrgId = orgIdAndWareHouseId[0];
            for (ItemEntity itemEntity : itemEntityList) {
                String code = itemEntity.getCode();
                String[] codes = code.split("_");
                if (code != null && codes.length > 0) {
                    String inOrg = codes[0];
                    if (userOrgId.equals(inOrg)) {
                        list.add(itemEntity);
                    }
                }
            }

            moveInWhList = list;
            return;
        }

        moveInWhList = itemEntityList;
    }

    @Override
    public void setBody(String body) {
        if (!TextUtils.isEmpty(body)) {
            Constants.BIGDATA = body;
            Utils.start_Activity(this, CompleteLoadingActivity.class);
        }
    }

    // 选择调入仓库
    public void showListSelectDialog(final List<ItemEntity> itemEntityList) {
        final ListSelectDialog dialog = new ListSelectDialog(this, getString(R.string.SelectInboundWarehouse), itemEntityList);
        dialog.setCanceledOnTouchOutside(false);
        dialog.setItemClickListener(new BaseQuickAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(BaseQuickAdapter adapter, View view, int position) {
                if (itemEntityList.get(position).getCode().lastIndexOf("_") == -1) {
                    showMsg(R.string.SAPInventoryLocationConfigurationError);
                } else {
                    tv_trwh.setText(itemEntityList.get(position).getTitle());
                    moveInWhCode = itemEntityList.get(position).getCode();
                }
                dialog.dismiss();
            }
        });
        dialog.show();
    }

    // 使车牌号框聚焦
    @Override
    public void requestCarNoFocus() {
        ed_carNo.postDelayed(new Runnable() {
            @Override
            public void run() {
                ed_carNo.clearFocus();
                ed_carNo.requestFocus();
            }
        }, 200);
    }

    // 获取车牌号
    @Override
    public String getCarNo() {
        return ed_carNo.getText().toString().trim();
    }

    @Override
    public String getMoveInWhCode() {
        return this.moveInWhCode;
    }

    @Override
    public void setLoadNo(String loadNo) {
        this.loadNo = loadNo;
    }

    @Override
    public String getLoadNo() {
        return this.loadNo;
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (mBroadcastReceiver != null) {
            unregisterReceiver(mBroadcastReceiver);
        }
    }

    public void cleanData() {
        moveInWhCode = "";
        completeLoadingEntity = new CompleteLoadingEntity();
        loadNo = "";
        tv_trwh.setText("");
        ed_carNo.setText("");
    }
}
