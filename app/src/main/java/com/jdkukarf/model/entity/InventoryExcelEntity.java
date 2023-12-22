package com.jdkukarf.model.entity;

public class InventoryExcelEntity extends BaseEntity {
    private String location;
    private String goods;
    private String date;
    private String barCode;

    public InventoryExcelEntity() {
    }

    public InventoryExcelEntity(String location, String goods, String date) {
        this.location = location;
        this.goods = goods;
        this.date = date;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public String getGoods() {
        return goods;
    }

    public void setGoods(String goods) {
        this.goods = goods;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public String getBarCode() {
        return barCode;
    }

    public void setBarCode(String barCode) {
        this.barCode = barCode;
    }

    @Override
    public String toString() {
        return "InventoryExcelEntity{" +
                "location='" + location + '\'' +
                ", goods='" + goods + '\'' +
                ", date='" + date + '\'' +
                ", barCode='" + barCode + '\'' +
                '}';
    }
}
