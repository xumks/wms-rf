package com.jdkukarf.ui.activity.workbench.goods;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.KeyEvent;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.TextView;

import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.alibaba.fastjson.JSON;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.jakewharton.rxbinding2.view.RxView;
import com.jdkukarf.R;
import com.jdkukarf.model.base.BaseActivity;
import com.jdkukarf.model.entity.AdvAsndetailsEntity;
import com.jdkukarf.model.entity.ItemEntity;
import com.jdkukarf.model.util.Utils;
import com.jdkukarf.presenter.CaseJoinPresenter;
import com.jdkukarf.ui.adapter.Adapter_ReceiveGood_Add;
import com.jdkukarf.view.ICaseJoinView;
import com.jdkukarf.widget.CleanEditText;
import com.jdkukarf.widget.ListSelectDialog;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.TimeUnit;

import butterknife.BindView;
import butterknife.ButterKnife;
import butterknife.OnClick;
import io.reactivex.functions.Consumer;

/**
 * Author: Jimmy Zhou
 * Date:   2019/07/25
 * Description:预收扫描
 */
public class CaseJoinActivity extends BaseActivity implements ICaseJoinView {

    @BindView(R.id.tv_receiptNo)
    TextView tv_receiptNo;
    @BindView(R.id.ed_receive)
    TextView ed_receive;
    @BindView(R.id.ed_no_receive)
    TextView ed_no_receive;
    @BindView(R.id.serialNumber)
    CleanEditText serialNumber;
    @BindView(R.id.btn_serial)
    Button btn_serial;
    @BindView(R.id.cb_serialRemove)
    CheckBox cb_serialRemove;
    @BindView(R.id.recycleView)
    RecyclerView mRecyclerView;
    @BindView(R.id.ed_commodityNumber)
    CleanEditText ed_commodityNumber;
    @BindView(R.id.btn_number_confirm)
    Button btn_number_confirm;
    @BindView(R.id.btn_confirm)
    Button btn_confirm;
    @BindView(R.id.btn_view)
    Button btn_view;
    @BindView(R.id.tv_sizeOf)
    TextView tv_sizeOf;

    private Adapter_ReceiveGood_Add adapter;
    private CaseJoinPresenter caseJoinPresenter;
    private String body;
    private List<AdvAsndetailsEntity> advAsndetails;
    private double scanQty = 0;
    private double noScanQty = 0;
    private Double goodsQuantity;
    private AdvAsndetailsEntity advAsndetailsEntity;//还原拆分之后的列表数据
    private ArrayList<ItemEntity> sizeOfList = new ArrayList<>();

    @Override
    public boolean isPlaySoundPool() {
        return true;
    }

    @Override
    protected int initContentView() {
        return R.layout.activity_case_join;
    }

    @Override
    protected void initView() {
        setToolBarTitle("预收扫描");

        adapter = new Adapter_ReceiveGood_Add(this);
        mRecyclerView.setAdapter(adapter);
        mRecyclerView.setLayoutManager(new GridLayoutManager(this, 1));
    }

    @Override
    protected void initData() {
        caseJoinPresenter = new CaseJoinPresenter(this);

        sizeOfList.add(new ItemEntity(getString(R.string.SmallItem), "SOLID"));
        sizeOfList.add(new ItemEntity(getString(R.string.LargeItem), "LIQUID"));

        body = getIntent().getStringExtra("body");
        try {
            tv_receiptNo.setText(getIntent().getStringExtra("deliveryNote"));

            scanQty = JSON.parseObject(body).getDoubleValue("scanQty");
            ed_receive.setText("" + scanQty);

            noScanQty = JSON.parseObject(body).getDoubleValue("noScanQty");
            ed_no_receive.setText("" + noScanQty);

            advAsndetails = JSON.parseArray(JSON.parseObject(body).getString("advAsndetailsResponses"), AdvAsndetailsEntity.class);
            if (advAsndetails != null && advAsndetails.size() != 0) {
                //拆分、排序，将部分收货的商品拆成两条数据，并且将qcCdoe为空的数据放列表前端
                splitAndSort();
            }
        } catch (Exception e) {
            showMsg(R.string.FailedToRetrieveData);
            finish();
        }
    }

    @SuppressLint("CheckResult")
    @Override
    protected void setListener() {
        serialNumber.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override
            public boolean onEditorAction(TextView textView, int i, KeyEvent keyEvent) {
                if (i == EditorInfo.IME_ACTION_UNSPECIFIED || i == EditorInfo.IME_ACTION_DONE) {
                    setAdapterData();
                }
                return false;
            }
        });
        adapter.setOnItemChildClickListener(new BaseQuickAdapter.OnItemChildClickListener() {
            @SuppressLint("SetTextI18n")
            @Override
            public void onItemChildClick(BaseQuickAdapter adapter, View view, int position) {
                AdvAsndetailsEntity entity = searchGood((AdvAsndetailsEntity) adapter.getData().get(position));

                deleteAdapterData(entity.getScanQty(), entity, position);

                cleanCommodityNumber();
            }
        });
        RxView.clicks(tv_sizeOf)
                .throttleFirst(300, TimeUnit.MILLISECONDS)
                .subscribe(new Consumer<Object>() {
                    @Override
                    public void accept(Object o) throws Exception {
                        if(TextUtils.isEmpty(getSerialNumber())){
                            showMsg(R.string.PleaseEnterContainerNumber);
                            tv_sizeOf.setText(getString(R.string.selectPlease));
                            return;
                        }
                        showListSelectDialog();
                    }
                });
    }

    @OnClick({R.id.btn_serial, R.id.btn_number_confirm, R.id.btn_confirm, R.id.btn_view})
    void onClick(View v) {
        switch (v.getId()) {
            case R.id.btn_serial://序列号确认
                setAdapterData();
                break;
            case R.id.btn_number_confirm://数量确认
                changeCommodityNumber();
                break;
            case R.id.btn_confirm://确认
                if (adapter.getData().size() == 0) {
                    showMsg(R.string.PleaseScanContainerFirst);
                    return;
                }
                if (getString(R.string.selectPlease).equals(tv_sizeOf.getText().toString().trim())) {
                    showMsg(R.string.PleaseSelectSize);
                    return;
                }
                caseJoinPresenter.getRfCreatePreReceive();
                break;
            case R.id.btn_view://查看
                Utils.start_Activity(this, CaseJoinAndPackagingActivity.class,
                        Utils.getBasicNameValuePair("title", getString(R.string.ViewContainer)),
                        Utils.getBasicNameValuePair("item", JSON.toJSONString(advAsndetails)));
                break;
        }
    }

    public void showListSelectDialog() {
        final ListSelectDialog dialog = new ListSelectDialog(this, getString(R.string.the_size_of), sizeOfList);
        dialog.setCanceledOnTouchOutside(false);
        dialog.setItemClickListener(new BaseQuickAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(BaseQuickAdapter adapter, View view, int position) {
                tv_sizeOf.setText(sizeOfList.get(position).getTitle());
                for (AdvAsndetailsEntity item : advAsndetails) {
                    if(item.getSkuCode().equals(Utils.getProductCode(getSerialNumber()))){
                        item.setFormCode(sizeOfList.get(position).getCode());
                    }
                }
                dialog.dismiss();
            }
        });
        dialog.show();
    }

    private void changeCommodityNumber() {
        if (getString(R.string.selectPlease).equals(tv_sizeOf.getText().toString().trim())) {
            showMsg(R.string.PleaseSelectSize);
            return;
        }
        if (TextUtils.isEmpty(getCommodityNumber())) {
            showMsg(R.string.please_enter_quantity);
            return;
        }
        try {
            Double.parseDouble(getCommodityNumber());
        } catch (Exception e) {
            showMsg(R.string.QuantityInputError);
            return;
        }
        advAsndetailsEntity = null;
        AdvAsndetailsEntity item = searchGood((AdvAsndetailsEntity) adapter.getData().get(0));
        if (item.getQcCode().equals(getSerialNumber())) {
            //先删除原来的数据，再进行拆分
            deleteAdapterData(item.getScanQty(), item, 0);
            //如果是数据是拆分出来的，需要拿到原始的数据
            if (advAsndetailsEntity != null) {
                item = advAsndetailsEntity;
            }
            //输入的商品数量大于列表的商品数量，则还原之前的拆分。否则赋值数量，进行新的数量拆分
            if (Double.parseDouble(getCommodityNumber()) <= item.getQty()) {
                goodsQuantity = Double.parseDouble(getCommodityNumber());
            } else {
                addSplitAdapter(item);
                showMsg(R.string.quantityExceedsBoxError);
                return;
            }
            if (goodsQuantity == item.getQty()) {
                //扫描数量等于订单数量 修改扫描数量
                addAdapter(item);
            } else if (goodsQuantity < item.getQty()) {
                //扫描数量小于订单数量 拆分成2个商品，并把新的商品加列表末端
                addSplitAdapter(item);
            }
            requestFocus();
            showMsg(R.string.quantityModificationComplete);
        } else {
            showMsg(R.string.quantityConfirmationBoxError);
        }
    }

    @SuppressLint("SetTextI18n")
    public void setAdapterData() {
        requestFocus();
        if (TextUtils.isEmpty(getSerialNumber())) {
            showMsg(R.string.scanOrEnterBoxNumberFirst);
            playErrorSoundPool();
            return;
        }
        try {
            if (!TextUtils.isEmpty(getCommodityNumber()) && !cb_serialRemove.isChecked() &&
                    goodsQuantity != Double.parseDouble(getCommodityNumber())) {
                showMsg(R.string.clickQuantityConfirmationButtonFirst);
                return;
            }
        } catch (Exception e) {
            showMsg(R.string.QuantityInputError);
            return;
        }
        if (TextUtils.isEmpty(Utils.getSerialNum(getSerialNumber()))) {
            showMsg(R.string.incorrectBoxNumberEntered);
            playErrorSoundPool();
            return;
        }
        cleanCommodityNumber();
        if (cb_serialRemove.isChecked()) {
            for (int i = 0; i < adapter.getData().size(); i++) {
                if (adapter.getData().get(i) instanceof AdvAsndetailsEntity) {
                    if (getSerialNumber().equals(((AdvAsndetailsEntity) adapter.getData().get(i)).getQcCode())) {

                        deleteAdapterData(((AdvAsndetailsEntity) adapter.getData().get(i)).getScanQty(),
                                searchGood((AdvAsndetailsEntity) adapter.getData().get(i)), i);

                        serialNumber.setText("");
                        return;
                    }
                }
            }
            showMsg(R.string.BoxNumberNotAddedToList);
            playErrorSoundPool();
        } else {
            //倒叙查找，因为拆分的商品放在列表的最末端
            for (int i = advAsndetails.size() - 1; i >= 0; i--) {
                AdvAsndetailsEntity item = advAsndetails.get(i);
                if (getSerialNumber().equals(item.getQcCode())) {
                    showMsg(R.string.BoxNumberAlreadyExistsInList);
                    playErrorSoundPool();
                    return;
                }
                //箱号为空，并且商品编码相同
                if (TextUtils.isEmpty(item.getQcCode()) && Utils.getProductCode(getSerialNumber()).equals(item.getSkuCode())) {
                    if("SOLID".equals(item.getFormCode())){
                        tv_sizeOf.setText(getString(R.string.SmallItem));
                    }else if("LIQUID".equals(item.getFormCode())){
                        tv_sizeOf.setText(getString(R.string.LargeItem));
                    }else {
                        tv_sizeOf.setText(getString(R.string.selectPlease));
                    }
                    goodsQuantity = Utils.getGoodsQuantity(getSerialNumber());
                    if (goodsQuantity == item.getQty()) {
                        //扫描数量等于订单数量 修改扫描数量
                        addAdapter(item);
                        setCommodityNumber();
                        return;
                    } else if (goodsQuantity < item.getQty()) {
                        //扫描数量小于订单数量 拆分成2个商品，并把新的商品加列表末端
                        addSplitAdapter(item);
                        setCommodityNumber();
                        return;
                    } else {
                        tv_sizeOf.setText(getString(R.string.selectPlease));
                        showMsg(R.string.ScannedQuantityExceedsProductQuantity);
                        playErrorSoundPool();
                        return;
                    }
                }
            }
            showMsg(R.string.ScannedBoxNumberDoesNotExist);
            playErrorSoundPool();
        }
    }

    private void addSplitAdapter(AdvAsndetailsEntity item) {
        item.setQty(item.getQty() - goodsQuantity);
        //拆分
        AdvAsndetailsEntity entity = new AdvAsndetailsEntity(getSerialNumber(),
                item.getSkuCode(), goodsQuantity, goodsQuantity, true, item.getFormCode());
        adapter.getData().add(0, entity);
        adapter.notifyDataSetChanged();

        advAsndetails.add(advAsndetails.size(), entity);
        setReceiveAndNo(goodsQuantity);
    }

    private void addAdapter(AdvAsndetailsEntity item) {
        item.setQcCode(getSerialNumber());
        item.setScanQty(goodsQuantity);
        adapter.getData().add(0, item);
        adapter.notifyDataSetChanged();
        setReceiveAndNo(goodsQuantity);
    }

    private void setCommodityNumber() {
        ed_commodityNumber.setEnabled(true);
        btn_number_confirm.setEnabled(true);
        ed_commodityNumber.setText("" + goodsQuantity);
    }

    private void cleanCommodityNumber() {
        ed_commodityNumber.setText("");
        ed_commodityNumber.setEnabled(false);
        btn_number_confirm.setEnabled(false);
    }

    private void deleteAdapterData(Double goodsQuantity, AdvAsndetailsEntity entity, int position) {
        if (entity == null) {
            showMsg(R.string.GetProductException);
            return;
        }
        entity.setQcCode("");
        entity.setScanQty(0);

        if (entity.isNew()) {
            setGoodQty(entity);
        }

        adapter.remove(position);

        setReceiveAndNo(-goodsQuantity);
    }

    private AdvAsndetailsEntity searchGood(AdvAsndetailsEntity entity) {
        for (AdvAsndetailsEntity item : advAsndetails) {
            if (entity.getQcCode().equals(item.getQcCode()) && entity.getSkuCode().equals(item.getSkuCode())) {
                return item;
            }
        }
        return null;
    }

    private void setGoodQty(AdvAsndetailsEntity entity) {
        for (AdvAsndetailsEntity item : advAsndetails) {
            if (item.getSkuCode().equals(entity.getSkuCode())) {
                item.setQty(item.getQty() + entity.getQty());
                advAsndetailsEntity = item;
                break;
            }
        }
        advAsndetails.remove(entity);
    }

    @SuppressLint("SetTextI18n")
    private void setReceiveAndNo(double number) {
        scanQty += number;
        noScanQty -= number;
        ed_receive.setText("" + scanQty);
        ed_no_receive.setText("" + noScanQty);
    }

    private void splitAndSort() {
        int size = advAsndetails.size();
        int move = 0;
        //拆分
        for (int i = 0; i < size; i++) {
            AdvAsndetailsEntity item = advAsndetails.get(i);
            if (!TextUtils.isEmpty(item.getQcCode()) && item.getQty() != item.getScanQty()) {
                advAsndetails.add(advAsndetails.size(), new AdvAsndetailsEntity(item.getQcCode(), item.getSkuCode(),
                        item.getScanQty(), item.getScanQty(), item.getFormCode()));
                item.setQcCode("");
                item.setQty(item.getQty() - item.getScanQty());
                item.setScanQty(0);
            }
        }
        //排序
        for (int i = 0; i < size; i++) {
            if (TextUtils.isEmpty(advAsndetails.get(i).getQcCode())) {
                Collections.swap(advAsndetails, move, i);
                move++;
            }
        }
    }

    @Override
    public void requestFocus() {
        serialNumber.postDelayed(new Runnable() {
            @Override
            public void run() {
                serialNumber.clearFocus();
                serialNumber.requestFocus();
            }
        }, 200);
    }

    @Override
    public String getSerialNumber() {
        return serialNumber.getText().toString().trim();
    }

    public String getCommodityNumber() {
        return ed_commodityNumber.getText().toString().trim();
    }

    @Override
    public String getAsnNo() {
        return JSON.parseObject(body).getString("asnNo");
    }

    @Override
    public String getOwnerCode() {
        return JSON.parseObject(body).getString("ownerCode");
    }

    @Override
    public List<AdvAsndetailsEntity> getAdvAsndetails() {
        return advAsndetails;
    }

    @Override
    public List<Object> getAdapterData() {
        return adapter.getData();
    }

    @Override
    public void caseJoinSuccessfully() {
        Utils.start_Activity(this, ReceivableInAdvanceActivity.class,
                Utils.getBasicNameValuePair("title", getString(R.string.AdvancePayment)));
        showMsg(R.string.PreScanSuccess);
    }

}
