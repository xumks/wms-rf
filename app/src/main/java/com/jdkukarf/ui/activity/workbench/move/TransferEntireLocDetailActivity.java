package com.jdkukarf.ui.activity.workbench.move;

import android.content.DialogInterface;
import android.view.View;

import com.alibaba.fastjson.JSON;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.jdkukarf.R;
import com.jdkukarf.global.Constants;
import com.jdkukarf.model.base.BaseActivity;
import com.jdkukarf.model.entity.TransferDetailEntity;
import com.jdkukarf.ui.adapter.Adapter_Move;

import java.util.ArrayList;
import java.util.List;

import androidx.appcompat.app.AlertDialog;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import butterknife.BindView;

/**
 * Author: Jimmy Zhou
 * Date:   2019/01/07
 * Description:库存查询
 */
public class TransferEntireLocDetailActivity extends BaseActivity {

    @BindView(R.id.recyclerview)
    RecyclerView mRecyclerView;

    private List<Object> dataList = new ArrayList<>();
    private Adapter_Move adapter_move;
    private GridLayoutManager layoutManager;

    @Override
    protected int initContentView() {
        return R.layout.activity_transfer_entire_loc_detail;
    }

    @Override
    protected void initView() {
        setToolBarTitle(getString(R.string.InventoryQuery));

        adapter_move = new Adapter_Move(R.layout.activity_transfer_entire_loc_detail_item,
                this, Constants.TRANSFERENTIRELOC);
        mRecyclerView.setAdapter(adapter_move);
        layoutManager = new GridLayoutManager(this, 1);
//        layoutManager.setOrientation(LinearLayoutManager.HORIZONTAL);//设置左右划
        mRecyclerView.setLayoutManager(layoutManager);
    }

    @Override
    protected void initData() {
        String data = getIntent().getStringExtra("data");
        if (!data.isEmpty()) {
            dataList.addAll(JSON.parseArray(data, TransferDetailEntity.class));
            adapter_move.setNewData(dataList);
        }
    }

    @Override
    protected void setListener() {
        adapter_move.setOnItemChildClickListener(new BaseQuickAdapter.OnItemChildClickListener() {
            @Override
            public void onItemChildClick(BaseQuickAdapter adapter, View view, int position) {
                TransferDetailEntity entity = (TransferDetailEntity) dataList.get(position);
                String[] strArray = new String[]{
                        getString(R.string.ItemNumber) + entity.getLotAtt05(),
                        getString(R.string.BatchNumber2) + entity.getLotNum(),
                        getString(R.string.FreezeQuantity) + entity.getQtyHold(),
                        getString(R.string.AllocatedQuantity) + entity.getQtyAlloc(),
                        getString(R.string.pickingNumber) + entity.getQtyPk(),
                        getString(R.string.ShelfPendingOutQuantity) + entity.getQtyPaOut(),
                        getString(R.string.PendingInspectionQuantity) + entity.getQtyQc(),
                        getString(R.string.PendingAdjustmentReductionQuantity) + entity.getQtyAdOut(),
                        getString(R.string.ReplenishmentPendingQuantity) + entity.getQtyRpOut(),
                        getString(R.string.MovementPendingQuantity) + entity.getQtyMvOut()
                };
                new AlertDialog.Builder(TransferEntireLocDetailActivity.this)
                        .setTitle(getString(R.string.MoreInformation))
                        .setItems(strArray, new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialog, int which) {

                            }
                        })
//                    .setPositiveButton(getString(R.string.confirm), new DialogInterface.OnClickListener() {
//                        @Override
//                        public void onClick(DialogInterface dialog, int which) {
//                        }
//                    })
                        .show();
            }
        });
    }

}
