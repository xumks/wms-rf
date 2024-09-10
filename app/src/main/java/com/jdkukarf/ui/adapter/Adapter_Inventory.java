package com.jdkukarf.ui.adapter;

import android.content.Context;
import android.text.TextPaint;
import android.text.TextUtils;
import android.widget.TextView;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.BaseViewHolder;
import com.jdkukarf.R;
import com.jdkukarf.model.entity.ItemEntity;
import com.jdkukarf.model.entity.QueryLocInvEntity;
import com.jdkukarf.model.entity.QuerySkuLocInvEntity;
import com.jdkukarf.model.entity.TaskContSerialDetailEntity;

import java.util.ArrayList;
import java.util.List;

import androidx.annotation.LayoutRes;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

public class Adapter_Inventory extends BaseQuickAdapter<Object, BaseViewHolder> {

    public Adapter_Inventory(@LayoutRes int layoutResId, Context context) {
        super(layoutResId);
        this.mContext = context;
    }

    @Override
    protected void convert(BaseViewHolder helper, Object item) {
        if (item instanceof TaskContSerialDetailEntity) {
            //序列号盘点清单
            helper.setText(R.id.def4, ((TaskContSerialDetailEntity) item).getDef4());//货号
            helper.setText(R.id.serialNo, ((TaskContSerialDetailEntity) item).getSerialNo());//序列号
            // 状态
            switch (((TaskContSerialDetailEntity) item).getCountResult()) {
                case "PROFIT":
                    helper.setText(R.id.countResult, this.mContext.getString(R.string.profit));
                    break;
                case "MATCH":
                    helper.setText(R.id.countResult, this.mContext.getString(R.string.Match));
                    break;
                case "LOSS":
                    helper.setText(R.id.countResult, this.mContext.getString(R.string.InventoryShortage));
                    break;
                case "LOCERROR":
                    helper.setText(R.id.countResult, this.mContext.getString(R.string.IncorrectLocation));
                    break;
            }
        } else if (item instanceof QueryLocInvEntity) {
            helper.setGone(R.id.llyt_location, true);
            helper.setGone(R.id.llyt_isFixedPickingLocation, true);
            helper.setGone(R.id.btn_select, true);

            helper.setText(R.id.item_location, ((QueryLocInvEntity) item).getLocationCode());

            String isFixedPickingLocation = ((QueryLocInvEntity) item).getIsFixedPickingLocation();
            if (TextUtils.isEmpty(isFixedPickingLocation)) {
                isFixedPickingLocation = "";
            } else if (TextUtils.equals("Y", isFixedPickingLocation)) {
                isFixedPickingLocation = this.mContext.getString(R.string.Is);
            } else if (TextUtils.equals("N", isFixedPickingLocation)) {
                isFixedPickingLocation = this.mContext.getString(R.string.No);
            }
            helper.setText(R.id.item_isFixedPickingLocation, isFixedPickingLocation);

            TextView tv_goodsCodeName = helper.getView(R.id.item_goodsCodeName);
            TextPaint paint1 = tv_goodsCodeName.getPaint();
            paint1.setFakeBoldText(true);

            TextView tv_goodsCode = helper.getView(R.id.item_goodsCode);
            tv_goodsCode.setText(((QueryLocInvEntity) item).getSkuCode());
            TextPaint paint = tv_goodsCode.getPaint();
            paint.setFakeBoldText(true);



            helper.setText(R.id.item_goodsName, ((QueryLocInvEntity) item).getSkuName());

            helper.addOnClickListener(R.id.btn_select);
        } else if (item instanceof QuerySkuLocInvEntity ) {
            helper.setGone(R.id.llyt_shipperName, true);

            helper.setText(R.id.item_goodsCode, ((QuerySkuLocInvEntity) item).getSkuCode());
            helper.setText(R.id.item_goodsName, ((QuerySkuLocInvEntity) item).getSkuName());
            helper.setText(R.id.item_shipperName, ((QuerySkuLocInvEntity) item).getOwnerName());

            helper.setGone(R.id.recyclerview1, true);

            int layoutId = -1;
            if (TextUtils.equals("Y", ((QuerySkuLocInvEntity) item).getIsFixedPickingLocation())){
                layoutId = R.layout.item_inventory_list_fixed;
            }else if (TextUtils.equals("N", ((QuerySkuLocInvEntity) item).getIsFixedPickingLocation())){
                layoutId = R.layout.item_inventory_list_no_fixed;
            }

            BaseQuickAdapter<QuerySkuLocInvEntity.LocInvBeansBean, BaseViewHolder> itemAdapter = new BaseQuickAdapter<QuerySkuLocInvEntity.LocInvBeansBean, BaseViewHolder>(layoutId, ((QuerySkuLocInvEntity) item).getLocInvBeans()) {
                @Override
                protected void convert(@NonNull BaseViewHolder helper, QuerySkuLocInvEntity.LocInvBeansBean item1) {
                    if (TextUtils.equals("Y", ((QuerySkuLocInvEntity) item).getIsFixedPickingLocation())){
                        helper.setText(R.id.item_fixedPickingLocation, item1.getLocationCode());
                        helper.setText(R.id.item_fixedPickingLocationQtyAvailable, item1.getLocInv() + "");
                    }else if (TextUtils.equals("N", ((QuerySkuLocInvEntity) item).getIsFixedPickingLocation())){
                        helper.setText(R.id.item_text1, item1.getLocationCode());
                        helper.setText(R.id.item_text2, item1.getLocInv() + "");
                    }
                }
            };

            RecyclerView itemRecyclerView = ((RecyclerView) helper.getView(R.id.recyclerview1));
            GridLayoutManager layoutManager = new GridLayoutManager(mContext, 1);
            itemRecyclerView.setLayoutManager(layoutManager);
            itemRecyclerView.setAdapter(itemAdapter);
        }
    }
}
