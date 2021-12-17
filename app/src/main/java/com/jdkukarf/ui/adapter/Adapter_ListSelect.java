package com.jdkukarf.ui.adapter;


import android.content.Context;
import android.text.TextUtils;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.BaseViewHolder;
import com.jdkukarf.R;
import com.jdkukarf.model.entity.ItemEntity;

import androidx.annotation.LayoutRes;

public class Adapter_ListSelect extends BaseQuickAdapter<Object, BaseViewHolder> {


    public Adapter_ListSelect(@LayoutRes int layoutResId, Context context) {
        super(layoutResId);
        this.mContext = context;
    }

    @Override
    protected void convert(BaseViewHolder helper, Object item) {
        if (item instanceof ItemEntity) {
            if (!TextUtils.isEmpty(((ItemEntity) item).getRemark())) {
                if ("ServerChange".equals(((ItemEntity) item).getRemark())) {
                    helper.setText(R.id.lblText, ((ItemEntity) item).getTitle());
                }
            } else {
                if (!TextUtils.isEmpty(((ItemEntity) item).getTitle())) {
                    helper.setText(R.id.lblText, ((ItemEntity) item).getTitle());
                } else {
                    helper.setText(R.id.lblText, ((ItemEntity) item).getName());
                }
            }
        }
    }
}