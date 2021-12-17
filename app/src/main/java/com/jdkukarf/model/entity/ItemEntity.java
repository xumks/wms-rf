package com.jdkukarf.model.entity;

public class ItemEntity extends BaseEntity {

	private String id;
	private String name;
	private String imgUrl;
	private String remark;
	private boolean select;
	private String FID;
	private String Title;
	private String Code;
	private int containerValue;
	private Class startClass;

	private String orderType;
	
	public ItemEntity() {}
	
	public ItemEntity(String Title, String Code){
		this.Title = Title;
		this.Code = Code;
	}

	public ItemEntity(String title, Class startClass) {
		Title = title;
		this.startClass = startClass;
	}

	public ItemEntity(String title, String code, int containerValue) {
		this.Title = title;
		this.Code = code;
		this.containerValue = containerValue;
	}

	public ItemEntity(String id, String title, String code) {
		this.id = id;
		Title = title;
		Code = code;
	}

	public Class getStartClass() {
		return startClass;
	}

	public void setStartClass(Class startClass) {
		this.startClass = startClass;
	}

	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getImgUrl() {
		return imgUrl;
	}

	public void setImgUrl(String imgUrl) {
		this.imgUrl = imgUrl;
	}

	public String getRemark() {
		return remark;
	}

	public void setRemark(String remark) {
		this.remark = remark;
	}

	public boolean isSelect() {
		return select;
	}

	public void setSelect(boolean select) {
		this.select = select;
	}

	public String getFID() {
		return FID;
	}

	public void setFID(String FID) {
		this.FID = FID;
	}

	public String getTitle() {
		return Title;
	}

	public void setTitle(String title) {
		Title = title;
	}

	public String getCode() {
		return Code;
	}

	public void setCode(String code) {
		Code = code;
	}

	public int getContainerValue() {
		return containerValue;
	}

	public void setContainerValue(int containerValue) {
		this.containerValue = containerValue;
	}

	@Override
	public String toString() {
		return "ItemEntity{" +
				"id='" + id + '\'' +
				", name='" + name + '\'' +
				", imgUrl='" + imgUrl + '\'' +
				", remark='" + remark + '\'' +
				", select=" + select +
				", FID='" + FID + '\'' +
				", Title='" + Title + '\'' +
				", Code='" + Code + '\'' +
				", containerValue=" + containerValue +
				", startClass=" + startClass +
				'}';
	}

	public String getOrderType() {
		return orderType;
	}

	public void setOrderType(String orderType) {
		this.orderType = orderType;
	}
}
