package com.jdkukarf.ui.activity.workbench.goods;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.widget.Button;

import com.jakewharton.rxbinding2.view.RxView;
import com.jdkukarf.R;
import com.jdkukarf.global.Constants;
import com.jdkukarf.model.base.BaseActivity;
import com.jdkukarf.model.util.Utils;
import com.jdkukarf.presenter.LoadingGoodsPresenter;
import com.jdkukarf.view.ILoadingGoodsView;
import com.jdkukarf.widget.CleanEditText;

import java.util.concurrent.TimeUnit;

import butterknife.BindView;
import io.reactivex.functions.Consumer;

/**
 * Author: Jimmy Zhou
 * Date:   2019/04/18
 * Description:扫描装载号收货
 */
public class LoadingGoodsActivity extends BaseActivity implements ILoadingGoodsView {

    @BindView(R.id.ed_loadingNo)
    CleanEditText ed_loadingNo;
    // 装车号
    @BindView(R.id.ed_ldNo)
    CleanEditText ed_ldNo;
    @BindView(R.id.btn_next)
    Button btn_next;
    @BindView(R.id.ed_location)
    CleanEditText ed_location;
    @BindView(R.id.btn_location)
    Button btn_location;
    @BindView(R.id.btn_goods)
    Button btn_goods;
    private LoadingGoodsPresenter loadingGoodsPresenter;

    @Override
    public boolean isPlaySoundPool() {
        return true;
    }

    @Override
    protected int initContentView() {
        return R.layout.activity_loading_goods;
    }

    @Override
    protected void initView() {
        setToolBarTitle(getString(R.string.ReceiveTransfer));
        getWindow().getDecorView().post(new Runnable() {
            public void run() {
                ed_ldNo.clearFocus();
                ed_ldNo.requestFocus();
            }
        });
    }

    @Override
    protected void initData() {
        loadingGoodsPresenter = new LoadingGoodsPresenter(this);
    }

    @SuppressLint("CheckResult")
    @Override
    protected void setListener() {
        RxView.clicks(btn_next)
                .throttleFirst(1, TimeUnit.SECONDS)
                .subscribe(new Consumer<Object>() {
                    @Override
                    public void accept(Object o) throws Exception {
                        loadingGoodsPresenter.getRfScanLoad();
                    }
                });

        RxView.clicks(btn_goods)
                .throttleFirst(1, TimeUnit.SECONDS)
                .subscribe(new Consumer<Object>() {
                    @Override
                    public void accept(Object o) throws Exception {
                        loadingGoodsPresenter.getRfReceiveByOne();
                    }
                });

        RxView.clicks(btn_location)
                .throttleFirst(1, TimeUnit.SECONDS)
                .subscribe(new Consumer<Object>() {
                    @Override
                    public void accept(Object o) throws Exception {
                        Utils.start_ActivityForResult(LoadingGoodsActivity.this, NoSingleBlindSelectActivity.class,
                                Constants.LOCATION_CODE,
                                Utils.getBasicNameValuePair("title", getString(R.string.SelectLocation)),
                                Utils.getBasicNameValuePair("locType", "TS"));
                    }
                });
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (data != null) {
            switch (requestCode) {
                case Constants.LOCATION_CODE:
                    ed_location.setText(data.getStringExtra("item"));
                    break;
            }
        }
    }

    @Override
    public String getLogisticNo() {
        return ed_loadingNo.getText().toString().trim();
    }

    @Override
    public String getLocCode() {
        return ed_location.getText().toString().trim();
    }

    // 获取装车号
    @Override
    public String getLdNo() {
        return ed_ldNo.getText().toString().trim();
    }

    @Override
    public void startLoadingGoodsDetail(String asnDetails) {
        Utils.start_Activity(this, LoadingGoodsDetailActivity.class,
                Utils.getBasicNameValuePair("logisticNo", getLogisticNo()),
                Utils.getBasicNameValuePair("asnDetails", asnDetails),
                Utils.getBasicNameValuePair("ldNo", getLdNo())
        );
    }

    @Override
    public void cleanView() {
        ed_loadingNo.setText("");
        ed_location.setText("");
        ed_loadingNo.requestFocus();
    }

}
