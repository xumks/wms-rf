package com.jdkukarf.model.entity;

/**
 * Created by Jimmy on 2019/1/21.
 */

public class RfAsnDetailEntity extends BaseEntity {

    public String skuCode ;//商品编码
    public String qty ; //数量

    public String getSkuCode() {
        return skuCode;
    }

    public void setSkuCode(String skuCode) {
        this.skuCode = skuCode;
    }

    public String getQty() {
        return qty;
    }

    public void setQty(String qty) {
        this.qty = qty;
    }
}
