package com.jdkukarf.ui.fragment;

import android.view.View;

import com.alibaba.fastjson.JSON;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.jdkukarf.R;
import com.jdkukarf.global.Constants;
import com.jdkukarf.model.base.BaseFragment;
import com.jdkukarf.model.entity.DataEntity;
import com.jdkukarf.model.entity.ItemEntity;
import com.jdkukarf.model.entity.MenuFirstEntity;
import com.jdkukarf.model.entity.MenuSecondEntity;
import com.jdkukarf.model.util.Utils;
import com.jdkukarf.presenter.TaskCancelPresenter;
import com.jdkukarf.ui.activity.home.HomePageActivity;
import com.jdkukarf.ui.activity.workbench.allocation.LogisticNoAllocationActivity;
import com.jdkukarf.ui.activity.workbench.allocation.WaveNoAllocationActivity;
import com.jdkukarf.ui.activity.workbench.delivery.DeliverBlindActivity;
import com.jdkukarf.ui.activity.workbench.delivery.DeliverGoodsActivity;
import com.jdkukarf.ui.activity.workbench.delivery.DeliverSapBlindActivity;
import com.jdkukarf.ui.activity.workbench.delivery.TransferAllocationActivity;
import com.jdkukarf.ui.activity.workbench.goods.CompleteLoadingActivity;
import com.jdkukarf.ui.activity.workbench.goods.CompleteMoveActivity;
import com.jdkukarf.ui.activity.workbench.goods.DevelopmentPartActivity;
import com.jdkukarf.ui.activity.workbench.goods.DevelopmentSerialActivity;
import com.jdkukarf.ui.activity.workbench.goods.LoadingGoodsActivity;
import com.jdkukarf.ui.activity.workbench.goods.MixedBlindHomeActivity;
import com.jdkukarf.ui.activity.workbench.goods.MixedSapBlindHomeActivity;
import com.jdkukarf.ui.activity.workbench.goods.NoSerialBlindReceiptActivity;
import com.jdkukarf.ui.activity.workbench.goods.NoSingleBlindActivity;
import com.jdkukarf.ui.activity.workbench.goods.QrCodePrintActivity;
import com.jdkukarf.ui.activity.workbench.goods.ReceivableInAdvanceActivity;
import com.jdkukarf.ui.activity.workbench.goods.ReceiveGoodActivity;
//import com.jdkukarf.ui.activity.workbench.goods.ReceiveQualityTestingActivity;
//import com.jdkukarf.ui.activity.workbench.goods.ReceiveVehicleActivity;
import com.jdkukarf.ui.activity.workbench.goods.ReceiveGoodSapActivity;
import com.jdkukarf.ui.activity.workbench.goods.ScanGoodsActivity;
import com.jdkukarf.ui.activity.workbench.goods.ScanGoodsSapActivity;
import com.jdkukarf.ui.activity.workbench.goods.SerialBlindReceiptActivity;
import com.jdkukarf.ui.activity.workbench.goods.SerialSapCompleteInActivity;
import com.jdkukarf.ui.activity.workbench.goods.SerialTransferInActivity;
import com.jdkukarf.ui.activity.workbench.goods.SerialSapBlindReceiptActivity;
import com.jdkukarf.ui.activity.workbench.inventory.InventoryBySerialNoActivity;
import com.jdkukarf.ui.activity.workbench.inventory.InventoryExcelActivity;
import com.jdkukarf.ui.activity.workbench.inventory.InventoryLocSearchBySaleOrderActivity;
import com.jdkukarf.ui.activity.workbench.inventory.InventorySearchActivity;
import com.jdkukarf.ui.activity.workbench.inventory.InventoryTrackingBySerialNoActivity;
import com.jdkukarf.ui.activity.workbench.loadvehicle.CancelLoadVehicleActivity;
import com.jdkukarf.ui.activity.workbench.loadvehicle.ElevatorPortAbnormalActivity;
import com.jdkukarf.ui.activity.workbench.loadvehicle.ExceptionTaskCancelActivity;
import com.jdkukarf.ui.activity.workbench.loadvehicle.LoadingReviewActivity;
import com.jdkukarf.ui.activity.workbench.loadvehicle.ReturnLocationPalletActivity;
import com.jdkukarf.ui.activity.workbench.loadvehicle.TransferLoadActivity;
import com.jdkukarf.ui.activity.workbench.move.TransferBySerialNoActivity;
import com.jdkukarf.ui.activity.workbench.move.TransferByVirtualSerialNoActivity;
import com.jdkukarf.ui.activity.workbench.move.TransferEntireLocActivity;
import com.jdkukarf.ui.activity.workbench.move.TransferStandardActivity;
import com.jdkukarf.ui.activity.workbench.move.TransferStandardBatchActivity;
import com.jdkukarf.ui.activity.workbench.picking.BoxLabelPrintActivity;
import com.jdkukarf.ui.activity.workbench.picking.CancelSerialPickingActivity;
import com.jdkukarf.ui.activity.workbench.picking.FirstPackActivity;
import com.jdkukarf.ui.activity.workbench.picking.LoadingNoPrintActivity;
import com.jdkukarf.ui.activity.workbench.picking.LoadingNoPrintDetailActivity;
import com.jdkukarf.ui.activity.workbench.picking.LoadingRecordActivity;
import com.jdkukarf.ui.activity.workbench.picking.NumberPickingActivity;
import com.jdkukarf.ui.activity.workbench.picking.PackagingDispatchActivity;
import com.jdkukarf.ui.activity.workbench.picking.PackagingReceiptActivity;
import com.jdkukarf.ui.activity.workbench.picking.TransfersPickingActivity;
import com.jdkukarf.ui.activity.workbench.quality.QcQualityTestingActivity;
import com.jdkukarf.ui.activity.workbench.replenish.StrandardRPActivity;
import com.jdkukarf.ui.activity.workbench.shelves.ShelvesBySerialNoActivity;
import com.jdkukarf.ui.activity.workbench.stock.AGVInterfaceActivity;
import com.jdkukarf.ui.activity.workbench.stock.ExceptionTaskActivity;
import com.jdkukarf.ui.activity.workbench.stock.PalletChangeActivity;
import com.jdkukarf.ui.activity.workbench.stock.PalletMoveActivity;
import com.jdkukarf.ui.activity.workbench.stock.PalletPickingActivity;
import com.jdkukarf.ui.activity.workbench.stock.PrepareGoodsShelvesActivity;
import com.jdkukarf.ui.activity.workbench.stock.PutGoodsGoActivity;
import com.jdkukarf.ui.activity.workbench.stock.StockLabelActivity;
import com.jdkukarf.ui.activity.workbench.stock.StockSearchActivity;
import com.jdkukarf.ui.activity.workbench.stock.TaskCancelActivity;
import com.jdkukarf.ui.adapter.Adapter_Home_Common;
import com.jdkukarf.widget.DividerNotBottomDecoration;
import com.jdkukarf.widget.ListSelectDialog;

import org.apache.http.message.BasicNameValuePair;

import java.util.ArrayList;
import java.util.List;

import androidx.recyclerview.widget.DefaultItemAnimator;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import butterknife.BindView;

import static com.jdkukarf.ui.activity.workbench.loadvehicle.CancelLoadVehicleActivity.CANCEL_LOAD_VEHICLE;
import static com.jdkukarf.ui.activity.workbench.loadvehicle.CancelLoadVehicleActivity.CANCEL_PALLET;

public class MainFragment extends BaseFragment {

    @BindView(R.id.recyclerview)
    RecyclerView mRecyclerView;
    private Adapter_Home_Common adapter;
    private ArrayList<Object> dataList = new ArrayList<>();
    private DataEntity dataEntity;
    private List<ItemEntity> entitys = new ArrayList<>();

    @Override
    protected int initContentView() {
        return R.layout.fragment_main;
    }

    @Override
    public void initView() {
        adapter = new Adapter_Home_Common(R.layout.item_home, getContext());
        mRecyclerView.setLayoutManager(new GridLayoutManager(getContext(), 2));
        mRecyclerView.setAdapter(adapter);
        mRecyclerView.addItemDecoration(new DividerNotBottomDecoration(getContext(), 4));
        mRecyclerView.setItemAnimator(new DefaultItemAnimator());
        mRecyclerView.setNestedScrollingEnabled(false);
        mRecyclerView.setFocusable(false);
    }

    @Override
    public void initData() {
        mRecyclerView.post(new Runnable() {
            @Override
            public void run() {
                dataEntity = JSON.parseObject(Utils.getStringValue(getContext(), Constants.USER), DataEntity.class);
                for (MenuFirstEntity item : dataEntity.getRootMenu().getSubMenus()) {
                    initFirstMenu(item);
                }
                if (dataList.size() % 2 != 0) {
                    dataList.add(new MenuFirstEntity());
                }
                adapter.setNewData(dataList);
            }
        });
    }

    @Override
    protected void setListener() {
        adapter.setOnItemClickListener(new BaseQuickAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(BaseQuickAdapter adapter, View view, int position) {
                MenuFirstEntity item = (MenuFirstEntity) adapter.getItem(position);
                if (item.isVisible()) {
                    showAlertDialog(item.getSubMenus());
                }
            }
        });
    }

    private void showAlertDialog(List<MenuSecondEntity> subMenus) {
        entitys.clear();
        for (MenuSecondEntity item : subMenus) {
            initSecondMenu(item);
        }
        if (entitys.size() != 0) {
            final ListSelectDialog dialog = new ListSelectDialog(getActivity(), "请选择", entitys);
            dialog.setCanceledOnTouchOutside(false);
            dialog.setItemClickListener(new BaseQuickAdapter.OnItemClickListener() {
                @Override
                public void onItemClick(BaseQuickAdapter adapter, View view, int position) {
                    try {
                        if ("外协完工入库".equals(entitys.get(position).getTitle())) {
                            Utils.start_Activity(getActivity(), entitys.get(position).getStartClass(),
                                    Utils.getBasicNameValuePair("title", entitys.get(position).getTitle()),
                                    new BasicNameValuePair("orderType", "MIPI"));
                        } else if ("SAP完工入库".equals(entitys.get(position).getTitle())) {
                            Utils.start_Activity(getActivity(), entitys.get(position).getStartClass(),
                                    Utils.getBasicNameValuePair("title", entitys.get(position).getTitle()),
                                    new BasicNameValuePair("orderType", "MISAP"));
                        } else if ("SAP序列号调入".equals(entitys.get(position).getTitle())) {
                            Utils.start_Activity(getActivity(), entitys.get(position).getStartClass(),
                                    Utils.getBasicNameValuePair("title", entitys.get(position).getTitle()),
                                    new BasicNameValuePair("orderType", "AI_IN_SEQ_SAP"));
                        } else if ("外协采购入库".equals(entitys.get(position).getTitle())) {
                            Utils.start_Activity(getActivity(), entitys.get(position).getStartClass(),
                                    Utils.getBasicNameValuePair("title", entitys.get(position).getTitle()),
                                    new BasicNameValuePair("orderType", "MIPI_NM_RJ"));
                        } else {
                            Utils.start_Activity(getActivity(), entitys.get(position).getStartClass(),
                                    Utils.getBasicNameValuePair("title", entitys.get(position).getTitle()));
                        }
                    } catch (Exception e) {
                        ((HomePageActivity) getActivity()).showMsg("请重新选择菜单！");
                    }
                    dialog.dismiss();
                }
            });
            dialog.show();
        } else {
            ((HomePageActivity) getActivity()).showMsg("请先配置二级菜单！");
        }
    }

    private void initSecondMenu(MenuSecondEntity item) {
        switch (item.getMenuCode()) {
            case "595012":
                entitys.add(new ItemEntity("扫描商品收货", ScanGoodsActivity.class));
//                entitys.add(new ItemEntity("整车收货", ReceiveVehicleActivity.class));
//                entitys.add(new ItemEntity("收货质检", ReceiveQualityTestingActivity.class));
//                entitys.add(new ItemEntity("QC质检", QcQualityTestingActivity.class));
                break;
            case "595014":
                entitys.add(new ItemEntity("无单盲收", NoSingleBlindActivity.class));
                break;
            case "595015":
                entitys.add(new ItemEntity("序列号收货", ReceiveGoodActivity.class));
                break;
            case "595016":
                entitys.add(new ItemEntity("序列号盲收", SerialBlindReceiptActivity.class));
                break;
            case "595017":
                entitys.add(new ItemEntity("非序列号盲收", NoSerialBlindReceiptActivity.class));
                break;
            case "595018":
                entitys.add(new ItemEntity("混合盲收", MixedBlindHomeActivity.class));
                break;
            case "595019":
                entitys.add(new ItemEntity("调拨收货", LoadingGoodsActivity.class));
                break;
            case "595023":
                entitys.add(new ItemEntity("序列号上架", ShelvesBySerialNoActivity.class));
                break;
            case "595033":
                entitys.add(new ItemEntity("序列号拣货", NumberPickingActivity.class));
                break;
            case "595034":
                entitys.add(new ItemEntity("打包", FirstPackActivity.class));
                break;
            case "595035":
                entitys.add(new ItemEntity("箱标签补打", BoxLabelPrintActivity.class));
                break;
            case "595042":
                entitys.add(new ItemEntity("按订单发货", DeliverGoodsActivity.class));
                break;
            case "595045":
                entitys.add(new ItemEntity("盲发", DeliverBlindActivity.class));
                break;
            case "595046":
                entitys.add(new ItemEntity("装车", LoadingRecordActivity.class));
                break;
            case "595053":
                entitys.add(new ItemEntity("序列号移库", TransferBySerialNoActivity.class));
                break;
            case "595054":
                entitys.add(new ItemEntity("整库位移库", TransferEntireLocActivity.class));
                break;
            case "595055":
                entitys.add(new ItemEntity("标准移库", TransferStandardActivity.class));
                break;
            case "595056":
                entitys.add(new ItemEntity("标准批量移库", TransferStandardBatchActivity.class));
                break;
            case "595057":
                entitys.add(new ItemEntity("序列号虚拟移库", TransferByVirtualSerialNoActivity.class));
                break;
            case "595072":
                entitys.add(new ItemEntity("扫描序列号商品盘点", InventoryBySerialNoActivity.class));
                break;
            case "595073":
                entitys.add(new ItemEntity("序列号跟踪", InventoryTrackingBySerialNoActivity.class));
                break;
            case "595101":
                entitys.add(new ItemEntity("预收", ReceivableInAdvanceActivity.class));
                break;
            case "595102":
                entitys.add(new ItemEntity("二维码补打", QrCodePrintActivity.class));
                break;
            case "595103":
                entitys.add(new ItemEntity("一步收货", ReceivableInAdvanceActivity.class));
                break;
            case "595203":
                entitys.add(new ItemEntity("SAP完工入库", SerialSapBlindReceiptActivity.class));
                break;
            case "595208":
                entitys.add(new ItemEntity("完工入库(有单)", SerialSapCompleteInActivity.class));
                break;
            case "595047":
                entitys.add(new ItemEntity("SAP杂发", DeliverSapBlindActivity.class));
                break;
            case "595204":
                entitys.add(new ItemEntity("外协完工入库", SerialSapBlindReceiptActivity.class));
                break;
            case "595207":
                entitys.add(new ItemEntity("外协采购入库", SerialSapBlindReceiptActivity.class));
                break;
            case "595205":
                entitys.add(new ItemEntity("SAP杂收入库", MixedSapBlindHomeActivity.class));
                break;
            case "595104":
                entitys.add(new ItemEntity("序列号调入", SerialTransferInActivity.class));
                break;
            case "595206":
                entitys.add(new ItemEntity("SAP序列号调入", SerialSapBlindReceiptActivity.class));
                break;
            case "595081":
                entitys.add(new ItemEntity("库存查询", InventorySearchActivity.class));
                break;
            case "595048":
                entitys.add(new ItemEntity("调入分配", TransferAllocationActivity.class));
                break;
            case "595036":
                entitys.add(new ItemEntity("面单打印", LoadingNoPrintDetailActivity.class));
                break;
            case "595209":
                entitys.add(new ItemEntity("研发件收货", DevelopmentPartActivity.class));
                break;
            case "595301":
                entitys.add(new ItemEntity("送货单扫描商品收货", ScanGoodsSapActivity.class));
                break;
            case "595302":
                entitys.add(new ItemEntity("送货单序列号收货", ReceiveGoodSapActivity.class));
                break;
            case "509700001":
                entitys.add(new ItemEntity("QC质检", QcQualityTestingActivity.class));
                break;
            case "595074":
                entitys.add(new ItemEntity("跟单", InventoryExcelActivity.class));
                break;
            case "595300":
                entitys.add(new ItemEntity("研发件序列号收货", DevelopmentSerialActivity.class));
                break;
            case "595201":
                entitys.add(new ItemEntity("码盘拣货", PalletPickingActivity.class));
                break;
            case "595202":
                entitys.add(new ItemEntity("备货上架", PrepareGoodsShelvesActivity.class));
                break;
            case "595603":
                entitys.add(new ItemEntity("组盘变更", PalletChangeActivity.class));
                break;
            case "595604":
                entitys.add(new ItemEntity("备货查询", StockSearchActivity.class));
                break;
            case "595605":
                entitys.add(new ItemEntity("备货移库", PalletMoveActivity.class));
                break;

            case "595800":
                entitys.add(new ItemEntity("AGV交接", AGVInterfaceActivity.class));
                break;
//            case "595100":
//                entitys.add(new ItemEntity("装车下楼", PutGoodsGoActivity.class));
//                break;
            case "595099":
                entitys.add(new ItemEntity("任务取消", TaskCancelActivity.class));
                break;
            case "595098":
                entitys.add(new ItemEntity("AGV过度区异常件", ExceptionTaskActivity.class));
                break;

            case "595606":
                entitys.add(new ItemEntity("装车下楼", PutGoodsGoActivity.class));
                break;

            case "595094":
                entitys.add(new ItemEntity(CANCEL_LOAD_VEHICLE, CancelLoadVehicleActivity.class));
                break;
            case "595095":
                entitys.add(new ItemEntity(CANCEL_PALLET, CancelLoadVehicleActivity.class));
                break;
            case "595096":
                entitys.add(new ItemEntity("组托回库", ReturnLocationPalletActivity.class));
                break;
            case "5950301":
                entitys.add(new ItemEntity("装载号分配", LogisticNoAllocationActivity.class));
                break;
            case "5950302":
                entitys.add(new ItemEntity("订单波次分配", WaveNoAllocationActivity.class));
                break;
            case "595037":
                entitys.add(new ItemEntity("拣货派单", PackagingDispatchActivity.class));
                break;
            case "595038":
                entitys.add(new ItemEntity("拣货回单", PackagingReceiptActivity.class));
                break;
            case "595401":
                entitys.add(new ItemEntity("完工移动", CompleteMoveActivity.class));
                break;
            case "595402":
                entitys.add(new ItemEntity("完工装车", CompleteLoadingActivity.class));
                break;
            case "595097":
                entitys.add(new ItemEntity("调拨装车", TransferLoadActivity.class));
                break;
            case "595039":
                entitys.add(new ItemEntity("调拨拣货", TransfersPickingActivity.class));
                break;
            case "595061":
                entitys.add(new ItemEntity("标准补货", StrandardRPActivity.class));
                break;
            case "595607":
                entitys.add(new ItemEntity("AGV异常任务取消", ExceptionTaskCancelActivity.class));
                break;
            case "595608":
                entitys.add(new ItemEntity("提升机口异常", ElevatorPortAbnormalActivity.class));
                break;
            case "595801":
                entitys.add(new ItemEntity("备货标签", StockLabelActivity.class));
                break;
            case "5950400":
                entitys.add(new ItemEntity("序列号取消拣货", CancelSerialPickingActivity.class));
                break;
            case "595083":
                entitys.add(new ItemEntity("订单库位查询", InventoryLocSearchBySaleOrderActivity.class));
                break;
            case "202401170001":
                entitys.add(new ItemEntity("装车复核", LoadingReviewActivity.class));
                break;
        }
    }

    private void initFirstMenu(MenuFirstEntity item) {
        item.setVisible(true);
        switch (item.getMenuCode()) {
            case "595010":
                item.setTitle("收货");
                item.setStatus(Constants.GOODS);
                dataList.add(item);
                break;
            case "595020":
                item.setTitle("上架");
                item.setStatus(Constants.SHELVES);
                dataList.add(item);
                break;
            case "595030":
                item.setTitle("拣货");
                item.setStatus(Constants.PICKING);
                dataList.add(item);
                break;
            case "595040":
                item.setTitle("发货");
                item.setStatus(Constants.DELIVERY);
                dataList.add(item);
                break;
            case "595050":
                item.setTitle("移动");
                item.setStatus(Constants.MOVE);
                dataList.add(item);
                break;
            case "595070":
                item.setTitle("盘点");
                item.setStatus(Constants.INVENTORY);
                dataList.add(item);
                break;
            case "595080":
                item.setTitle("库存查询");
                item.setStatus(Constants.INVENTORY_SEARCH);
                dataList.add(item);
                break;
            case "5097000":
                item.setTitle("质检");
                item.setStatus(Constants.QUANLITY_TESTING);
                dataList.add(item);
                break;
            case "595200":
                item.setTitle("备货");
                item.setStatus(Constants.PREPARE_GOODS);
                dataList.add(item);
                break;
            case "595090":
                item.setTitle("装车");
                item.setStatus(Constants.LOAD_VEHICLE);
                dataList.add(item);
                break;
            case "595300":
                item.setTitle("分配");
                item.setStatus(Constants.ALLOCATION);
                dataList.add(item);
                break;
            case "595400":
                item.setTitle("非园区仓完工");
                item.setStatus(Constants.NOT_BASE_WH);
                dataList.add(item);
                break;
            case "595060":
                item.setTitle("补货");
                item.setStatus(Constants.REPLENISH_GOODS);
                dataList.add(item);
                break;
        }
    }

}
