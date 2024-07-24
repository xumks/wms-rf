package com.jdkukarf.ui.activity.workbench.move;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.view.View;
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
import com.jdkukarf.model.entity.TransferDetailEntity;
import com.jdkukarf.ui.adapter.Adapter_Move;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import butterknife.BindView;

/**
 * Author: Jimmy Zhou
 * Date:   2019/01/10
 * Description:选择批次号
 */
public class TransferStandardLotNumActivity extends BaseActivity {

    @BindView(R.id.btn_querySku)
    Button btn_querySku;
    @BindView(R.id.query_text)
    TextView query_text;
    @BindView(R.id.spinner_sku)
    Spinner skuSpinner;
    @BindView(R.id.recyclerview)
    RecyclerView mRecyclerView;

    private Adapter_Move adapter_move;
    private GridLayoutManager layoutManager;
    private List<Object> productList = new ArrayList<>();
    private List<Object> showList = new ArrayList<>();
    private String selectSpinner;

    @Override
    protected int initContentView() {
        return R.layout.activity_transfer_standard_lot_num;
    }

    @Override
    protected void initView() {
        setToolBarTitle(getString(R.string.SelectBatchNumber));
        String[] arr = {getString(R.string.BatchNumber3), getString(R.string.hint_scan_qty)};

        ArrayAdapter<String> adapter = new ArrayAdapter<String>(this, R.layout.spinner_text, arr);
        skuSpinner.setAdapter(adapter);

        adapter_move = new Adapter_Move(R.layout.activity_transfer_standard_lot_num_item,
                this, Constants.TRANSFERSTANDARDLOTNUM);
        mRecyclerView.setAdapter(adapter_move);
        layoutManager = new GridLayoutManager(this, 1);
//        layoutManager.setOrientation(LinearLayoutManager.HORIZONTAL);//设置左右划
        mRecyclerView.setLayoutManager(layoutManager);
    }

    @Override
    protected void initData() {
        String data = getIntent().getStringExtra("data");
        if (!data.isEmpty()) {
            productList.addAll(JSON.parseArray(data, TransferDetailEntity.class));
            showList.addAll(productList);
            adapter_move.setNewData(showList);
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

        skuSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int pos, long id) {
                String[] arr = {getString(R.string.BatchNumber3), getString(R.string.hint_scan_qty)};

                selectSpinner = skuSpinner.getSelectedItem().toString().trim();
                selectSpinner = arr[pos];
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });

        adapter_move.setOnItemChildClickListener(new BaseQuickAdapter.OnItemChildClickListener() {
            @Override
            public void onItemChildClick(BaseQuickAdapter adapter, View view, int position) {
                TransferDetailEntity entity = (TransferDetailEntity) showList.get(position);
                Intent intent = new Intent();
                intent.putExtra("result", JSON.toJSONString(entity));
                setResult(RESULT_OK, intent);
                finish();
            }
        });
    }

    public void getShowList() {
        showList.clear();
        String searchText = query_text.getText().toString().trim();
        if (searchText.isEmpty()) {
            showList.addAll(productList);
        }
        if (selectSpinner.equals(getString(R.string.BatchNumber3))) {
            for (Object item : productList) {
                if (item instanceof TransferDetailEntity) {
                    if (((TransferDetailEntity) item).getLotNum().contains(searchText)) {
                        showList.add(item);
                    }
                }
            }
        } else if (selectSpinner.equals(getString(R.string.hint_scan_qty))) {
            for (Object item : productList) {
                if (item instanceof TransferDetailEntity) {
                    if (((TransferDetailEntity) item).getQty().toString().trim().contains(searchText)) {
                        showList.add(item);
                    }
                }
            }
        }
        adapter_move.setNewData(showList);
    }

}
