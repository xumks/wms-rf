package com.jdkukarf.ui.adapter;

import android.content.Context;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.BaseViewHolder;
import com.jdkukarf.R;
import com.jdkukarf.model.entity.QueryOwnerSkuDetailsEntity;
import com.jdkukarf.model.entity.SerialDetailNewEntity;

import java.util.HashMap;
import java.util.Map;

/**
 * 序列号加入适配器
 */
public class Adapter_TrayInfo_Add extends BaseQuickAdapter<Object, BaseViewHolder> {

    private boolean isRemove = true;
    private boolean isShowRemove = true;
    private Map<String, Double> map = new HashMap<>();

    public Adapter_TrayInfo_Add(Context context) {
        super(R.layout.item_tray_info_add);
        this.mContext = context;
    }

    @Override
    protected void convert(final BaseViewHolder helper, final Object item) {
        if (item instanceof SerialDetailNewEntity) {
            helper.setText(R.id.num, String.valueOf(helper.getAdapterPosition() + 1));//序号
            helper.setText(R.id.trayNo, "托盘号：" + ((SerialDetailNewEntity) item).getTraceId());
            helper.getView(R.id.remove).setEnabled(isRemove);
        } else {
            helper.setGone(R.id.tv_serialTitle, true);
        }
        helper.addOnClickListener(R.id.remove);
    }

    public void setShowRemove(boolean showRemove) {
        isShowRemove = showRemove;
    }

    public void setRemove(boolean remove) {
        isRemove = remove;
    }
}