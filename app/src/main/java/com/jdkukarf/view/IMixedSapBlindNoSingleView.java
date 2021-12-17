package com.jdkukarf.view;

import com.jdkukarf.model.entity.AsnHeardResponseEntity;
import com.jdkukarf.model.entity.ItemEntity;
import com.jdkukarf.model.entity.QueryAllotSoEntity;
import com.jdkukarf.model.entity.RfSeleteDetailEntity;

import java.util.ArrayList;

public interface IMixedSapBlindNoSingleView extends IBaseNetView{

    String getAsnType();

    String getOwnerCode();

    String getDef7();

    String getDef8();

    String getDepartment();

    String getSoNo();

    String getInOrganization();

    String getOutOrganization();

    String getU9WhCode();

    RfSeleteDetailEntity getDocumentType();

    void setWarehouseReceiptNoView(QueryAllotSoEntity queryAllotSoEntity);

    void setAsnHeardView(AsnHeardResponseEntity asnHeardResponseEntity);

    String getCostCenter();

    String getMoveType();

    String getOrderSubType();

    String initSelectData(String cfgKey, ArrayList<ItemEntity> itemEntityList);
}
