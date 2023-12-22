package com.jdkukarf.ui.adapter;

import android.content.Context;
import android.text.TextUtils;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.BaseViewHolder;
import com.jdkukarf.R;
import com.jdkukarf.model.entity.SerialDetailNewEntity;

/**
 * 序列号加入适配器
 */
public class Adapter_CompleteMove_Add extends BaseQuickAdapter<Object, BaseViewHolder> {

    private boolean isRemove = true;
    private boolean isShowRemove = true;

    public Adapter_CompleteMove_Add(Context context) {
        super(R.layout.item_complete_move_add);
        this.mContext = context;
    }

    @Override
    protected void convert(final BaseViewHolder helper, final Object item) {
        if (item instanceof String) {
            helper.setText(R.id.num, String.valueOf(helper.getAdapterPosition() + 1));             //序号
            helper.setText(R.id.serialNumber, String.valueOf(item));   //序号的值
        } else if (item instanceof SerialDetailNewEntity) {
            if (TextUtils.isEmpty(((SerialDetailNewEntity) item).getSerialNo())) {
                helper.setGone(R.id.tv_serialTitle, false);
                helper.setText(R.id.num, String.valueOf(helper.getAdapterPosition() + 1));             //序号
                helper.setText(R.id.serialNumber, this.mContext.getString(R.string.PartNumber) + ((SerialDetailNewEntity) item).getSkuCode() +
                        this.mContext.getString(R.string.Quantity2) + ((SerialDetailNewEntity) item).getQty());
                helper.getView(R.id.remove).setEnabled(isRemove);
            } else {
                if (helper.getAdapterPosition() + 1 <= 9) {
                    ((SerialDetailNewEntity) item).setRcvLineNo("000" + (helper.getAdapterPosition() + 1));
                } else if (helper.getAdapterPosition() + 1 >= 10 && helper.getAdapterPosition() + 1 <= 99) {
                    ((SerialDetailNewEntity) item).setRcvLineNo("00" + (helper.getAdapterPosition() + 1));
                } else {
                    ((SerialDetailNewEntity) item).setRcvLineNo("" + (helper.getAdapterPosition() + 1));
                }

                helper.setText(R.id.num, String.valueOf(helper.getAdapterPosition() + 1));             //序号
                helper.setText(R.id.serialNumber, ((SerialDetailNewEntity) item).getSerialNo());   //序号的值
                helper.getView(R.id.remove).setEnabled(isRemove);
            }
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