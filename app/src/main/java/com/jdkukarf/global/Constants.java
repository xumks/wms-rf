package com.jdkukarf.global;

import java.util.List;

/**
 * Author: Jimmy Zhou
 * Date:   2018/11/12
 * Description:全局变量
 */
public class Constants {

    public static final int PAGE_SIZE = 10;
    public static final String PHONE = "phone";
    public static final String USER = "user";
    public static final String PASSWORD = "password";
    public static final String HOSTURL = "HostUrl";
    public static final String RememberPwd = "RememberPwd";
    public static final String USERNAME = "username";
    public static final String VERSION = "version";
    public static final String LANGUAGE_CODE = "languageCode";

    public static final String AUTOUPDATEURL = "autoUpdateUrl";
    public static final String AUTOUPDATEVER = "autoUpdateVer";


    // 系统语言 英语：en  中文：zh  越南语: vi
    public static String SYSTEM_LANGUAGE = "zh";

    /**
     * 语言类型
     */
    public static class SystemLanguage {
        public static final String ZH = "zh_CN";
        public static final String EN = "en_US";
        public static final String VI = "vi_VN";
        public static final String ES = "es_MX";
    }

    public static String getSystemLanguage() {
        if (SYSTEM_LANGUAGE == "en") {
            return SystemLanguage.EN;
        }
        if (SYSTEM_LANGUAGE == "zh") {
            return SystemLanguage.ZH;
        }
        if (SYSTEM_LANGUAGE == "vi") {
            return SystemLanguage.VI;
        }
        if (SYSTEM_LANGUAGE == "es") {
            return SystemLanguage.ES;
        }

        return SystemLanguage.ZH;
    }

    //主页item
    public static final String GOODS = "GOODS";
    public static final String SHELVES = "SHELVES";
    public static final String PICKING = "PICKING";
    public static final String DELIVERY = "DELIVERY";
    public static final String INVENTORY = "INVENTORY";
    public static final String MOVE = "MOVE";
    public static final String INVENTORY_SEARCH = "INVENTORY_SEARCH";
    public static final String QUANLITY_TESTING = "QUANLITY_TESTING";
    public static final String PREPARE_GOODS = "PREPARE_GOODS";
    public static final String LOAD_VEHICLE = "LOAD_VEHICLE";
    public static final String ALLOCATION = "ALLOCATION";
    public static final String NOT_BASE_WH = "NOT_BASE_WH";//非园区仓完工
    public static final String REPLENISH_GOODS = "REPLENISH_GOODS";//补货
    //数量
    public static final String DECIMAL_QUANTITY = "DECIMAL_QUANTITY";

    public static final int BLUETOOTH_CODE = 1111;//打开蓝牙

    public static final int SHIPPER_CODE = 1001;//选择货主
    public static final int SUPPLIER_CODE = 1002;//选择供应商
    public static final int CARRIERS_CODE = 1003;//选择承运商
    public static final int WAREHOUSE_CODE = 1004;//选择入库单
    public static final int COMMODITY_CODE = 1005;//选择商品编码
    public static final int LOCATION_CODE = 1006;//选择库位
    public static final int HANDLINGDEPARTMENT_CODE = 1007;//选择经手部门
    public static final int DOCUMENTTYPE_CODE = 1008;//选择单据类型
    public static final int PROJECT_CODE = 1009;//选择项目
    public static final int QUERYMATERIALS_CODE = 1010;//查询料号
    public static final int PALLET_CODE = 1011;//查询料号
    public static final int TRANSFERRED_OWNER_CODE = 1013;//调入货主
    public static final int TRANSFERRED_WAREHOUSE_CODE = 1014;//调入仓库
    public static final int QUALITY_TESTING_RULES_CODE = 1016;//选择质检细则

    public static final int COST_CENTER_CODE = 1015;//选择项目

    public static final int INVENTORY_CODE = 1012;//查看

    public static final int TRANSFERENTIRELOC = 1101;//库存查询
    public static final int TRANSFERSTANDARDLOTNUM = 1102;//选择批次号
    public static final int TRANSFERSTANDARDSKU = 1103;//选择商品

    public static final String BROADCAST_ACTION = "broadcastAction";
    public static final String BROADCAST_CODE = "broadcastCode";

    public static String BIGDATA = "";
    public static List<String> REPLACESKU;

    //测试环境
    public static String HostUrlTest = "http://10.5.164.31:4445/wms-web/";
    public static String HostUrlUat = "http://uat-wms.k8s.kukasofa.com:8080/wms-web/";
    //生产环境
    public static String HostUrlProduction = "https://wms.kukasofa.com/wms-web/";
    //    public static String HostUrlProduction = "http://10.5.161.141:2000/wms-web/";
    //    public static String HostUrlProduction = "https://wms-uat.kukasofa.com:9443/wms-web/";

    //测试环境
    //    public static String HostUrlSapTest = "http://47.99.55.72/sap_rf_web_test/";
    public static String HostUrlSapTest = "http://47.99.55.72/rf_web/";
    public static String HostUrlSapTestLocal = "http://192.168.1.110:8081/chainwork-wms-rf-web/";

    // SUP-WMS PROD
    public static String HOST_URL_SUP_WMS = "https://supwms.kukasofa.com:4433/wms-web/";
    public static String HOST_URL_SUP_WMS_UAT = "http://uat-sup-wms.k8s.kukasofa.com:8080/wms-web/";
    public static String HOST_URL_YN_WMS_UAT = "http://ynwms.kukasofa.com:8080/wms-web/";
    public static String HOST_URL_MXG_WMS_UAT = "http://mxgwms.kukasofa.com:8080/wms-web/";
    public static String HOST_URL_USA_WMS_UAT = "http://usawms.kukasofa.com:8070/wms-web/";


    //自动更新请求地址
    //国内
    public static final String AUTO_UPDATE_URL_WMS = "https://kuka-jdc-update.oss-cn-hangzhou.aliyuncs.com/WMSJDC.apk";
    public static final String AUTO_UPDATE_VER_WMS = "https://kuka-jdc-update.oss-cn-hangzhou.aliyuncs.com/ver.properties";
    //越南
    public static final String AUTO_UPDATE_URL_YN_WMS = "https://kuka-jdc-update.oss-cn-hangzhou.aliyuncs.com/yn_wms/WMSJDC.apk";
    public static final String AUTO_UPDATE_VER_YN_WMS = "https://kuka-jdc-update.oss-cn-hangzhou.aliyuncs.com/yn-wms/ver.properties";
    //墨西哥
    public static final String AUTO_UPDATE_URL_MXG_WMS = "https://kuka-jdc-update.oss-cn-hangzhou.aliyuncs.com/mxg-wms/WMSJDC.apk";
    public static final String AUTO_UPDATE_VER_MXG_WMS = "https://kuka-jdc-update.oss-cn-hangzhou.aliyuncs.com/mxg-wms/ver.properties";
    //美国
    public static final String AUTO_UPDATE_URL_USA_WMS = "https://kuka-jdc-update.oss-cn-hangzhou.aliyuncs.com/usa-wms/WMSJDC.apk";
    public static final String AUTO_UPDATE_VER_USA_WMS = "https://kuka-jdc-update.oss-cn-hangzhou.aliyuncs.com/usa-wms/ver.properties";

    public static Long currentTime = 0l;

}
