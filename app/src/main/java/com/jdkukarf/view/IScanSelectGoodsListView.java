package com.jdkukarf.view;

import com.jdkukarf.model.entity.AsnResponseEntity;

import java.util.List;

public interface IScanSelectGoodsListView extends IRecyclerView {

    String getReceiptNo();

    void addAllAsn(List<AsnResponseEntity> asnResponse);

    Boolean isTotal();
}
