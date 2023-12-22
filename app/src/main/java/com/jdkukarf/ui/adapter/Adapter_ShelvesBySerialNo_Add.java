package com.jdkukarf.ui.adapter;

import android.content.Context;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.BaseViewHolder;
import com.jdkukarf.R;


/**
 * 序列号上架
 */
public class Adapter_ShelvesBySerialNo_Add extends BaseQuickAdapter<Object, BaseViewHolder> {

    private boolean isRemove = true;
    private boolean isShowRemove = true;

    public Adapter_ShelvesBySerialNo_Add(Context context) {
        super(R.layout.item_shelves_by_serial_no_add);
        this.mContext = context;
    }

    @Override
    protected void convert(final BaseViewHolder helper, final Object item) {
        if (item instanceof String) {
            helper.setGone(R.id.tv_traceIdTitle, false);
            helper.setText(R.id.num, String.valueOf(helper.getAdapterPosition() + 1));
            helper.setText(R.id.traceId, this.mContext.getString(R.string.traceId) + item);
            helper.getView(R.id.remove).setEnabled(isRemove);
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