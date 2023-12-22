package com.jdkukarf.ui.adapter;

import android.text.Html;
import androidx.cardview.widget.CardView;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.BaseViewHolder;
import com.jdkukarf.R;
import com.jdkukarf.model.entity.UnAllocationDetailRequest;

public class Adapter_TransferAllocationSelectListItem extends BaseQuickAdapter<UnAllocationDetailRequest, BaseViewHolder> {

    public Adapter_TransferAllocationSelectListItem() {
        super(R.layout.item_un_alloc_list);
    }

    @Override
    protected void convert(BaseViewHolder helper, UnAllocationDetailRequest item) {
        helper.setText(R.id.tv_orderNo, "货号：" + item.getDef4() + "/" + item.getSkuCode());
        helper.setText(R.id.textView1, Html.fromHtml("<font color=\"#999999\">番号：</font>" +
                (item.getLotAtt05() == null ? "" : item.getLotAtt05())));
        helper.setText(R.id.textView2, Html.fromHtml("<font color=\"#999999\">规格：</font>" +
                item.getDef5()));
        helper.setText(R.id.textView3, Html.fromHtml("<font color=\"#999999\">数量：</font>" +
                item.getUnAllocQty()));
        setItemCardView(helper);
    }

    private void setItemCardView(BaseViewHolder helper) {
        CardView cv = helper.getView(R.id.carview);
        cv.setRadius(15);//设置图片圆角的半径大小
        cv.setCardElevation(15);//设置阴影部分大小
        cv.setContentPadding(5, 5, 5, 5);//设置图片距离阴影大小
    }
}