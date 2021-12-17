package com.jdkukarf.view;

import com.jdkukarf.model.entity.AsnHeardResponseEntity;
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

import java.util.List;

public interface INoSingleBlindSelectView extends IRecyclerView {

    void initAndClick(Boolean isInit);

    String getActivityTitle();

    String getLocType();

    String getReceiptNo();

    String getOwnerCode();

    String getAsnType();

    String getOrderType();

    String getAsnNo();

    String getTraceId();

    String getWorkNo();

    String getQualityControlTreeParentId();

    void addAllAsnHeard(List<AsnHeardResponseEntity> asnHeardResponse);

    void addDataAsnHeard(List<AsnHeardResponseEntity> asnHeardResponse);

    void addAllOwnerDetail(List<OwnerDetailResponseEntity> ownerDetailResponse);

    void addAllSku(List<SkuResponseEntity> skuResponse);

    void addDataSku(List<SkuResponseEntity> skuResponse);

    void addAllLocCodeModel(List<LocCodeModelResponseEntity> locCodeModelResponse);

    void addAllRfSeleteDetail(List<RfSeleteDetailEntity> rfSeleteDetail);

    void addAllRfAsnDetail(List<RfAsnDetailEntity> rfAsnDetail);

    void addAllTraceIds(List<TraceIdsEntity> traceIds);

    void addAllRfU9Id(List<RfU9IdEntity> rfU9Id);

    void addAllRfU9WhCode(List<RfU9WhCodeEntity> rfU9WhCode);

    void addAllSkuInfo(List<SkuInfoEntity> skuInfo);

    void addDataSkuInfo(List<SkuInfoEntity> skuInfo);

    void addAllRfCostCenterEntity(List<RfCostCenterEntity> rfCostCenterEntitys);

    void addAllGetQcQualityControlTreeParentIdEntity(List<GetQcQualityControlTreeParentIdEntity> getQcQualityControlTreeParentIdEntities);
}
