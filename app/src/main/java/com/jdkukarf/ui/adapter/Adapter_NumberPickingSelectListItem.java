package com.jdkukarf.ui.adapter;

import android.text.Html;
import android.text.TextUtils;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.BaseViewHolder;
import com.jdkukarf.R;
import com.jdkukarf.model.entity.SerialDetailRequest;

import androidx.cardview.widget.CardView;

public class Adapter_NumberPickingSelectListItem extends BaseQuickAdapter<SerialDetailRequest, BaseViewHolder> {

    public Adapter_NumberPickingSelectListItem() {
        super(R.layout.item_goods_list);
    }

    @Override
    protected void convert(BaseViewHolder helper, SerialDetailRequest item) {
        helper.setText(R.id.tv_orderNo, this.mContext.getString(R.string.ProductNumber) + item.getDef4() + "/" + item.getSkuCode());
        helper.setText(R.id.textView0, Html.fromHtml("<font color=\"#999999\">"+mContext.getString(R.string.serialNo)+"</font>" +
                (TextUtils.isEmpty(item.getSerialNo())?item.getParentSerialNo():item.getSerialNo())));
        helper.setText(R.id.textView01, Html.fromHtml("<font color=\"#999999\">"+mContext.getString(R.string.commodityName)+"</font>" +
                item.getSkuName()));
        helper.setText(R.id.textView1, Html.fromHtml("<font color=\"#999999\">"+mContext.getString(R.string.IDNumber)+"</font>" +
                (item.getLotAtt05() == null ? "" : item.getLotAtt05())));
        helper.setText(R.id.textView2, Html.fromHtml("<font color=\"#999999\">"+mContext.getString(R.string.location)+"</font>" +
                item.getLocCode()));
        helper.setText(R.id.textView3, Html.fromHtml("<font color=\"#999999\">"+mContext.getString(R.string.num)+"</font>" +
                item.getQtyUnpkEa()));
        setItemCardView(helper);
    }

    private void setItemCardView(BaseViewHolder helper) {
        CardView cv = helper.getView(R.id.carview);
        cv.setRadius(15);//设置图片圆角的半径大小
        cv.setCardElevation(15);//设置阴影部分大小
        cv.setContentPadding(5, 5, 5, 5);//设置图片距离阴影大小
    }
}