package com.jdkukarf.ui.adapter;

import android.content.Context;
import android.text.Html;
import android.text.TextUtils;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.BaseViewHolder;
import com.jdkukarf.R;
import com.jdkukarf.global.Constants;
import com.jdkukarf.model.entity.SkuDetailResponseEntity;
import com.jdkukarf.model.entity.SkuDetailsEntity;
import com.jdkukarf.model.entity.TransferDetailEntity;
import com.jdkukarf.model.entity.TransferProductEntity;

import androidx.annotation.LayoutRes;
import androidx.cardview.widget.CardView;

public class Adapter_Move extends BaseQuickAdapter<Object, BaseViewHolder> {

    private int status;

    public Adapter_Move(@LayoutRes int layoutResId, Context context, int status) {
        super(layoutResId);
        this.status = status;
        this.mContext = context;
    }

    @Override
    protected void convert(BaseViewHolder helper, Object item) {
        if (item instanceof TransferProductEntity) {
            //序列号移库商品清单
            helper.setText(R.id.item_serialNo, ((TransferProductEntity) item).getSerialNo());
            helper.setText(R.id.item_locCode, ((TransferProductEntity) item).getLocCode());
            if (!TextUtils.isEmpty(((TransferProductEntity) item).getMvStatus())) {
                helper.setGone(R.id.item_status, true);
                helper.setText(R.id.item_status, ((TransferProductEntity) item).getMvStatus().equals("0") ? this.mContext.getString(R.string.TransferStatus3) : this.mContext.getString(R.string.TransferStatus4));
            } else {
                helper.setGone(R.id.item_status, false);
            }
        } else if (item instanceof TransferDetailEntity) {
            switch (status) {
                case Constants.TRANSFERENTIRELOC://库存查询
                    helper.setText(R.id.ebcuNameCn, ((TransferDetailEntity) item).getOwnerName());//货主
                    helper.setText(R.id.skuCode, ((TransferDetailEntity) item).getSkuCode());//商品编码
                    helper.setText(R.id.skuName, ((TransferDetailEntity) item).getSkuName());//商品名称
                    helper.setText(R.id.fmLoc, ((TransferDetailEntity) item).getLocCode());//库位
                    helper.setText(R.id.lotNum, ((TransferDetailEntity) item).getLotNum());//批次号
                    helper.setText(R.id.mvWeight, ((TransferDetailEntity) item).getWeight().toString().trim());//库存重量
                    helper.setText(R.id.cdprQuantity, ((TransferDetailEntity) item).getQty().toString().trim());//总数量
                    helper.setText(R.id.qtyAvailable, ((TransferDetailEntity) item).getQtyAvailable().toString().trim());//可用数量

                    helper.addOnClickListener(R.id.btn_moreInfo);
                    break;
                case Constants.TRANSFERSTANDARDLOTNUM://选择批次号
                    helper.setText(R.id.lotNum, ((TransferDetailEntity) item).getLotNum());//批次号
                    helper.setText(R.id.cdprQuantity, ((TransferDetailEntity) item).getQty().toString().trim());//数量

                    helper.addOnClickListener(R.id.btn_choose);
                    break;
                case Constants.TRANSFERSTANDARDSKU://选择商品
                    helper.setText(R.id.skuCode, ((TransferDetailEntity) item).getSkuCode());//商品编码
                    helper.setText(R.id.skuName, ((TransferDetailEntity) item).getSkuName());//商品名称
                    helper.setText(R.id.fmLoc, ((TransferDetailEntity) item).getLocCode());//库位
                    helper.setText(R.id.lotNum, ((TransferDetailEntity) item).getLotNum());//批次号
                    helper.setText(R.id.qtyAvailable, ((TransferDetailEntity) item).getQtyAvailable().toString().trim());//可用数量

                    helper.setText(R.id.poNo, ((TransferDetailEntity) item).getLotAtt08().toString().trim());//销售单号
                    helper.setText(R.id.poLineNo, ((TransferDetailEntity) item).getLotAtt09().toString().trim());//销售单行号
                    helper.setText(R.id.ownerCode, ((TransferDetailEntity) item).getOwnerCode().toString().trim());//货主
                    helper.setText(R.id.modelNo, ((TransferDetailEntity) item).getLotAtt05().toString().trim());//番号

                    helper.addOnClickListener(R.id.btn_choose);
                    break;
            }
        } else if (item instanceof SkuDetailsEntity) {
            helper.setText(R.id.tv_orderNo, this.mContext.getString(R.string.commodityCode) + ((SkuDetailsEntity) item).getCode());
            helper.setText(R.id.textView0, Html.fromHtml("<font color=\"#999999\">"+mContext.getString(R.string.commodityName)+"</font>" +
                    ((SkuDetailsEntity) item).getName()));

            helper.addOnClickListener(R.id.carview);
            setItemCardView(helper);
        } else if (item instanceof SkuDetailResponseEntity) {
            helper.setGone(R.id.remove, true);
            helper.setGone(R.id.textView1, true);

            helper.setText(R.id.tv_orderNo, this.mContext.getString(R.string.commodityCode) + ((SkuDetailResponseEntity) item).getSkuCode());
            helper.setText(R.id.textView0, Html.fromHtml("<font color=\"#999999\">"+mContext.getString(R.string.Owner2)+"</font>" +
                    ((SkuDetailResponseEntity) item).getOwnerName()));
            helper.setText(R.id.textView1, Html.fromHtml("<font color=\"#999999\">"+mContext.getString(R.string.num)+"</font>" +
                    ((SkuDetailResponseEntity) item).getQty()));

            helper.addOnClickListener(R.id.remove);
        }
    }

    private void setItemCardView(BaseViewHolder helper) {
        CardView cv = helper.getView(R.id.carview);
        cv.setRadius(15);//设置图片圆角的半径大小
        cv.setCardElevation(15);//设置阴影部分大小
        cv.setContentPadding(5, 5, 5, 5);//设置图片距离阴影大小
    }
}
