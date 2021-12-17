package com.jdkukarf.ui.adapter;

import android.content.Context;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.BaseViewHolder;
import com.jdkukarf.R;
import com.jdkukarf.model.entity.QcScanSerialNumberEntity;


import androidx.annotation.NonNull;

public class Adapter_Quality  extends BaseQuickAdapter<Object, BaseViewHolder> {
    public Adapter_Quality(int layoutResId, Context context) {
        super(layoutResId);
        this.mContext = context;
    }


    @Override
    protected void convert(@NonNull BaseViewHolder helper, Object item) {
        if (item instanceof QcScanSerialNumberEntity) {
            helper.setText(R.id.item_serialNo, ((QcScanSerialNumberEntity) item).getRealSerialNumber());
            helper.setText(R.id.item_goodsCode, ((QcScanSerialNumberEntity) item).getSkuCode());
            helper.setText(R.id.item_goodsName, ((QcScanSerialNumberEntity) item).getSkuName());
            helper.setText(R.id.item_num, ((QcScanSerialNumberEntity) item).getNumber());
            helper.addOnClickListener(R.id.remove);
        }
    }
}
