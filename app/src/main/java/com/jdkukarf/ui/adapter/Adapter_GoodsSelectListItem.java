package com.jdkukarf.ui.adapter;

import android.content.Context;
import android.text.Html;
import android.text.TextUtils;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.BaseViewHolder;
import com.jdkukarf.R;
import com.jdkukarf.model.entity.AdvAsndetailsEntity;
import com.jdkukarf.model.entity.AsnDetailsEntity;
import com.jdkukarf.model.entity.AsnHeardResponseEntity;
import com.jdkukarf.model.entity.AsnResponseEntity;
import com.jdkukarf.model.entity.GetQcQualityControlTreeParentIdEntity;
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

import androidx.annotation.LayoutRes;
import androidx.cardview.widget.CardView;

public class Adapter_GoodsSelectListItem extends BaseQuickAdapter<Object, BaseViewHolder> {

    private Boolean isCaseJoin = false;

    public Adapter_GoodsSelectListItem(@LayoutRes int layoutResId, Context context) {
        super(layoutResId);
        this.mContext = context;
    }



    @Override
    protected void convert(BaseViewHolder helper, Object item) {
        if (item instanceof AsnResponseEntity) {
            //扫描商品收货列表
            helper.setText(R.id.tv_orderNo, this.mContext.getString(R.string.commodityCode) + ((AsnResponseEntity) item).getSkuCode());
            helper.setText(R.id.textView0, Html.fromHtml("<font color=\"#999999\">"+mContext.getString(R.string.commodityName)+"</font>" +
                    ((AsnResponseEntity) item).getSkuName()));
            helper.setText(R.id.textView1, Html.fromHtml("<font color=\"#999999\">"+mContext.getString(R.string.PackagingSpecifications)+"</font>" +
                    ((AsnResponseEntity) item).getCdpaFormat()));
            helper.setText(R.id.textView2, Html.fromHtml("<font color=\"#999999\">"+mContext.getString(R.string.PackagingUnit2)+"</font>" +
                    ((AsnResponseEntity) item).getUom()));
            helper.setText(R.id.textView3, Html.fromHtml("<font color=\"#999999\">"+mContext.getString(R.string.PrepaidQuantity)+"</font>" +
                    ((AsnResponseEntity) item).getQtyPlanEa()));
        } else if (item instanceof AsnHeardResponseEntity) {
            //选择入库单号
            helper.setText(R.id.tv_orderNo, this.mContext.getString(R.string.warehouseBill) + ((AsnHeardResponseEntity) item).getAsnNo());
            helper.setText(R.id.textView0, Html.fromHtml("<font color=\"#999999\">"+mContext.getString(R.string.shipperCode)+"</font>" +
                    ((AsnHeardResponseEntity) item).getOwnerCode()));
        } else if (item instanceof OwnerDetailResponseEntity) {
//            switch (((NoSingleBlindSelectActivity) mContext).getActivityTitle()) {
//                case "选择货主":
            if (mContext.getString(R.string.SelectOwner).equals(((NoSingleBlindSelectActivity) mContext).getActivityTitle())) {
                helper.setText(R.id.tv_orderNo, this.mContext.getString(R.string.shipperCode) + ((OwnerDetailResponseEntity) item).getPmCode());
                helper.setText(R.id.textView0, Html.fromHtml("<font color=\"#999999\">" + mContext.getString(R.string.shipperName) + "</font>" +
                        ((OwnerDetailResponseEntity) item).getEbcuNameCn()));
            }

//                    break;
//                case "选择供应商":
            if (mContext.getString(R.string.SelectSupplier).equals(((NoSingleBlindSelectActivity) mContext).getActivityTitle())) {
                if (!TextUtils.isEmpty(((OwnerDetailResponseEntity) item).getEbcuNameEn())) {
                    helper.setText(R.id.tv_orderNo, this.mContext.getString(R.string.VendorCode) + ((OwnerDetailResponseEntity) item).getEbcuNameEn());
                } else {
                    helper.setText(R.id.tv_orderNo, this.mContext.getString(R.string.VendorCode) + ((OwnerDetailResponseEntity) item).getPmCode());
                }
                helper.setText(R.id.textView0, Html.fromHtml("<font color=\"#999999\">" + mContext.getString(R.string.SupplierName4) + "</font>" +
                        ((OwnerDetailResponseEntity) item).getEbcuNameCn()));
            }


//                    break;
//                case "选择承运商":
            if (mContext.getString(R.string.SelectCarrier).equals(((NoSingleBlindSelectActivity) mContext).getActivityTitle())) {
                helper.setText(R.id.tv_orderNo, this.mContext.getString(R.string.CarrierCode2) + ((OwnerDetailResponseEntity) item).getPmCode());
                helper.setText(R.id.textView0, Html.fromHtml("<font color=\"#999999\">"+mContext.getString(R.string.CarrierName4)+"</font>" +
                        ((OwnerDetailResponseEntity) item).getEbcuNameCn()));
            }

//                    break;

        } else if (item instanceof SkuResponseEntity) {
            //选择商品
            helper.setText(R.id.tv_orderNo, this.mContext.getString(R.string.commodityCode) + ((SkuResponseEntity) item).getSkuCode());
            helper.setText(R.id.textView0, Html.fromHtml("<font color=\"#999999\">"+mContext.getString(R.string.commodityName)+"</font>" +
                    ((SkuResponseEntity) item).getSkuName()));
            helper.setText(R.id.textView1, Html.fromHtml("<font color=\"#999999\">"+mContext.getString(R.string.PackagingSpecifications)+"</font>" +
                    ((SkuResponseEntity) item).getCdpaFormat()));
            helper.setText(R.id.textView2, Html.fromHtml("<font color=\"#999999\">"+mContext.getString(R.string.shipperCode)+"</font>" +
                    ((SkuResponseEntity) item).getOwnerCode()));
            helper.setText(R.id.textView3, Html.fromHtml("<font color=\"#999999\">"+mContext.getString(R.string.shipperName)+"</font>" +
                    ((SkuResponseEntity) item).getOwnerName()));
        } else if (item instanceof LocCodeModelResponseEntity) {
            //选择库区
            helper.setGone(R.id.textView1, true);
            helper.setText(R.id.tv_orderNo, this.mContext.getString(R.string.LocationCode2) + ((LocCodeModelResponseEntity) item).getLocCode());
            helper.setText(R.id.textView0, Html.fromHtml("<font color=\"#999999\">"+mContext.getString(R.string.WarehouseArea4)+"</font>" +
                    ((LocCodeModelResponseEntity) item).getZoneCode()));
            helper.setText(R.id.textView1, Html.fromHtml("<font color=\"#999999\">"+mContext.getString(R.string.StorageType4)+"</font>" +
                    ((LocCodeModelResponseEntity) item).getLocType()));
        } else if (item instanceof RfSeleteDetailEntity) {
//            switch (((NoSingleBlindSelectActivity) mContext).getActivityTitle()) {
//                case "选择经手部门":
            if (mContext.getString(R.string.SelectDepartment).equals(((NoSingleBlindSelectActivity) mContext).getActivityTitle())){
                helper.setText(R.id.tv_orderNo, this.mContext.getString(R.string.DepartmentCode2) + ((RfSeleteDetailEntity) item).getCode());
                helper.setText(R.id.textView0, Html.fromHtml("<font color=\"#999999\">"+mContext.getString(R.string.WarehouseArea4)+"</font>" +
                        ((RfSeleteDetailEntity) item).getName()));
            }

//                    break;
//                case "选择单据类型":
            if (mContext.getString(R.string.SelectDocumentType).equals(((NoSingleBlindSelectActivity) mContext).getActivityTitle())) {
                helper.setText(R.id.tv_orderNo, this.mContext.getString(R.string.DocumentCode2) + ((RfSeleteDetailEntity) item).getCode());
                helper.setText(R.id.textView0, Html.fromHtml("<font color=\"#999999\">"+mContext.getString(R.string.DocumentName4)+"</font>" +
                        ((RfSeleteDetailEntity) item).getName()));
            }

//                    break;
//                case "选择项目":
            if (mContext.getString(R.string.SelectProject).equals(((NoSingleBlindSelectActivity) mContext).getActivityTitle())) {
                helper.setText(R.id.tv_orderNo, this.mContext.getString(R.string.ProjectCode3) + ((RfSeleteDetailEntity) item).getCode());
                helper.setText(R.id.textView0, Html.fromHtml("<font color=\"#999999\">"+mContext.getString(R.string.ProjectName4)+"</font>" +
                        ((RfSeleteDetailEntity) item).getName()));
            }

//                    break;
        } else if (item instanceof RfAsnDetailEntity) {
            //查询料号
            helper.setText(R.id.tv_orderNo, this.mContext.getString(R.string.commodityCode) + ((RfAsnDetailEntity) item).getSkuCode());
            helper.setText(R.id.textView0, Html.fromHtml("<font color=\"#999999\">"+mContext.getString(R.string.commodityNumber)+"</font>" +
                    ((RfAsnDetailEntity) item).getQty()));
        } else if (item instanceof TraceIdsEntity) {
            //查询托盘号
            helper.setGone(R.id.textView0, false);
            helper.setText(R.id.tv_orderNo, this.mContext.getString(R.string.trayNo) + ((TraceIdsEntity) item).getTraceId());
        } else if (item instanceof RfU9IdEntity) {
            //选择调入货主
            helper.setText(R.id.tv_orderNo, this.mContext.getString(R.string.shipperCode) + ((RfU9IdEntity) item).getCode());
            helper.setText(R.id.textView0, Html.fromHtml("<font color=\"#999999\">"+mContext.getString(R.string.shipperName)+"</font>" +
                    ((RfU9IdEntity) item).getName()));
        } else if (item instanceof RfU9WhCodeEntity) {
            //选择调入仓库
            helper.setText(R.id.tv_orderNo, R.string.WarehouseCode + ((RfU9WhCodeEntity) item).getU9WhCode());
            helper.setText(R.id.textView0, Html.fromHtml("<font color=\"#999999\">"+mContext.getString(R.string.WarehouseName4)+"</font>" +
                    ((RfU9WhCodeEntity) item).getName()));
        } else if (item instanceof AsnDetailsEntity) {
            //装载号收货--查看
            helper.setGone(R.id.textView1, true);
            helper.setText(R.id.tv_orderNo, this.mContext.getString(R.string.warehouseBill) + ((AsnDetailsEntity) item).getAsnNo());
            helper.setText(R.id.textView0, Html.fromHtml("<font color=\"#999999\">"+mContext.getString(R.string.ProductNumber)+"</font>" +
                    ((AsnDetailsEntity) item).getDef4()));
            helper.setText(R.id.textView1, Html.fromHtml("<font color=\"#999999\">"+mContext.getString(R.string.UnreceivedQuantity)+"</font>" +
                    ((AsnDetailsEntity) item).getQty()));
        } else if (item instanceof AdvAsndetailsEntity) {
            helper.setGone(R.id.textView1, true);
            helper.setText(R.id.tv_orderNo, this.mContext.getString(R.string.MaterialNumber) + ((AdvAsndetailsEntity) item).getSkuCode());
            if (isCaseJoin() == null) {
                helper.setText(R.id.textView0, Html.fromHtml("<font color=\"#999999\">"+mContext.getString(R.string.OrderQuantity)+"</font>" +
                        ((AdvAsndetailsEntity) item).getQty()));
                helper.setText(R.id.textView1, Html.fromHtml("<font color=\"#999999\">"+mContext.getString(R.string.ReceivedQuantity)+"</font>" +
                        ((AdvAsndetailsEntity) item).getScanQty()));
            } else if (isCaseJoin()) {
                helper.setText(R.id.textView0, Html.fromHtml("<font color=\"#999999\">"+mContext.getString(R.string.OrderQuantity)+"</font>" +
                        ((AdvAsndetailsEntity) item).getQty()));
                helper.setText(R.id.textView1, Html.fromHtml("<font color=\"#999999\">"+mContext.getString(R.string.scan_num)+"</font>" +
                        ((AdvAsndetailsEntity) item).getScanQty()));
            } else {
                helper.setText(R.id.textView0, Html.fromHtml("<font color=\"#999999\">"+mContext.getString(R.string.PickingQuantity)+"</font>" +
                        ((AdvAsndetailsEntity) item).getQty()));
                helper.setText(R.id.textView1, Html.fromHtml("<font color=\"#999999\">"+mContext.getString(R.string.PackedQuantity)+"</font>" +
                        ((AdvAsndetailsEntity) item).getScanQty()));
            }
        } else if (item instanceof SkuInfoEntity) {
            //扫描商品收货列表
            helper.setText(R.id.tv_orderNo, this.mContext.getString(R.string.commodityCode) + ((SkuInfoEntity) item).getSkuCode());
            helper.setText(R.id.textView0, Html.fromHtml("<font color=\"#999999\">"+mContext.getString(R.string.commodityName)+"</font>" +
                    ((SkuInfoEntity) item).getSkuName()));
            helper.setText(R.id.textView1, Html.fromHtml("<font color=\"#999999\">"+mContext.getString(R.string.Model)+"</font>" +
                    ((SkuInfoEntity) item).getDef4()));
            helper.setText(R.id.textView2, Html.fromHtml("<font color=\"#999999\">"+mContext.getString(R.string.Specification)+"</font>" +
                    ((SkuInfoEntity) item).getDef5()));
            helper.setText(R.id.textView3, Html.fromHtml("<font color=\"#999999\">"+mContext.getString(R.string.shipperCode)+"</font>" +
                    ((SkuInfoEntity) item).getOwnerCode()));
        }else if (item instanceof RfCostCenterEntity){
            helper.setText(R.id.tv_orderNo, this.mContext.getString(R.string.blindCostCenterCode) + ((RfCostCenterEntity) item).getCostCenterCode());
            helper.setText(R.id.textView0, Html.fromHtml("<font color=\"#999999\">"+mContext.getString(R.string.blindCostCenterCode)+"</font>" +
                    ((RfCostCenterEntity) item).getCostCenterName()));
        }else if (item instanceof GetQcQualityControlTreeParentIdEntity){
            helper.setText(R.id.tv_title0,this.mContext.getString(R.string.wrong_code));
            helper.setText(R.id.tv_content0,((GetQcQualityControlTreeParentIdEntity) item).getCoding());
            helper.setText(R.id.tv_title1,this.mContext.getString(R.string.quality_testing_rules));
            helper.setText(R.id.tv_content1,((GetQcQualityControlTreeParentIdEntity) item).getQualityControlTreeName());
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