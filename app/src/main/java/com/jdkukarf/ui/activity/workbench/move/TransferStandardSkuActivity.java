package com.jdkukarf.ui.activity.workbench.move;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.KeyEvent;
import android.view.View;
import android.view.Window;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.TextView;

import com.alibaba.fastjson.JSON;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.jakewharton.rxbinding2.view.RxView;
import com.jdkukarf.R;
import com.jdkukarf.global.Constants;
import com.jdkukarf.model.base.BaseActivity;
import com.jdkukarf.model.entity.SkuDetailsEntity;
import com.jdkukarf.model.entity.TransferDetailEntity;
import com.jdkukarf.ui.adapter.Adapter_Move;
import com.jdkukarf.widget.CleanEditText;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

import androidx.annotation.Nullable;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import butterknife.BindView;
import butterknife.ButterKnife;

/**
 * Author: Jimmy Zhou
 * Date:   2019/01/11
 * Description:选择商品
 */
public class TransferStandardSkuActivity extends BaseActivity {

    @BindView(R.id.btn_querySku)
    Button btn_querySku;
    @BindView(R.id.query_text)
    CleanEditText query_text;
    @BindView(R.id.spinner_sku)
    Spinner skuSpinner;
    @BindView(R.id.recyclerview)
    RecyclerView mRecyclerView;

    private BaseQuickAdapter adapter_move;
    private GridLayoutManager layoutManager;
    private List<Object> productList = new ArrayList<>();
    private String selectSpinner;
    @Override
    protected int initContentView() {
        return R.layout.activity_transfer_standard_sku;
    }

    @Override
    protected void initView() {
        String[] arr = {getString(R.string.ProductCode2), getString(R.string.ProductName2), getString(R.string.BatchNumber3), getString(R.string.Location2), getString(R.string.AvailableQuantity)};
        String[] arr1 = {getString(R.string.ProductCode2), getString(R.string.ProductName2)};

        setToolBarTitle(getString(R.string.SelectProduct));

        if (isBatch()) {
            ArrayAdapter<String> adapter = new ArrayAdapter<String>(this, R.layout.spinner_text, arr1);
            skuSpinner.setAdapter(adapter);

            adapter_move = new Adapter_Move(R.layout.item_blind_select, this, 0);
        } else {
            ArrayAdapter<String> adapter = new ArrayAdapter<String>(this, R.layout.spinner_text, arr);
            skuSpinner.setAdapter(adapter);

            adapter_move = new Adapter_Move(R.layout.activity_transfer_standard_sku_item,
                    this, Constants.TRANSFERSTANDARDSKU);
        }
        mRecyclerView.setAdapter(adapter_move);
        layoutManager = new GridLayoutManager(this, 1);
//        layoutManager.setOrientation(LinearLayoutManager.HORIZONTAL);//设置左右划
        mRecyclerView.setLayoutManager(layoutManager);

    }

    @Override
    protected void initData() {
        String data = getIntent().getStringExtra("data");
        if (isBatch()) {
            productList.addAll(JSON.parseArray(data, SkuDetailsEntity.class));
            adapter_move.setNewData(JSON.parseArray(data, SkuDetailsEntity.class));
        } else {
            productList.addAll(JSON.parseArray(data, TransferDetailEntity.class));
            adapter_move.setNewData(JSON.parseArray(data, TransferDetailEntity.class));
        }
    }

    @SuppressLint("CheckResult")
    @Override
    protected void setListener() {
        RxView.clicks(btn_querySku)
                .throttleFirst(1, TimeUnit.SECONDS)
                .subscribe(new io.reactivex.functions.Consumer<Object>() {
                    @Override
                    public void accept(Object o) throws Exception {
                        getShowList();
                    }
                });

        query_text.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override
            public boolean onEditorAction(TextView textView, int i, KeyEvent keyEvent) {
                getShowList();
                return true;
            }
        });

        skuSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int pos, long id) {
                String[] arr = {getString(R.string.ProductCode2), getString(R.string.ProductName2), getString(R.string.BatchNumber3), getString(R.string.Location2), getString(R.string.AvailableQuantity)};
                selectSpinner = skuSpinner.getSelectedItem().toString();
                selectSpinner = arr[pos];
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });

        adapter_move.setOnItemChildClickListener(new BaseQuickAdapter.OnItemChildClickListener() {
            @Override
            public void onItemChildClick(BaseQuickAdapter adapter, View view, int position) {
                Intent intent = new Intent();
                if (isBatch()) {
                    intent.putExtra("result", JSON.toJSONString(adapter.getItem(position)));
                } else {
                    intent.putExtra("result", JSON.toJSONString(adapter.getItem(position)));
                }
                setResult(RESULT_OK, intent);
                finish();
            }
        });
    }

    public void getShowList() {
        adapter_move.getData().clear();
        String searchText = query_text.getText().toString().trim();
        if (searchText.isEmpty()) {
            String data = getIntent().getStringExtra("data");
            if (isBatch()) {
                adapter_move.setNewData(JSON.parseArray(data, SkuDetailsEntity.class));
            } else {
                adapter_move.setNewData(JSON.parseArray(data, TransferDetailEntity.class));
            }
        } else {
            if (selectSpinner.equals(getString(R.string.ProductCode2))) {
                for (Object item : productList) {
                    if (item instanceof TransferDetailEntity) {
                        if (((TransferDetailEntity) item).getSkuCode().contains(searchText)) {
                            adapter_move.getData().add(item);
                        }
                    } else if (item instanceof SkuDetailsEntity) {
                        if (((SkuDetailsEntity) item).getCode().contains(searchText)) {
                            adapter_move.getData().add(item);
                        }
                    }
                }
            } else if (selectSpinner.equals(getString(R.string.ProductName2))) {
                for (Object item : productList) {
                    if (item instanceof TransferDetailEntity) {
                        if (((TransferDetailEntity) item).getSkuName().contains(searchText)) {
                            adapter_move.getData().add(item);
                        }
                    } else if (item instanceof SkuDetailsEntity) {
                        if (((SkuDetailsEntity) item).getName().contains(searchText)) {
                            adapter_move.getData().add(item);
                        }
                    }
                }
            } else if (selectSpinner.equals(getString(R.string.BatchNumber3))) {
                for (Object item : productList) {
                    if (item instanceof TransferDetailEntity) {
                        if (((TransferDetailEntity) item).getLotNum().contains(searchText)) {
                            adapter_move.getData().add(item);
                        }
                    }
                }
            } else if (selectSpinner.equals(getString(R.string.Location2))) {
                for (Object item : productList) {
                    if (item instanceof TransferDetailEntity) {
                        if (((TransferDetailEntity) item).getLocCode().contains(searchText)) {
                            adapter_move.getData().add(item);
                        }
                    }
                }
            } else if (selectSpinner.equals(getString(R.string.AvailableQuantity))) {
                for (Object item : productList) {
                    if (item instanceof TransferDetailEntity) {
                        if (((TransferDetailEntity) item).getQtyAvailable().toString().trim().contains(searchText)) {
                            adapter_move.getData().add(item);
                        }
                    }
                }
            }
            adapter_move.notifyDataSetChanged();
        }
    }

    public boolean isBatch() {
        if ("batch".equals(getIntent().getStringExtra("status"))) {
            return true;
        } else {
            return false;
        }
    }
}
