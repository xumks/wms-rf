package com.jdkukarf.ui.adapter;

import android.content.Context;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.BaseViewHolder;
import com.jdkukarf.R;
import com.jdkukarf.model.entity.HomeEntity;
import com.jdkukarf.model.entity.MenuFirstEntity;

import androidx.annotation.LayoutRes;

public class Adapter_Home_Common extends BaseQuickAdapter<Object, BaseViewHolder> {


    public Adapter_Home_Common(@LayoutRes int layoutResId, Context context) {
        super(layoutResId);
        this.mContext = context;
    }

    @Override
    protected void convert(BaseViewHolder helper, Object item) {
        if (item instanceof HomeEntity) {
            //混合盲收
            helper.setBackgroundRes(R.id.ll_home, R.drawable.select);
            helper.setText(R.id.tv_title, ((HomeEntity) item).getTitle());
            helper.setImageResource(R.id.img_title, ((HomeEntity) item).getImg());
        } else if (item instanceof MenuFirstEntity) {
            //首页
            if (((MenuFirstEntity) item).isVisible()) {
                helper.setBackgroundRes(R.id.ll_home, R.drawable.select);
                helper.setText(R.id.tv_title, ((MenuFirstEntity) item).getTitle());
                helper.setImageResource(R.id.img_title, ((MenuFirstEntity) item).getImg());
            } else {
                helper.setBackgroundRes(R.id.ll_home, R.color.itemfocus);
                helper.setGone(R.id.tv_title, false);
                helper.setGone(R.id.img_title, false);
            }

        }
    }
}
