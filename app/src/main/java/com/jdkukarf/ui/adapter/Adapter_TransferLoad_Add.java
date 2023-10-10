package com.jdkukarf.ui.adapter;

import android.content.Context;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.BaseViewHolder;
import com.jdkukarf.R;
import com.jdkukarf.model.entity.QueryOwnerSkuDetailsEntity;
import com.jdkukarf.model.entity.SerialDetailNewEntity;
import com.jdkukarf.model.util.ArithUtil;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 序列号加入适配器
 */
public class Adapter_TransferLoad_Add extends BaseQuickAdapter<Object, BaseViewHolder> {

    private boolean isRemove = true;
    private boolean isShowRemove = true;
    private Map<String, Double> map = new HashMap<>();

    public Adapter_TransferLoad_Add(Context context) {
        super(R.layout.item_transfer_load_add);
        this.mContext = context;
    }

    @Override
    protected void convert(final BaseViewHolder helper, final Object item) {
        if (item instanceof String) {
            helper.setText(R.id.num, String.valueOf(helper.getAdapterPosition() + 1));             //序号
            helper.setText(R.id.serialNumber, String.valueOf(item));   //序号的值
        } else if (item instanceof SerialDetailNewEntity) {
            if (!((SerialDetailNewEntity) item).isSerial()) {
                helper.setGone(R.id.notSerial, true);
                helper.setGone(R.id.tv_serialTitle, false);
                helper.setGone(R.id.serialNumber, false);
                helper.setText(R.id.num, String.valueOf(helper.getAdapterPosition() + 1));             //序号
                helper.setText(R.id.skuCode, this.mContext.getString(R.string.MaterialNumber) + ((SerialDetailNewEntity) item).getSkuCode());
                helper.setText(R.id.qty, this.mContext.getString(R.string.num) + ((SerialDetailNewEntity) item).getQty());
                helper.getView(R.id.remove).setEnabled(isRemove);
            } else {
                helper.setGone(R.id.notSerial, false);
                helper.setGone(R.id.tv_serialTitle, true);
                helper.setGone(R.id.serialNumber, true);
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
        } else if (item instanceof QueryOwnerSkuDetailsEntity) {
            helper.setGone(R.id.tv_serialTitle, false);
            helper.setText(R.id.num, String.valueOf(helper.getAdapterPosition() + 1));             //序号
            helper.setText(R.id.serialNumber, this.mContext.getString(R.string.WorkOrder) + ((QueryOwnerSkuDetailsEntity) item).getWorkNo() +
                    this.mContext.getString(R.string.Quantity2) + ((QueryOwnerSkuDetailsEntity) item).getQty());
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