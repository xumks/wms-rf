package com.jdkukarf.model.api;

/**
 * Author: Jimmy Zhou
 * Date:   2019/01/03
 * Description:
 */
public class ApiServer {

    public static String HostUrl = "";
    public static String AutoUpdateUrl="";
    public static String AutoUpdateVer="";

    /**
     * 登录接口
     **/
    //虚拟登录
    public static String login = "security/login";
    //登录
    public static String WMSRF_UR_QueryLoginMessage = "rfweb/rfController/WMSRF_UR_QueryLoginMessage";

    /**
     * 收货接口
     **/
    // 序列号加入通过送货单号查询入库单号接口
    public static String WMSRF_RC_QueryAsnHeaderByLogisticNo = "rfweb/rfController/WMSRF_RC_QueryAsnHeaderByLogisticNo.shtml";
    //进入序列号采集界面接口
    public static String WMSRF_RC_CreateTraceIdByAsnNo = "rfweb/rfController/WMSRF_RC_CreateTraceIdByAsnNo.shtml";
    //序列号添加查询按钮
    public static String WMSRF_RC_QuerySerialByAsnNoAndSerialNo = "rfweb/rfController/WMSRF_RC_QuerySerialByAsnNoAndSerialNo.shtml";
    //序列号收集收货确认--当前托盘中（跟踪号）存在不同的商品（子件SKU）
    public static String WMSRF_RC_TraceIDValidate = "rfweb/rfController/WMSRF_RC_TraceIDValidate.shtml";
    //序列号收集收货确认
    public static String WMSRF_RC_CreateSerialByAsnNoAndSerialNo = "rfweb/rfController/WMSRF_RC_CreateSerialByAsnNoAndSerialNo.shtml";
    //序列号收集收货确认
    public static String WMSRF_RC_RecevingByAsnNo = "rfweb/rfController/WMSRF_RC_RecevingByAsnNo.shtml";
    //序列号剔除确认按钮
    public static String WMSRF_RC_RemoveSerialByAsnNoAndSerialNo = "rfweb/rfController/WMSRF_RC_RemoveSerialByAsnNoAndSerialNo.shtml";
    //序列号加入识别托盘查询跟踪号接口
    public static String WMSRF_RC_QuerytraceIdByAsnNoAndSerialNo = "rfweb/rfController/WMSRF_RC_QuerytraceIdByAsnNoAndSerialNo.shtml";
    //扫描送货单带出入库单号（第一步）
    public static String WMSRF_RC_CheckAsnIsPalletize = "rfweb/rfController/WMSRF_RC_CheckAsnIsPalletize.shtml";
    //扫描送货单带出入库单号（第一步）改造后
    public static String RfReceiveDeliveryQuery = "rfweb/rfController/RfReceiveDeliveryQuery.shtml";
    //扫描商品收货--第一步获取送货单号
    public static String RfReceiveDeliveryNoteGetLogisticNo = "rfweb/rfController/RfReceiveDeliveryNoteGetLogisticNo.shtml";
    //扫描商品收货--下一步（第二步）
    public static String WMSRF_RC_QueryAsnDetailByTraceIDOrSku = "rfweb/rfController/WMSRF_RC_QueryAsnDetailByTraceIDOrSku.shtml";
    //扫描商品收货--订单收货确认
    public static String WMSRF_RC_SaveAsnDetailByTraceID = "rfweb/rfController/WMSRF_RC_SaveAsnDetailByTraceID.shtml";
    //无单盲收--入库单选择
    public static String WMSRF_QueryAsnHeader = "rfweb/rfController/WMSRF_QueryAsnHeader.shtml";
    //无单盲收--货主选择
    public static String WMSRF_RC_QuerySupplier = "rfweb/rfController/WMSRF_RC_QuerySupplier.shtml";
    //无单盲收--入库单创建
    public static String WMSRF_RC_SaveAsnHeard = "rfweb/rfController/WMSRF_RC_SaveAsnHeard.shtml";
    //无单盲收--商品选择
    public static String WMSRF_RC_QuerySkuByOwner = "rfweb/rfController/WMSRF_RC_QuerySkuByOwner.shtml";
    //无单盲收--库位选择
    public static String WMSRF_RC_QueryLoc = "rfweb/rfController/WMSRF_RC_QueryLoc.shtml";
    //无单盲收--确认收货
    public static String WMSRF_RC_SaveAsnDetail = "rfweb/rfController/WMSRF_RC_SaveAsnDetail.shtml";
    //无单盲收--完全收货
    public static String WMSRF_RC_UpDateAsnHeard = "rfweb/rfController/WMSRF_RC_UpDateAsnHeard.shtml";
    //录入订单信息--经手部门选择、单据类型选择、项目选择
    public static String WMSRF_RC_QuerySelectBox = "rfweb/rfController/WMSRF_RC_QuerySelectBox.shtml";
    //录入订单信息--调拨出库单扫描
    public static String WMSRF_RC_QueryAllotSo = "rfweb/rfController/WMSRF_RC_QueryAllotSo.shtml";
    //录入订单信息--确认
    public static String SaveAsnHeader = "rfweb/rfController/SaveAsnHeader.shtml";
    //录入订单信息--扫描二维码
    public static String checkSkuCode = "rfweb/rfController/checkSkuCode.shtml";
    //录入订单信息--无序列号收货--查询料号
    public static String rfSeeDetail = "rfweb/rfController/rfSeeDetail.shtml";
    //录入订单信息--无序列号收货--确认（勾选删除）
    public static String deleteAsnDetail = "rfweb/rfController/deleteAsnDetail.shtml";
    //录入订单信息--无序列号收货--确认
    public static String SaveAsnDetail = "rfweb/rfController/SaveAsnDetail.shtml";
    //录入订单信息--无序列号收货--收货确认
    public static String rfReceiveByAsnNo = "rfweb/rfController/rfReceiveByAsnNo.shtml";
    //录入订单信息--有序列号收货--确认
    public static String RfCreateSerialByAsnNoAndSerialNo = "rfweb/rfController/RfCreateSerialByAsnNoAndSerialNo.shtml";
    //有单续收--入库单扫描
    public static String checkMixAsnNo = "rfweb/rfController/checkMixAsnNo.shtml";
    //有单续收--关联出入库单号
    public static String GetAsnNoByAllotSo = "rfweb/rfController/GetAsnNoByAllotSo.shtml";
    //有单续收--商品加入--识别托盘
    public static String GetTraceIdByAsnNo = "rfweb/rfController/GetTraceIdByAsnNo.shtml";
    //有单续收--序列号加入--确认
    public static String RfAddSerialByAsnNoAndSerialNo = "rfweb/rfController/RfAddSerialByAsnNoAndSerialNo.shtml";
    //有单续收--序列号剔除--确认
    public static String RfRemoveSerialByAsnNoAndSerialNo = "rfweb/rfController/RfRemoveSerialByAsnNoAndSerialNo.shtml";
    //扫描装载号--下一步
    public static String RfScanLoad = "rfweb/rfController/RfScanLoad.shtml";
    //扫描装载号--一键收货
    public static String rfReceiveByOne = "rfweb/rfController/rfReceiveByOne.shtml";
    //扫描装载号--扫描序列号
    public static String rfScanSerialByLoad = "rfweb/rfController/rfScanSerialByLoad.shtml";
    //扫描装载号--收货确认
    public static String rfReceiveByLoad = "rfweb/rfController/rfReceiveByLoad.shtml";
    //序列号盲收--序列号采集
    public static String WMSRF_RC_QueryOwnerCodeByWorkNoOrSerialNo = "rfweb/rfController/WMSRF_RC_QueryOwnerCodeByWorkNoOrSerialNo.shtml";
    //序列号盲收--确认收货接口
    public static String WMSRF_RC_RecevingBySerials = "rfweb/rfController/WMSRF_RC_RecevingBySerials.shtml";
    //非序列号盲收--扫描序列号
    public static String RfQuerySkuByOwnerSku = "rfweb/rfController/RfQuerySkuByOwnerSku.shtml";
    //非序列号盲收--收货确认
    public static String RfSkuReceiveAsn = "rfweb/rfController/RfSkuReceiveAsn.shtml";
    //非序列号盲收--上架确认(与序列号盲收--上架确认共用)（与研发件序列号收货--上架确认公用）
    public static String RfExecPaTaskByTraceID = "rfweb/rfController/RfExecPaTaskByTraceID.shtml";

    //非序列号盲收--获取收货数校验配置参数
    public static String RfQueryCheckReceiveQtyParameter = "rfweb/rfController/RfQueryCheckReceiveQtyParameter.shtml";
    //预收--预收扫描方法
    public static String RfQueryPreAsnHeader = "rfweb/rfController/RfQueryPreAsnHeader.shtml";
    //预收扫描--确认
    public static String RfCreatePreReceive = "rfweb/rfController/RfCreatePreReceive.shtml";
    //整箱拒收--拒收
    public static String RfRemovePreReceive = "rfweb/rfController/RfRemovePreReceive.shtml";
    //一步收货--收货
    public static String RfQueryPreReceiveAsn = "rfweb/rfController/RfQueryPreReceiveAsn.shtml";
    //一步收货--数量确认获取推荐库位
    public static String RfPreReceiveGetLoc = "rfweb/rfController/RfPreReceiveGetLoc.shtml";
    //一步收货--上架确认
    public static String RfConfirmPreReceive = "rfweb/rfController/RfConfirmPreReceive.shtml";
    //二维码补打--选择商品
    public static String RfGetSkuDetail = "rfweb/rfController/RfGetSkuDetail.shtml";
    //二维码补打--确认获取流水号
    public static String RfGetBillNoByQty = "rfweb/rfController/RfGetBillNoByQty.shtml";
    //序列号调入--序列号采集
    public static String WMSRF_RC_QueryOwnerCodeByWorkNoOrSerialNoOfSerialIn = "rfweb/rfController/WMSRF_RC_QueryOwnerCodeByWorkNoOrSerialNoOfSerialIn.shtml";
    //序列号调入--确认收货接口
    public static String WMSRF_RC_RecevingBySerialsOfSerialIn = "rfweb/rfController/WMSRF_RC_RecevingBySerialsOfSerialIn.shtml";
    //SAP完工入库扫描--确认收货接口
    public static String WMSRF_RC_SAP_RecevingBySerials = "rfweb/sapRfController/WMSRF_RC_RecevingBySerials.shtml";
    //完工入库(有单)扫描--扫描序列号
    public static String WMSRF_RC_InWhRecevingQueryOwnerCodeByWorkNoOrSerialNo = "rfweb/rfController/WMSRF_RC_InWhRecevingQueryOwnerCodeByWorkNoOrSerialNo.shtml";
    //完工入库(有单)扫描--库位打印-获取序列号信息
    public static String WMSRF_RC_PRINT_LOC_GET_SERIAL_INFO = "rfweb/rfController/WMSRF_RC_PRINT_LOC_GET_SERIAL_INFO.shtml";
    //完工入库(有单)扫描--确认收货接口
    public static String WMSRF_RC_InWhRecevingBySerials = "rfweb/sapRfController/WMSRF_RC_InWhRecevingBySerials.shtml";
    //录入订单信息--确认
    public static String SaveAsnHeaderFromSap = "rfweb/rfController/SaveAsnHeaderFromSap.shtml";

    //调入分配--校验装载号是否存在
    public static String WMSRF_RF_CheckLogisticNo = "rfweb/rfController/WMSRF_RF_CheckLogisticNo.shtml";
    //调入分配--调入分配查询
    public static String WMSRF_RF_QuerySoSku = "rfweb/rfController/WMSRF_RF_QuerySoSku.shtml";
    //调入分配--调入分配确认
    public static String WMSRF_RF_TransferInAllocation = "rfweb/rfController/WMSRF_RF_TransferInAllocation.shtml";
    // 调入分配-扫描(分配-拣货-结单)
    public static String rfInAllocationScan = "rfweb/rfController/rfInAllocationScan.shtml";
    // 调入分配-查看
    public static String rfInAllocationQuery = "rfweb/rfController/rfInAllocationQuery.shtml";
    //研发件收货--扫描商品
    public static String RfProductDevelopmentSku = "rfweb/rfController/RfProductDevelopmentSku.shtml";
    //研发件收货--确认收货
    public static String RfProductDevelopmentAsn = "rfweb/rfController/RfProductDevelopmentAsn.shtml";
    //研发件序列号收货--扫描序列号
    public static String RfResearchDevelopmentSerial = "rfweb/rfController/RfResearchDevelopmentSerial.shtml";
    //研发件序列号收货--确认收货
    public static String RfResearchDevelopmentRecevice = "rfweb/rfController/RfResearchDevelopmentRecevice.shtml";
    //送货单序列号收货--显示已收、未收数
    public static String GetScannedAndUnRcvQty = "rfweb/rfController/GetScannedAndUnRcvQty.shtml";


    /**
     * 发货接口
     **/
    //获取货主名称和发货数量
    public static String queryShipment = "rfweb/rfController/WMSRF_SHIP_QueryShipment.shtml";
    public static String saveShipment = "rfweb/rfController/WMSRF_SHIP_SaveShipment.shtml";
    //盲发--调入货主选择框(废弃、不用)
    public static String RfGetU9Id = "rfweb/rfController/RfGetU9Id.shtml";
    //盲发--调入仓库选择框
    public static String RfGetU9WhCode = "rfweb/rfController/RfGetU9WhCode.shtml";
    //盲发--确认(废弃、不用)
    public static String RfCreateBlindShips = "rfweb/rfController/RfCreateBlindShips.shtml";
    //盲发--扫描序列号
    public static String RfScanBlindShips = "rfweb/rfController/RfScanBlindShips.shtml";
    //盲发--取消扫描序列号
    public static String RfScanCancelBlindShips = "rfweb/rfController/RfScanCancelBlindShips.shtml";
    //盲发--发货确认
    public static String RfBlindShips = "rfweb/rfController/RfBlindShips.shtml";


    //SAP盲发--扫描序列号
    public static String RfScanSapBlindShips = "rfweb/rfController/RfSapScanBlindShips.shtml";

    /**
     * 上架接口
     **/
    public static String queryTraceIdAndLocCodeBySerialNo = "rfweb/rfController/WMSRF_RC_QueryTraceIdAndLocCodeBySerialNo.shtml";
    public static String savePutAwayTaskByTraceID = "rfweb/rfController/WMSRF_PA_SavePutAwayTaskByTraceID.shtml";

    /**
     * 拣货接口
     **/
    //校验出库单号，成功跳转到序列号拣货确认页面
    public static String WMSRF_PK_GetPick = "rfweb/rfController/WMSRF_PK_GetPick.shtml";
    //校验序列号是不是存在方法
    public static String WMSRF_PK_CheckSerialNo = "rfweb/rfController/WMSRF_PK_CheckSerialNo.shtml";
    //得到序列号信息
    public static String WMSRF_PK_GetInvBySerialNo = "rfweb/rfController/WMSRF_PK_GetInvBySerialNo.shtml";
    //更新序列号
    public static String WMSRF_PK_UpdateSoSerial = "rfweb/rfController/WMSRF_PK_UpdateSoSerial.shtml";
    //进行拣货确认，返回序列号拣货页面
    public static String WMSRF_PK_SavePick_new = "rfweb/rfController/WMSRF_PK_SavePick_new.shtml";
    //保存异常信息
    public static String RfSavePickLog = "rfweb/rfController/RfSavePickLog.shtml";
    //获取打印箱号
    public static String RfGetPrintInfoByCode = "rfweb/rfController/RfGetPrintInfoByCode.shtml";
    //点击打包按钮，获取箱号用的（暂时没用了）
    public static String RfGetTraceId = "rfweb/rfController/RfGetTraceId.shtml";
    //扫描装载号
    public static String RfPackQuerySoByLogisticNo = "rfweb/rfController/RfPackQuerySoByLogisticNo.shtml";
    //打包--拣货完成
    public static String RfPackToPicking = "rfweb/rfController/RfPackToPicking.shtml";
    //关箱按钮
    public static String RfUpdateTraceId = "rfweb/rfController/RfUpdateTraceId.shtml";
    //扫描商品二维码
    public static String RfPackScanSkuCode = "rfweb/rfController/RfPackScanSkuCode.shtml";
    //确认取消按钮
    public static String RfPackCancelByTraceId = "rfweb/rfController/RfPackCancelByTraceId.shtml";
    //确认装车口
    public static String RfSaveLoadPort = "rfweb/rfController/RfSaveLoadPort.shtml";
    //扫描预约单号
    public static String RfScanAppointNo = "rfweb/rfController/RfScanAppointNo.shtml";
    //装车完成按钮
    public static String RFLoadConfirm = "rfweb/rfController/RFLoadConfirm.shtml";
    //调拨拣货接口
    public static String RFTransferpk = "rfweb/rfController/rfTransferPk.shtml";
    // 拣货扫描序列号，自动结单
    public static String WMSRF_PK_ScanSerialNoAutoConfirm = "rfweb/rfController/WMSRF_PK_ScanSerialNoAutoConfirm.shtml";
    /**
     * 移库接口
     **/
    //序列号移库接口--扫描序列号
    public static String queryMovementSerial = "rfweb/rfController/WMSRF_MV_QueryMovementSerial.shtml";
    //序列号移库接口--确认移库
    public static String saveMovementSerial = "rfweb/rfController/WMSRF_MV_SaveMovementSerial.shtml";
    //序列号移库接口--扫描序列号
    public static String RfQueryMovementSerialByVt = "rfweb/rfController/RfQueryMovementSerialByVt.shtml";
    //序列号移库接口--确认移库
    public static String RfSaveMovementSerialByVt = "rfweb/rfController/RfSaveMovementSerialByVt.shtml";
    //整库位移库
    public static String queryMovement = "rfweb/rfController/WMSRF_MV_QueryMovement.shtml";
    //标准移库
    public static String saveMovement = "rfweb/rfController/WMSRF_MV_SaveMovement.shtml";
    //标准批量移库--选择商品
    public static String RfQuerySkuMovement = "rfweb/rfController/RfQuerySkuMovement.shtml";
    //标准批量移库--扫描商品
    public static String RfScanSkuMovement = "rfweb/rfController/RfScanSkuMovement.shtml";
    //标准批量移库--执行移库
    public static String RfSaveMovement = "rfweb/rfController/RfSaveMovement.shtml";

    /**
     * 盘点接口
     */
    //序列号跟踪
    public static String querySerialTraceAZ = "rfweb/rfController/WMSRF_TE_QuerySerialTraceAZ.shtml";
    public static String querySerialTraceInOutAZ = "rfweb/rfController/WMSRF_TE_QuerySerialTraceInOutAZ.shtml";
    //序列号盘点
    public static String queryTaskCountSerialDetail = "rfweb/rfController/WMSRF_TC_QueryTaskCountSerialDetail.shtml";
    public static String checkInvSerial = "rfweb/rfController/WMSRF_TC_CheckInvSerial.shtml";
    public static String saveTaskCountSerial = "rfweb/rfController/WMSRF_TC_SaveTaskCountSerial.shtml";

    /**
     * 库存查询
     */
    //查询商品库位库存信息
    public static String querySkuLocInv = "rfweb/rfController/WMSRF_INV_QuerySkuLocInv.shtml";
    //查询商库位库存信息
    public static String queryLocInv = "rfweb/rfController/WMSRF_INV_QueryLocInv.shtml";

    /**
     * 个人中心
     **/
    // 保存仓库
    public static String WMSRF_UR_SelectWareHouse = "rfweb/rfController/WMSRF_UR_SelectWareHouse.shtml";

    /**
     * DMS接口
     **/
    // 修改密码
    public static String wsModifyPasswordNew = "oms/user/updatePassword";

    /**
     * 获取字典
     */
    public static String SYS_CODE_MATER_URL = "rfweb/popWinController/getCodeMaster.shtml";

    /**
     * 获取基地
     */
    public static String RF_GET_BASE = "inbweb/oaUserController/queryEsCompany.shtml";

    /**
     * 获取成本中心
     */
    public static String RF_COST_CENTER_CODE = "rfweb/rfController/queryCostCenter.shtml";

    /**
     * 面单打印
     */
    // 校验装载号是不是可操作方法
    public static String RfPrintLabelScanLogisticNo = "rfweb/rfController/RfPrintLabelScanLogisticNo.shtml";
    // 根据条码获取打印信息
    public static String RfPrintLabelScanSerialNumber = "rfweb/rfController/RfPrintLabelScanSerialNumber.shtml";
    public static String RfPrintLabelScanSerialNumberByPicking = "rfweb/rfController/RfPrintLabelScanSerialNumberByPicking.shtml";

    /**
     * QC质检
     */
    // 扫描序列号
    public static String rfQcScanSerialNumber = "rfweb/rfController/rfQcScanSerialNumber.shtml";
    // 质检类型
    public static String getQcQualityControlTreeParentId = "rfweb/rfController/getQcQualityControlTreeParentId.shtml";
    // 缺陷代码
    public static String getQualityControlTreeId = "rfweb/rfController/getQualityControlTreeId.shtml";
    // 确认质检
    public static String rfQcInspectionConfirm = "rfweb/rfController/rfQcInspectionConfirm.shtml";

    /**
     * 备货
     */
    // 备货上架查询
    public static String WMSRF_PA_QueryTraying = "rfweb/rfController/WMSRF_PA_QueryTraying.shtml";
    // 备货上架查询确认
    public static String WMSRF_PA_updateLocStock = "rfweb/rfController/WMSRF_PA_updateLocStock.shtml";
    // 组盘变更查询
    public static String WMSRF_DC_QueryTraying = "rfweb/rfController/WMSRF_DC_QueryTraying.shtml";
    // 组盘变更商品加入确认
    public static String WMSRF_DC_updateTraceId = "rfweb/rfController/WMSRF_DC_updateTraceId.shtml";
    // 组盘变更商品删除确认
    public static String WMSRF_DC_clearTraceId = "rfweb/rfController/WMSRF_DC_clearTraceId.shtml";
    // 组盘变成序列号扫描校验
    public static String WMSRF_DC_CheckTraying = "rfweb/rfController/WMSRF_DC_CheckTraying.shtml";
    // 备货查询--按单查询
    public static String WMSRF_SU_queryStockByLogisticNo = "rfweb/rfController/WMSRF_SU_queryStockByLogisticNo.shtml";
    // 备货查询--按库位查询
    public static String WMSRF_SU_queryStockByLocCode = "rfweb/rfController/WMSRF_SU_queryStockByLocCode.shtml";
    // 备货上架查询
    public static String WMSRF_SU_queryDetailStock = "rfweb/rfController/WMSRF_SU_queryDetailStock.shtml";
    // 备货移库查询
    public static String WMSRF_MOVE_QueryTraying = "rfweb/rfController/WMSRF_MOVE_QueryTraying.shtml";
    // 备货移库确认
    public static String WMSRF_MOVE_updateLocStock = "rfweb/rfController/WMSRF_MOVE_updateLocStock.shtml";
    // 备货-备货标签-识别托盘
    public static String WMSRF_DC_queryDetailStock = "rfweb/rfController/WMSRF_DC_queryDetailStock.shtml";
    // 备货-备货标签-打印
    public static String WMSRF_DC_StockLabelPrint = "rfweb/rfController/WMSRF_DC_StockLabelPrint.shtml";

    //扫描托盘码（rf页面新增识别托盘框）：
    public static String WMSRF_AGV_QueryTraying =  "rfweb/rfController/WMSRF_AGV_QueryTraying.shtml";

    //交接码扫描：
    public static String WMSRF_AGV_QueryLocCode =  "rfweb/rfController/WMSRF_AGV_QueryLocCode.shtml";

    //交接码：
    public static String WMSRF_AGV_CommandConfirmation=  "rfweb/rfController/WMSRF_AGV_CommandConfirmation.shtml";

    // 装车任务取消
    public static String WMSRF_AGV_MOV_TaskConfirmation= "rfweb/rfController/WMSRF_AGV_MOV_TaskConfirmation.shtml";

    // 装车任务取消
    public static String WMSRF_GD_Cancel = "rfweb/rfController/WMSRF_GD_Cancel.shtml";

    // 装车下楼
    public static String WMSRF_GD_CheckLoadOrder= "rfweb/rfController/WMSRF_GD_CheckLoadOrder.shtml";

    // 装车下楼
    public static String WMSRF_GD_ConfirmGD= "rfweb/rfController/WMSRF_GD_ConfirmGD.shtml";

    public static String WMSRF_AGV_MOV_QueryTraying = "rfweb/rfController/WMSRF_AGV_MOV_QueryTraying.shtml";

    /**
     * 装车
     */
    // 取货装车--扫描托盘号获取商品信息
    public static String WMSRF_TL_queryDetailStock = "rfweb/rfController/WMSRF_TL_queryDetailStock.shtml";
    // 取货装车--取货完成
    public static String WMSRF_TL_updateStockLocBytrayCode = "rfweb/rfController/WMSRF_TL_updateStockLocBytrayCode.shtml";
    // 释放托盘--扫描托盘号获取商品信息
    public static String WMSRF_TL_queryDetailTrayingStock = "rfweb/rfController/WMSRF_TL_queryDetailTrayingStock.shtml";
    // 释放托盘--确认数量
    public static String WMSRF_TL_deleteStockLocBytrayCode = "rfweb/rfController/WMSRF_TL_deleteStockLocBytrayCode.shtml";
    // 组托回库--扫描装载号
    public static String WMSRF_TL_querySoHeaderByLogisticNo = "rfweb/rfController/WMSRF_TL_querySoHeaderByLogisticNo.shtml";
    // 组托回库--扫描托盘号
    public static String WMSRF_TL_CheckTrayCode = "rfweb/rfController/WMSRF_TL_CheckTrayCode.shtml";
    // 生成新跟踪号
    public static String WMSRF_TrayBinding = "rfweb/rfController/WMSRF_TrayBinding.shtml";
    // 组托回库--扫描托盘号、序列号
    public static String WMSRF_TL_GetInvBySerialNo = "rfweb/rfController/WMSRF_TL_GetInvBySerialNo.shtml";
    // 组托回库--回车确认
    public static String WMSRF_TL_SaveWmInvStockBySerialNo = "rfweb/rfController/WMSRF_TL_SaveWmInvStockBySerialNo.shtml";
    // 装车-异常任务取消-下一步-数据查询
    public static String getToBeCanceledTaskWork = "rfweb/rfController/getToBeCanceledTaskWork.shtml";
    // 装车-异常任务取消-下一步-任务取消
    public static String cancelTaskWork = "rfweb/rfController/cancelTaskWork.shtml";
    // 装车-提升机口异常-页面数据展示
    public static String getToBeExceHandleTaskWork = "rfweb/rfController/getToBeExceHandleTaskWork.shtml";
    // 装车-提升机口异常-异常处理
    public static String execHandle = "rfweb/rfController/execHandle.shtml";

    /**
     * 分配
     */
    // 装载号分配--查询
    public static String RfLogisticNoAllocNext = "rfweb/rfController/RfLogisticNoAllocNext.shtml";
    // 装载号分配--确认分配
    public static String RfLogisticNoAllocConfirm = "rfweb/rfController/RfLogisticNoAllocConfirm.shtml";
    // 订单波次分配--查询
    public static String RfWaveAllocNext = "rfweb/rfController/RfWaveAllocNext.shtml";
    // 订单波次分配--确认分配
    public static String RfWaveNoAllocConfirm = "rfweb/rfController/RfWaveNoAllocConfirm.shtml";

    /**
     * 拣货派单
     * @Auth: yuxueqing
     * @Date: 2021-12-17 9:32
     */
    //通过出库单号获取装载号
    public static String rfPkScanSoNo = "rfweb/rfController/rfPkScanSoNo.shtml";
    //拣货派单
    public static String rfPkDistribute = "rfweb/rfController/rfPkDistribute.shtml";
    //拣货回单
    public static String rfPkReceipt = "rfweb/rfController/rfPkReceipt.shtml";

    /**
     *
     * @Auth: yuxueqing
     * @Date: 2022-12-18 9:50
     */
    //非园区仓完工-完工移动-检查序列号
    public static String ciMoveCheckSerial = "rfweb/rfController/notBaseCompleteController/move/checkAndSaveSerialNo.shtml";
    //非园区仓完工-完工移动-移除序列号
    public static String removeMoveSerialByPk = "rfweb/rfController/notBaseCompleteController/move/removeMoveSerialByPk.shtml";

    //非园区仓完工-完工装车-下一步
    public static String completeLoadNextStep = "rfweb/rfController/notBaseCompleteController/loading/nextStep.shtml";
    //非园区仓完工-完工装车-检查序列号
    public static String ciLoadCheckSerial = "rfweb/rfController/notBaseCompleteController/loading/checkAndSaveSerialNo.shtml";
    //非园区仓完工-完工装车-移除序列号
    public static String removeLoadSerialByPk = "rfweb/rfController/notBaseCompleteController/loading/removeLoadSerialNoByPk.shtml";
    //非园区仓完工-完工装车-装车确认
    public static String comfireReceive = "rfweb/rfController/notBaseCompleteController/loading/comfireReceive.shtml";
    //非园区仓完工-完工装车-返回时如果没有装车记录则删除装车头信息
    public static String deleteHeaderIfNoScanData = "rfweb/rfController/notBaseCompleteController/loading/deleteHeaderIfNoScanData.shtml";

    //调拨装车-下一步
    public static String transferLoadNextStep = "rfweb/rfController/transferLoadController/nextStep.shtml";
    //调拨装车-检查序列号
    public static String transferLoadCheckSerial = "rfweb/rfController/transferLoadController/checkAndSaveSerialNo.shtml";
    //调拨装车-移除序列号
    public static String removeTransferLoadSerialByPk = "rfweb/rfController/transferLoadController/removeLoadSerialNoByPk.shtml";
    //调拨装车-移除序列号
    public static String removeTransferLoadSerialByTrayNo = "rfweb/rfController/transferLoadController/removeLoadSerialNoByTrayNo.shtml";
    //调拨装车-装车确认
    public static String confirmTransferLd = "rfweb/rfController/transferLoadController/confirmTransferLd.shtml";

    //SAP杂发-检查参数
    public static String checkParamWhenIsWm = "rfweb/rfController/checkParamWhenIsWm.shtml";

    //标准补货
    public static String WMSRF_RP_QueryTask = "rfweb/rfController/WMSRF_RP_QueryTask.shtml";
    //标准补货-确认补货
    public static String WMSRF_RP_SaveTask = "rfweb/rfController/WMSRF_RP_SaveTask.shtml";

    // 装车下楼-扫描预约单生成装车顺序
    public static String rfQueryLoadOrder = "rfweb/rfController/rfQueryLoadOrder.shtml";

    // 跟单扫描条码
    public static String WMSRF_INVENTORY_SAVESCANDATA = "rfweb/rfController/rfInventorySaveScanData.shtml";

    // 序列号取消拣货-扫描序列号
    public static String WMSRF_SERIAL_CANCEL_PICKING_SCAN = "rfweb/rfController/rfSerialCancelPickingScan.shtml";

    // 序列号取消拣货
    public static String WMSRF_SERIAL_CANCEL_PICKING = "rfweb/rfController/rfSerialCancelPicking.shtml";

    // 库存查询-订单库位查询
    public static String rfQueryLocBySaleOrder = "rfweb/rfController/getLocCodeInfoByOrder.shtml";

    // 装车复核-查询
    public static String rfQueryLoadingReview = "rfweb/rfController/rfQueryLoadingReview.shtml";

}
