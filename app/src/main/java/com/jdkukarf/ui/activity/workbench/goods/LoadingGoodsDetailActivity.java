package com.jdkukarf.ui.activity.workbench.goods;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.text.TextUtils;
import android.view.KeyEvent;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.TextView;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.jakewharton.rxbinding2.view.RxView;
import com.jdkukarf.R;
import com.jdkukarf.global.Constants;
import com.jdkukarf.model.base.BaseActivity;
import com.jdkukarf.model.entity.AsnDetailsEntity;
import com.jdkukarf.model.entity.SerialDetailEntity;
import com.jdkukarf.model.entity.SerialDetailNewEntity;
import com.jdkukarf.model.entity.SkuDetailEntity;
import com.jdkukarf.model.util.ArithUtil;
import com.jdkukarf.model.util.Utils;
import com.jdkukarf.presenter.LoadingGoodsDetailPresenter;
import com.jdkukarf.ui.adapter.Adapter_ReceiveGood_Add;
import com.jdkukarf.view.ILoadingGoodsDetailView;
import com.jdkukarf.widget.CleanEditText;

import org.apache.http.message.BasicNameValuePair;

import java.util.List;
import java.util.concurrent.TimeUnit;

import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import butterknife.BindView;
import butterknife.OnClick;
import io.reactivex.functions.Consumer;

/**
 * Author: Jimmy Zhou
 * Date:   2019/04/18
 * Description:扫描调拨收货--详情页
 */
public class LoadingGoodsDetailActivity extends BaseActivity implements ILoadingGoodsDetailView {

    @BindView(R.id.ed_serialNunber)
    CleanEditText ed_serialNunber;
    @BindView(R.id.btn_serial)
    Button btn_serial;
    @BindView(R.id.cb_serialRemove)
    CheckBox cb_serialRemove;
    @BindView(R.id.recyclerview)
    RecyclerView mRecyclerView;
    @BindView(R.id.tv_serialNumber)
    TextView tv_serialNumber;
    @BindView(R.id.ed_location)
    CleanEditText ed_location;
    @BindView(R.id.btn_query)
    Button btn_query;
    @BindView(R.id.btn_confirm)
    Button btn_confirm;
    // 装车数
    @BindView(R.id.serialNoQty)
    CleanEditText serialNoQty;

    private Adapter_ReceiveGood_Add adapter;
    private LoadingGoodsDetailPresenter loadingGoodsDetailPresenter;
    private List<AsnDetailsEntity> asnDetails;

    @Override
    public boolean isPlaySoundPool() {
        return true;
    }

    @Override
    protected int initContentView() {
        return R.layout.activity_loading_goods_detail;
    }

    @Override
    protected void initView() {
        setToolBarTitle(getString(R.string.TransferReceiveDetails));
        getWindow().getDecorView().post(new Runnable() {
            public void run() {
                ed_serialNunber.clearFocus();
                ed_serialNunber.requestFocus();
            }
        });
        adapter = new Adapter_ReceiveGood_Add(this);
        mRecyclerView.setAdapter(adapter);
        GridLayoutManager layoutManager = new GridLayoutManager(this, 1);
//        layoutManager.setOrientation(LinearLayoutManager.HORIZONTAL);//设置左右划
        mRecyclerView.setLayoutManager(layoutManager);
    }

    @Override
    protected void initData() {
        loadingGoodsDetailPresenter = new LoadingGoodsDetailPresenter(this);
        asnDetails = JSON.parseArray(getAsnDetails(), AsnDetailsEntity.class);
    }

    @SuppressLint("CheckResult")
    @Override
    protected void setListener() {
        ed_serialNunber.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override
            public boolean onEditorAction(TextView textView, int i, KeyEvent keyEvent) {
                if (i == EditorInfo.IME_ACTION_UNSPECIFIED || i == EditorInfo.IME_ACTION_DONE) {
                    setAdapterData();
                }
                return false;
            }
        });
        adapter.setOnItemChildClickListener(new BaseQuickAdapter.OnItemChildClickListener() {
            @Override
            public void onItemChildClick(BaseQuickAdapter adapter, View view, int position) {
                try {
                    for (AsnDetailsEntity item : asnDetails) {
                        if (adapter.getItem(position) instanceof SerialDetailEntity) {
                            if (item.getDef4().equals(((SerialDetailEntity) adapter.getItem(position)).getDef4())) {
                                item.setQty(item.getQty() + ((SerialDetailEntity) adapter.getItem(position)).getQty());
                                break;
                            }
                        }
                    }
                    adapter.remove(position);
                    tv_serialNumber.setText("" + adapter.getData().size());
                } catch (Exception e) {
                    showMsg(R.string.DeleteError);
                    return;
                }
            }
        });
        RxView.clicks(btn_confirm)
                .throttleFirst(1, TimeUnit.SECONDS)
                .subscribe(new Consumer<Object>() {
                    @Override
                    public void accept(Object o) throws Exception {
                        loadingGoodsDetailPresenter.getRfReceiveByLoad();
                    }
                });
    }

    @OnClick({R.id.btn_serial, R.id.btn_query, R.id.btn_location})
    void onClick(View v) {
        switch (v.getId()) {
            case R.id.btn_serial:
                setAdapterData();
                break;
            case R.id.btn_query:
                if (TextUtils.isEmpty(getAsnDetails())) {
                    showMsg(R.string.NoItemsToView);
                    playErrorSoundPool();
                    return;
                }
                Utils.start_Activity(this, LoadingGoodsQueryActivity.class,
                        new BasicNameValuePair("asnDetails", JSON.toJSONString(asnDetails)));
                break;
            case R.id.btn_location:
                Utils.start_ActivityForResult(this, NoSingleBlindSelectActivity.class, Constants.LOCATION_CODE,
                        Utils.getBasicNameValuePair("title", getString(R.string.SelectLocation)),
                        Utils.getBasicNameValuePair("locType", "TS"));
        }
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

    private void setAdapterData() {
        ed_serialNunber.postDelayed(new Runnable() {
            @Override
            public void run() {
                ed_serialNunber.clearFocus();
                ed_serialNunber.requestFocus();
            }
        }, 200);
        if (TextUtils.isEmpty(getSerialNo())) {
            showMsg(R.string.PleaseScanOrEnterSerialNumber);
            playErrorSoundPool();
            return;
        }
        if (cb_serialRemove.isChecked()) {
            for (int i = 0; i < adapter.getData().size(); i++) {
                if (adapter.getItem(i) instanceof SerialDetailEntity) {
                    if (Utils.getSerialNum(getSerialNo()).equals(((SerialDetailEntity) adapter.getItem(i)).getSerialNo())) {
                        for (AsnDetailsEntity item : asnDetails) {
                            if (item.getDef4().equals(((SerialDetailEntity) adapter.getItem(i)).getDef4())) {
                                item.setQty(item.getQty() + ((SerialDetailEntity) adapter.getItem(i)).getQty());
                                break;
                            }
                        }
                        adapter.remove(i);
                        ed_serialNunber.setText("");
                        tv_serialNumber.setText("" + adapter.getData().size());
                        playSuccessfulSoundPool();
                        return;
                    }
                }
            }
            showMsg(R.string.SerialNumberNotAddedToList);
            playErrorSoundPool();
        } else {
            for (Object item : adapter.getData()) {
                if (item instanceof SerialDetailEntity) {
                    if (Utils.getSerialNum(getSerialNo()).equals(((SerialDetailEntity) item).getSerialNo())) {
                        showMsg(R.string.SerialNumberExistsInList);
                        playErrorSoundPool();
                        return;
                    }
                }
            }
            loadingGoodsDetailPresenter.getRfScanSerialByLoad();
        }
    }

    public String getAsnDetails() {
        return getIntent().getStringExtra("asnDetails");
    }

    @Override
    public String getLogisticNo() {
        return getIntent().getStringExtra("logisticNo");
    }

    // 获取上个页面传过来的装车号
    @Override
    public String getLdNo() {
        return getIntent().getStringExtra("ldNo");
    }

    // 获取装车数
    @Override
    public String getQty() {
        return serialNoQty.getText().toString().trim();
    }

    // 获取装车数
    @Override
    public void setQty(Integer qty) {
        serialNoQty.setText(qty + "");
    }

    @Override
    public void enableQty(){
        serialNoQty.setEnabled(true);
    }

    @Override
    public void disableQty(){
        serialNoQty.setEnabled(false);
    }

    // 收货数框是否可用状态
    @Override
    public boolean getQtyIsEnable(){
        return serialNoQty.isEnabled();
    }


    @Override
    public String getLocCode() {
        return ed_location.getText().toString().trim();
    }

    @Override
    public String getSerialNo() {
        return ed_serialNunber.getText().toString().trim();
    }

    @Override
    public List<Object> getAdapterData() {
        return adapter.getData();
    }

    public Double getAdaptSumQty() {
        Double sumQty = 0d;
        List<Object> list = adapter.getData();
        if (list != null && list.size() > 0) {
            for (int i = 0; i < list.size(); i++) {
                JSONObject jsonObject = JSON.parseObject(JSON.toJSONString(list.get(i)));
                sumQty = ArithUtil.add(sumQty, jsonObject.getDouble("qty"));
            }
        }

        return sumQty;
    }

    @Override
    public void addAdapterData(SkuDetailEntity skuDetailEntity) {
        playSuccessfulSoundPool();
        adapter.addData(skuDetailEntity);
        tv_serialNumber.setText("" + getAdaptSumQty());
        for (AsnDetailsEntity item : asnDetails) {
            if (item.getDef4().equals(skuDetailEntity.getSkuCode()) && item.getQty() > 0) {
                item.setQty(item.getQty() - skuDetailEntity.getQty());
                if (item.getQty() < 0) {
                    showMsg(R.string.SufficientQuantity);
                    playErrorSoundPool();
                    return;
                }
                return;
            }
        }

        serialNoQty.setText("1");
    }

    @Override
    public void addAdapterData(SerialDetailEntity serialDetail) {
        playSuccessfulSoundPool();
        serialDetail.setLotNum(Utils.getLotNum(getSerialNo()));
        if (getSerialNo().contains("(03)")) {
            serialDetail.setQty(Utils.getGoodsQuantity(getSerialNo()));
        } else {
            serialDetail.setQty(1);
        }

        if (serialDetail.getQty() <= 0) {
            serialDetail.setQty(1);
        }

        adapter.addData(serialDetail);
        tv_serialNumber.setText("" + adapter.getData().size());
        for (AsnDetailsEntity item : asnDetails) {
            if (item.getDef4().equals(serialDetail.getDef4()) && item.getQty() > 0) {
                item.setQty(item.getQty() - serialDetail.getQty());
                if (item.getQty() < 0) {
                    showMsg(R.string.SufficientQuantity);
                    playErrorSoundPool();
                    return;
                }
                return;
            }
        }
    }

}
