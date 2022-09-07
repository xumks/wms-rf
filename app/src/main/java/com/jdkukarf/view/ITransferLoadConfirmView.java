package com.jdkukarf.view;

import com.jdkukarf.model.entity.EsCompany;
import com.jdkukarf.model.entity.ItemEntity;
import com.jdkukarf.model.entity.SerialDetailNewEntity;

import java.util.ArrayList;
import java.util.Set;

public interface ITransferLoadConfirmView extends IBaseNetView {

    ///使序列号框启用并聚焦
    void requestSerialNumFocus();

    void initData();

    void initView();

    void playErrorSoundPool();

    // 获取序列号
    String getSerialNumber();

    // 向适配器中插入数据
    void addAdapterData(SerialDetailNewEntity entity);

    // 删除适配器中数据
    void removeAdaptData(int position);

    // 设置调出装车单号
    void setLdNo(String ldNo);

    // 获取调出装车单号
    String getLdNo();

    // 获取装载号
    String getEdLogisticsNo();

    void disableQtyAndConfirm();

    void enableQtyAndConfirm();

    public SerialDetailNewEntity getSerialDetailEntity();

    public void setSerialDetailEntity(SerialDetailNewEntity serialDetailEntity);

    // 非序列号管理产品，手动向适配器加入数据
    void addAdapterDataManual(SerialDetailNewEntity serialDetailEntity, Boolean addFlag);

    // 获取数量
    public Integer getQty();

    // 跳转到上个页面
    void toLastPage();

    // 获取托盘号
    String getTrayNo();

    // 托盘号获取焦点
    void requestTrayNoFocus();

    // 删除托盘信息
    void removeTrayAdaptData(int position);

    void removeSkuAdaptData(String traceId);

    void removeTrayAdaptDataByIds(String traceId,Boolean flag);

    /**
     * 初始化仓库下拉列表
     *
     * @param itemEntityList
     */
    void initWhSelectData(ArrayList<ItemEntity> itemEntityList);

    /**
     * 初始化基地下拉列表
     *
     * @param esCompanyList
     */
    void initBaseSelectData(ArrayList<EsCompany> esCompanyList);

    /**
     * 获取基地
     */
    String getBaseId();

    /**
     * 获取仓库
     */
    String getWhId();

    /**
     * 默认选中当前基地
     */
    void setDefaultBase();

    /**
     * 获取焦点,序列号为空时，聚焦托盘号上；托盘号为空时聚焦序列号上；都不为空时，聚焦托盘号上
     */
    void requestFocus();
}
