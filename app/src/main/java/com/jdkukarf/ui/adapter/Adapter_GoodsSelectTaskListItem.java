package com.jdkukarf.ui.adapter;

import android.content.Context;
import android.text.Html;
import android.text.TextUtils;

import androidx.annotation.ColorInt;
import androidx.annotation.LayoutRes;
import androidx.cardview.widget.CardView;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.BaseViewHolder;
import com.jdkukarf.R;
import com.jdkukarf.model.entity.AdvAsndetailsEntity;
import com.jdkukarf.model.entity.AsnDetailsEntity;
import com.jdkukarf.model.entity.AsnHeardResponseEntity;
import com.jdkukarf.model.entity.AsnResponseEntity;
import com.jdkukarf.model.entity.GetQcQualityControlTreeParentIdEntity;
import com.jdkukarf.model.entity.ItemPutGoodsGoEntity;
import com.jdkukarf.model.entity.LocCodeModelResponseEntity;
import com.jdkukarf.model.entity.OwnerDetailResponseEntity;
import com.jdkukarf.model.entity.RfAsnDetailEntity;
import com.jdkukarf.model.entity.RfCostCenterEntity;
import com.jdkukarf.model.entity.RfSeleteDetailEntity;
import com.jdkukarf.model.entity.RfU9IdEntity;
import com.jdkukarf.model.entity.RfU9WhCodeEntity;
import com.jdkukarf.model.entity.SkuInfoEntity;
import com.jdkukarf.model.entity.SkuResponseEntity;
import com.jdkukarf.model.entity.TraceIdsEntity;
import com.jdkukarf.ui.activity.workbench.goods.NoSingleBlindSelectActivity;

public class Adapter_GoodsSelectTaskListItem extends BaseQuickAdapter<Object, BaseViewHolder> {

    private Boolean isCaseJoin = false;

    public Adapter_GoodsSelectTaskListItem(@LayoutRes int layoutResId, Context context) {
        super(layoutResId);
        this.mContext = context;
    }

    @Override
    protected void convert(BaseViewHolder helper, Object item) {
        if (item instanceof ItemPutGoodsGoEntity) {
            //扫描商品收货列表
            helper.setText(R.id.tv_orderNo,  ((ItemPutGoodsGoEntity) item).getLogisticNo());
            helper.setText(R.id.tv_tray_no,((ItemPutGoodsGoEntity) item).getTraceId());
            helper.setText(R.id.textView1,((ItemPutGoodsGoEntity) item).getCdcmType());

            if(((ItemPutGoodsGoEntity) item).getiSel()==1)
            {
                helper.setBackgroundColor(R.id.carview,mContext.getResources().getColor(R.color.hintColor));
            }
            else {
                helper.setBackgroundColor(R.id.carview,mContext.getResources().getColor(R.color.white));
            }
        }

        setItemCardView(helper);
    }

    private Boolean isCaseJoin() {
        return isCaseJoin;
    }

    public void setCaseJoin(Boolean caseJoin) {
        isCaseJoin = caseJoin;
    }

    private void setItemCardView(BaseViewHolder helper) {
        CardView cv = helper.getView(R.id.carview);
        cv.setRadius(15);//设置图片圆角的半径大小
        cv.setCardElevation(15);//设置阴影部分大小
        cv.setContentPadding(5, 5, 5, 5);//设置图片距离阴影大小
    }
}