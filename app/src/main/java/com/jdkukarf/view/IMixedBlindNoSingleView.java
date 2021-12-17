package com.jdkukarf.view;

import com.jdkukarf.model.entity.AsnHeardResponseEntity;
import com.jdkukarf.model.entity.QueryAllotSoEntity;
import com.jdkukarf.model.entity.RfSeleteDetailEntity;

public interface IMixedBlindNoSingleView extends IBaseNetView{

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
}
