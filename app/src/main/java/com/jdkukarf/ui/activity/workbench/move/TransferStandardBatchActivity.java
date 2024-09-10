package com.jdkukarf.ui.activity.workbench.move;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.text.TextUtils;
import android.view.KeyEvent;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.Button;
import android.widget.TextView;

import com.alibaba.fastjson.JSON;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.jdkukarf.R;
import com.jdkukarf.model.base.BaseActivity;
import com.jdkukarf.model.entity.SkuDetailResponseEntity;
import com.jdkukarf.model.entity.SkuDetailsEntity;
import com.jdkukarf.model.util.Utils;
import com.jdkukarf.presenter.TransferStandardBatchPresenter;
import com.jdkukarf.ui.adapter.Adapter_Move;
import com.jdkukarf.view.ITransferStandardBatchView;
import com.jdkukarf.widget.CleanEditText;

import org.apache.http.message.BasicNameValuePair;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import butterknife.BindView;
import butterknife.OnClick;

/**
 * Author: Jimmy Zhou
 * Date:   2019/05/17
 * Description:标准批量移库
 */
public class TransferStandardBatchActivity extends BaseActivity implements ITransferStandardBatchView {

    @BindView(R.id.ed_fmLoc)
    CleanEditText ed_fmLoc;//源库位
    @BindView(R.id.ed_skuName)
    CleanEditText ed_skuName;//商品名称
    @BindView(R.id.ed_toQtyUom)
    CleanEditText ed_toQtyUom;//移动数
    @BindView(R.id.ed_toLoc)
    CleanEditText ed_toLoc;//目标库位
    @BindView(R.id.recyclerview)
    RecyclerView mRecyclerView;
    @BindView(R.id.btn_skuName)
    Button btn_skuName;//商品选择
    @BindView(R.id.btn_number)
    Button btn_number;//确认数量
    @BindView(R.id.btn_confirm)
    Button btn_confirm;//确认移动

    private TransferStandardBatchPresenter transferStandardBatchPresenter;
    private Map<String, SkuDetailResponseEntity> skuDetailResponse = new HashMap<>();//扫描过二维码的所有商品
    private List<SkuDetailResponseEntity> moreOwnerResponse = new ArrayList<>();//商品编码相同，货主不同的商品
    private SkuDetailResponseEntity skuDetail;
    private double sumQtyUom = 0;
    private Adapter_Move adapter_move;
    private GridLayoutManager layoutManager;
    private List<SkuDetailResponseEntity> SkuDetailResponse;
    private boolean isLocal = false;

    @Override
    protected int initContentView() {
        return R.layout.activity_transfer_standard_batch;
    }

    @Override
    protected void initView() {
        setToolBarTitle(getString(R.string.StandardBatchTransfer));

        adapter_move = new Adapter_Move(R.layout.item_blind_select, this, 0);
        mRecyclerView.setAdapter(adapter_move);
        layoutManager = new GridLayoutManager(this, 1);
//        layoutManager.setOrientation(LinearLayoutManager.HORIZONTAL);//设置左右划
        mRecyclerView.setLayoutManager(layoutManager);
    }

    @Override
    protected void initData() {
        transferStandardBatchPresenter = new TransferStandardBatchPresenter(this);
    }

    @Override
    protected void setListener() {
        //RF扫描调用事件
        ed_skuName.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override
            public boolean onEditorAction(TextView textView, int i, KeyEvent keyEvent) {
                if (i == EditorInfo.IME_ACTION_UNSPECIFIED || i == EditorInfo.IME_ACTION_DONE) {
                    scanQrCodeRequest();
                }
                return false;
            }
        });

        adapter_move.setOnItemChildClickListener(new BaseQuickAdapter.OnItemChildClickListener() {
            @Override
            public void onItemChildClick(BaseQuickAdapter adapter, View view, int position) {
                SkuDetailResponseEntity sku = (SkuDetailResponseEntity) adapter.getItem(position);
                SkuDetailResponseEntity skuDetailResponseEntity = skuDetailResponse.get(sku.getSkuCode());
                skuDetailResponseEntity.setQty(skuDetailResponseEntity.getQty() + sku.getQty());
                adapter_move.remove(position);
            }
        });
    }

    @OnClick({R.id.btn_skuName, R.id.btn_number, R.id.btn_confirm,})
    void onClick(View v) {
        switch (v.getId()) {
            case R.id.btn_skuName://根据商品名称查询
                //跳转SKU查询页面
                transferStandardBatchPresenter.getRfQuerySkuMovement();
                break;
            case R.id.btn_number://确认数量
                setAdapterData();
                break;
            case R.id.btn_confirm://确认移动
                transferStandardBatchPresenter.getRfSaveMovement();
                break;
        }
    }

    @Override
    public void goToSkuActivity(String skuDetails) {
        Utils.start_ActivityForResult(this, TransferStandardSkuActivity.class, 101,
                new BasicNameValuePair("data", skuDetails),
                new BasicNameValuePair("status", "batch"));
    }

    @SuppressLint("SetTextI18n")
    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (data != null) {
            switch (requestCode) {
                case 101:
                    SkuDetailsEntity skuDetailsEntity =
                            JSON.parseObject(data.getExtras().getString("result"), SkuDetailsEntity.class);
                    ed_skuName.setText("(01)" + skuDetailsEntity.getCode() + ";");
                    scanQrCodeRequest();
                    break;

            }
        }
    }

    @Override
    public void requestFocus() {
        ed_skuName.postDelayed(new Runnable() {
            @Override
            public void run() {
                ed_skuName.clearFocus();
                ed_skuName.requestFocus();
            }
        }, 200);

    }

    @Override
    public String getToLoc() {
        return ed_toLoc.getText().toString().trim();
    }

    @Override
    public String getFmLoc() {
        return ed_fmLoc.getText().toString().trim();
    }

    @Override
    public String getSkuName() {
        return ed_skuName.getText().toString().trim();
    }

    @Override
    public String getToQtyUom() {
        return ed_toQtyUom.getText().toString().trim();
    }

    @Override
    public List<Object> getAdapterData() {
        return adapter_move.getData();
    }

    @Override
    public List<SkuDetailResponseEntity> getMoreOwnerResponse() {
        return moreOwnerResponse;
    }

    public void moveToPosition(int n) {
        int firstItem = layoutManager.findFirstVisibleItemPosition();
        int lastItem = layoutManager.findLastVisibleItemPosition();
        if (n <= firstItem) {
            mRecyclerView.scrollToPosition(n);
        } else if (n <= lastItem) {
            int top = mRecyclerView.getChildAt(n - firstItem).getTop();
            mRecyclerView.scrollBy(0, top);
        } else {
            mRecyclerView.scrollToPosition(n);
        }
    }

    public void scanQrCodeRequest() {
        if (TextUtils.isEmpty(Utils.getProductCode(getSkuName()))) {
            showMsg(R.string.NoProductCodeInEnteredSerialNumber);
            return;
        }
        ed_toQtyUom.setText(String.valueOf(Utils.getGoodsQuantity(getSkuName())).replace(".0", ""));
        SkuDetailResponseEntity skuDetailResponseEntity = skuDetailResponse.get(Utils.getProductCode(getSkuName()));
        if (skuDetailResponseEntity != null) {
            if (skuDetailResponseEntity.getQty() <= 0) {
                showMsg(R.string.ItemFullyScanned);
                return;
            } else if (skuDetailResponseEntity.getQty() < Utils.getGoodsQuantity(getSkuName())) {
                showMsg(getString(R.string.CanOnlyMoveUpTo) + skuDetailResponseEntity.getQty() + R.string.Piece);
                return;
            } else {
                skuDetail = skuDetailResponseEntity;
                isLocal = true;
            }
        } else {
            transferStandardBatchPresenter.getRfScanSkuMovement();
            isLocal = false;
        }
    }

    @Override
    public void setSkuDetailResponse(String body) {
        SkuDetailResponse = JSON.parseArray(body, SkuDetailResponseEntity.class);
    }

    @Override
    public void cleanData() {
        ed_fmLoc.setText("");
        ed_skuName.setText("");
        ed_toQtyUom.setText("");
        ed_toLoc.setText("");
        adapter_move.getData().clear();
        adapter_move.notifyDataSetChanged();
        skuDetailResponse.clear();
        skuDetail = null;
        moreOwnerResponse.clear();
        ed_fmLoc.setEnabled(true);
        ed_fmLoc.requestFocus();
    }

    /**
     * 首先扫描序列号，校验是否在skuDetailResponse中，
     * 如果不存在，则请求接口RfScanSkuMovement，接口返回skuDetailResponse如果数量大于1，
     * 则将数据保存在moreOwnerResponse，并且合并skuDetailResponse数量
     * <p>
     * 如果存在，则取skuDetailResponse进行校验
     */
    private void setAdapterData() {
        try {
            if (!isLocal) {
                sumQtyUom = 0;
                this.skuDetail = JSON.parseObject(JSON.toJSONString(SkuDetailResponse.get(0)), SkuDetailResponseEntity.class);
                if (SkuDetailResponse.size() >= 2) {
                    for (SkuDetailResponseEntity item : SkuDetailResponse) {
                        sumQtyUom += item.getQty();
                        moreOwnerResponse.add(item);
                    }
                    this.skuDetail.setQty(sumQtyUom);
                }
                isLocal = true;
            }

            double toQtyUom = Double.parseDouble(getToQtyUom());
            SkuDetailResponseEntity skuDetailResponseEntity;
            if (toQtyUom <= 0) {
                showMsg(R.string.EnterQuantityGreaterThanZero);
                return;
            }
            if (skuDetail == null) {
                showMsg(R.string.ScanOrInputProduct);
                return;
            } else if (skuDetail.getQty() == 0) {
                showMsg(R.string.ItemFullyScanned);
                return;
            } else if (skuDetail.getQty() > 0 && skuDetail.getQty() >= toQtyUom) {
                skuDetail.setQty(skuDetail.getQty() - toQtyUom);
                skuDetailResponse.put(skuDetail.getSkuCode(), skuDetail);
                skuDetailResponseEntity = JSON.parseObject(JSON.toJSONString(skuDetail), SkuDetailResponseEntity.class);
                skuDetailResponseEntity.setQty(toQtyUom);
                adapter_move.addData(skuDetailResponseEntity);
                skuDetail = null;
                ed_skuName.setText("");
                ed_toQtyUom.setText("");
                ed_skuName.requestFocus();
            } else {
                showMsg(getString(R.string.CanOnlyMoveUpTo) + skuDetail.getQty() + getString(R.string.Piece));
                return;
            }
            moveToPosition(adapter_move.getData().size() - 1);
            ed_fmLoc.setEnabled(false);
        } catch (Exception e) {
            showMsg(R.string.EnterQuantityFirst);
        }
    }
}

