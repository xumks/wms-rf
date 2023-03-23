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
        helper.setGone(R.id.tv_traceIdTitle, false);
        helper.setText(R.id.num, String.valueOf(helper.getAdapterPosition() + 1));             //序号
        helper.setText(R.id.traceId, "跟踪号：J00028932112HGDM");
        helper.getView(R.id.remove).setEnabled(isRemove);

        helper.addOnClickListener(R.id.remove);
    }

    public void setShowRemove(boolean showRemove) {
        isShowRemove = showRemove;
    }

    public void setRemove(boolean remove) {
        isRemove = remove;
    }
}