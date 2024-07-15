package com.jdkukarf.ui.adapter;

import android.content.Context;
import android.text.TextUtils;
import android.widget.TextView;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.BaseViewHolder;
import com.jdkukarf.R;
import com.jdkukarf.model.entity.AdvAsndetailsEntity;
import com.jdkukarf.model.entity.QueryOwnerSkuDetailsEntity;
import com.jdkukarf.model.entity.QueryProductDevelopmentSerialDetailsEntity;
import com.jdkukarf.model.entity.QueryProductDevelopmentSkuDetailsEntity;
import com.jdkukarf.model.entity.RfScanBlindShipsEntity;
import com.jdkukarf.model.entity.SerialDetailEntity;
import com.jdkukarf.model.entity.SkuDetailEntity;

/**
 * Created by Jimmy on 2018-11-14.
 * 序列号加入适配器
 */

public class Adapter_CompleteIn_Add extends BaseQuickAdapter<Object, BaseViewHolder> {

    private boolean isRemove = true;
    private boolean isShowRemove = true;

    public Adapter_CompleteIn_Add(Context context) {
        super(R.layout.item_receive_completein_add);
        this.mContext = context;
    }

    @Override
    protected void convert(final BaseViewHolder helper, final Object item) {
        if (item instanceof String) {
            helper.setText(R.id.num, String.valueOf(helper.getAdapterPosition() + 1));             //序号
            helper.setText(R.id.serialNumber, String.valueOf(item));   //序号的值
        } else if (item instanceof SerialDetailEntity) {
            if (helper.getAdapterPosition() + 1 <= 9) {
                ((SerialDetailEntity) item).setRcvLineNo("000" + (helper.getAdapterPosition() + 1));
            } else if (helper.getAdapterPosition() + 1 >= 10 && helper.getAdapterPosition() + 1 <= 99) {
                ((SerialDetailEntity) item).setRcvLineNo("00" + (helper.getAdapterPosition() + 1));
            } else {
                ((SerialDetailEntity) item).setRcvLineNo("" + (helper.getAdapterPosition() + 1));
            }

            helper.setText(R.id.num, String.valueOf(helper.getAdapterPosition() + 1));             //序号
            helper.setText(R.id.serialNumber, ((SerialDetailEntity) item).getSerialNo());   //序号的值
            helper.setText(R.id.locCode, ((SerialDetailEntity) item).getLocCode());   //推荐库位
            helper.getView(R.id.remove).setEnabled(isRemove);
        } else if (item instanceof RfScanBlindShipsEntity) {
            //盲发的序列号列表
            TextView view = helper.getView(R.id.serialNumber);
            view.setEllipsize(TextUtils.TruncateAt.START);
            helper.setGone(R.id.locCode, true);
            helper.setGone(R.id.tv_serialTitle, false);
            helper.setText(R.id.num, String.valueOf(helper.getAdapterPosition() + 1));             //序号
            helper.setText(R.id.serialNumber, ((RfScanBlindShipsEntity) item).getSerialNo());   //序号的值
            helper.setText(R.id.locCode, ((RfScanBlindShipsEntity) item).getLocCode());   //库位
        } else if (item instanceof QueryOwnerSkuDetailsEntity) {
            helper.setGone(R.id.tv_serialTitle, false);
            helper.setText(R.id.num, String.valueOf(helper.getAdapterPosition() + 1));             //序号
            helper.setText(R.id.serialNumber, this.mContext.getString(R.string.WorkOrder) + ((QueryOwnerSkuDetailsEntity) item).getWorkNo() +
                    this.mContext.getString(R.string.Quantity2) + ((QueryOwnerSkuDetailsEntity) item).getQty());
            helper.getView(R.id.remove).setEnabled(isRemove);
        } else if (item instanceof AdvAsndetailsEntity) {
            //预收的序列号
            helper.setGone(R.id.remove, isShowRemove);//取消打包界面不需要删除按钮
            helper.setGone(R.id.tv_serialTitle, false);
            helper.setGone(R.id.locCode, true);
            helper.setText(R.id.num, String.valueOf(helper.getAdapterPosition() + 1));             //序号
            if (TextUtils.isEmpty(((AdvAsndetailsEntity) item).getQcCode())) {
                //商品
                helper.setText(R.id.serialNumber, ((AdvAsndetailsEntity) item).getSkuCode());
            } else {
                //箱号
                helper.setText(R.id.serialNumber, ((AdvAsndetailsEntity) item).getQcCode());
            }
            //数量
            helper.setText(R.id.locCode, ("" + ((AdvAsndetailsEntity) item).getScanQty()).replace(".0", ""));
        } else if (item instanceof QueryProductDevelopmentSkuDetailsEntity) {
            helper.setGone(R.id.tv_serialTitle, false);
            helper.setGone(R.id.locCode, true);
            helper.setText(R.id.num, String.valueOf(helper.getAdapterPosition() + 1));             //序号
            helper.getView(R.id.remove).setEnabled(isRemove);
            //商品
            helper.setText(R.id.serialNumber, ((QueryProductDevelopmentSkuDetailsEntity) item).getLotAtt05());
            //数量
            helper.setText(R.id.locCode, "" + ((QueryProductDevelopmentSkuDetailsEntity) item).getQty());
        } else if (item instanceof QueryProductDevelopmentSerialDetailsEntity) {
            if (helper.getAdapterPosition() + 1 <= 9) {
                ((QueryProductDevelopmentSerialDetailsEntity) item).setRcvLineNo("000" + (helper.getAdapterPosition() + 1));
            } else if (helper.getAdapterPosition() + 1 >= 10 && helper.getAdapterPosition() + 1 <= 99) {
                ((QueryProductDevelopmentSerialDetailsEntity) item).setRcvLineNo("00" + (helper.getAdapterPosition() + 1));
            } else {
                ((QueryProductDevelopmentSerialDetailsEntity) item).setRcvLineNo("" + (helper.getAdapterPosition() + 1));
            }

            helper.setText(R.id.num, String.valueOf(helper.getAdapterPosition() + 1));             //序号
            helper.setText(R.id.serialNumber, ((QueryProductDevelopmentSerialDetailsEntity) item).getSerialNo());   //序号的值
            helper.getView(R.id.remove).setEnabled(isRemove);
        } else if (item instanceof SkuDetailEntity) {
            helper.setGone(R.id.tv_serialTitle, false);
            helper.setText(R.id.num, String.valueOf(helper.getAdapterPosition() + 1));             //序号
            helper.setText(R.id.serialNumber, this.mContext.getString(R.string.PartNumber) + ((SkuDetailEntity) item).getSkuCode() + this.mContext.getString(R.string.Quantity2) + ((SkuDetailEntity) item).getQty());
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