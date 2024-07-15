package com.jdkukarf.ui.fragment;

import static com.jdkukarf.ui.activity.workbench.loadvehicle.CancelLoadVehicleActivity.CANCEL_LOAD_VEHICLE;
import static com.jdkukarf.ui.activity.workbench.loadvehicle.CancelLoadVehicleActivity.CANCEL_PALLET;

import android.view.View;

import androidx.recyclerview.widget.DefaultItemAnimator;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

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
import com.jdkukarf.ui.activity.workbench.goods.ReceiveGoodSapActivity;
import com.jdkukarf.ui.activity.workbench.goods.ScanGoodsActivity;
import com.jdkukarf.ui.activity.workbench.goods.ScanGoodsSapActivity;
import com.jdkukarf.ui.activity.workbench.goods.SerialBlindReceiptActivity;
import com.jdkukarf.ui.activity.workbench.goods.SerialSapBlindReceiptActivity;
import com.jdkukarf.ui.activity.workbench.goods.SerialSapCompleteInActivity;
import com.jdkukarf.ui.activity.workbench.goods.SerialTransferInActivity;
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

import butterknife.BindView;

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
            final ListSelectDialog dialog = new ListSelectDialog(getActivity(), getString(R.string.selectPlease), entitys);
            dialog.setCanceledOnTouchOutside(false);
            dialog.setItemClickListener(new BaseQuickAdapter.OnItemClickListener() {
                @Override
                public void onItemClick(BaseQuickAdapter adapter, View view, int position) {
                    try {
                        ItemEntity itemEntity = entitys.get(position);
                        itemEntity.getStartClass();
                        if (getString(R.string.OutsourcingCompletionWarehousing).equals(entitys.get(position).getTitle())) {
                            Utils.start_Activity(getActivity(), entitys.get(position).getStartClass(),
                                    Utils.getBasicNameValuePair("title", entitys.get(position).getTitle()),
                                    new BasicNameValuePair("orderType", "MIPI"));
                        } else if (getString(R.string.blindSapCollection).equals(entitys.get(position).getTitle())) {
                            Utils.start_Activity(getActivity(), entitys.get(position).getStartClass(),
                                    Utils.getBasicNameValuePair("title", entitys.get(position).getTitle()),
                                    new BasicNameValuePair("orderType", "MISAP"));
                        } else if (getString(R.string.SAPSerialNumberTransfer).equals(entitys.get(position).getTitle())) {
                            Utils.start_Activity(getActivity(), entitys.get(position).getStartClass(),
                                    Utils.getBasicNameValuePair("title", entitys.get(position).getTitle()),
                                    new BasicNameValuePair("orderType", "AI_IN_SEQ_SAP"));
                        } else if (getString(R.string.OutsourcingProcurementWarehousing).equals(entitys.get(position).getTitle())) {
                            Utils.start_Activity(getActivity(), entitys.get(position).getStartClass(),
                                    Utils.getBasicNameValuePair("title", entitys.get(position).getTitle()),
                                    new BasicNameValuePair("orderType", "MIPI_NM_RJ"));
                        } else {
                            Utils.start_Activity(getActivity(), entitys.get(position).getStartClass(),
                                    Utils.getBasicNameValuePair("title", entitys.get(position).getTitle()));
                        }
                    } catch (Exception e) {
                        ((HomePageActivity) getActivity()).showMsg(getString(R.string.please_config_menu));
                    }
                    dialog.dismiss();
                }
            });
            dialog.show();
        } else {
            ((HomePageActivity) getActivity()).showMsg(getString(R.string.config_menu));
        }
    }

    private void initSecondMenu(MenuSecondEntity item) {
        switch (item.getMenuCode()) {
            case "595012":
                entitys.add(new ItemEntity(getString(R.string.ScanGoodsActivity), ScanGoodsActivity.class));
//                entitys.add(new ItemEntity("整车收货", ReceiveVehicleActivity.class));
//                entitys.add(new ItemEntity("收货质检", ReceiveQualityTestingActivity.class));
//                entitys.add(new ItemEntity("QC质检", QcQualityTestingActivity.class));
                break;
            case "595014":
                entitys.add(new ItemEntity(getString(R.string.NoSingleBlindActivity), NoSingleBlindActivity.class));
                break;
            case "595015":
                entitys.add(new ItemEntity(getString(R.string.num_receive), ReceiveGoodActivity.class));
                break;
            case "595016":
                entitys.add(new ItemEntity(getString(R.string.blindCollection), SerialBlindReceiptActivity.class));
                break;
            case "595017":
                entitys.add(new ItemEntity(getString(R.string.NonSerialBlindReceipt), NoSerialBlindReceiptActivity.class));
                break;
            case "595018":
                entitys.add(new ItemEntity(getString(R.string.MixedBlindReceive), MixedBlindHomeActivity.class));
                break;
            case "595019":
                entitys.add(new ItemEntity(getString(R.string.ReceiveTransfer), LoadingGoodsActivity.class));
                break;
            case "595023":
                entitys.add(new ItemEntity(getString(R.string.SerialNumberOnShelf3), ShelvesBySerialNoActivity.class));
                break;
            case "595033":
                entitys.add(new ItemEntity(getString(R.string.number_picking), NumberPickingActivity.class));
                break;
            case "595034":
                entitys.add(new ItemEntity(getString(R.string.packaging), FirstPackActivity.class));
                break;
            case "595035":
                entitys.add(new ItemEntity(getString(R.string.BoxLabelReprint), BoxLabelPrintActivity.class));
                break;
            case "595042":
                entitys.add(new ItemEntity(getString(R.string.ShipByOrder), DeliverGoodsActivity.class));
                break;
            case "595045":
                entitys.add(new ItemEntity(getString(R.string.BlindSend), DeliverBlindActivity.class));
                break;
            case "595046":
                entitys.add(new ItemEntity(getString(R.string.Loading3), LoadingRecordActivity.class));
                break;
            case "595053":
                entitys.add(new ItemEntity(getString(R.string.SerialNumberTransfer), TransferBySerialNoActivity.class));
                break;
            case "595054":
                entitys.add(new ItemEntity(getString(R.string.EntireLocationTransfer), TransferEntireLocActivity.class));
                break;
            case "595055":
                entitys.add(new ItemEntity(getString(R.string.StandardTransfer), TransferStandardActivity.class));
                break;
            case "595056":
                entitys.add(new ItemEntity(getString(R.string.StandardBatchTransfer), TransferStandardBatchActivity.class));
                break;
            case "595057":
                entitys.add(new ItemEntity(getString(R.string.SerialNumberVirtualTransfer), TransferByVirtualSerialNoActivity.class));
                break;
            case "595072":
                entitys.add(new ItemEntity(getString(R.string.SerialNumberInventoryCheck), InventoryBySerialNoActivity.class));
                break;
            case "595073":
                entitys.add(new ItemEntity(getString(R.string.SerialNumberTracking), InventoryTrackingBySerialNoActivity.class));
                break;
            case "595101":
                entitys.add(new ItemEntity(getString(R.string.AdvancePayment), ReceivableInAdvanceActivity.class));
                break;
            case "595102":
                entitys.add(new ItemEntity(getString(R.string.QRCodeReprint), QrCodePrintActivity.class));
                break;
            case "595103":
                entitys.add(new ItemEntity(getString(R.string.OneStepReceipt), ReceivableInAdvanceActivity.class));
                break;
            case "595203":
                entitys.add(new ItemEntity(getString(R.string.blindSapCollection), SerialSapBlindReceiptActivity.class));
                break;
            case "595208":
                entitys.add(new ItemEntity(getString(R.string.CompletionWithOrder), SerialSapCompleteInActivity.class));
                break;
            case "595047":
                entitys.add(new ItemEntity(getString(R.string.SAPMiscellaneousIssue), DeliverSapBlindActivity.class));
                break;
            case "595204":
                entitys.add(new ItemEntity(getString(R.string.OutsourcingCompletionWarehousing), SerialSapBlindReceiptActivity.class));
                break;
            case "595207":
                entitys.add(new ItemEntity(getString(R.string.OutsourcingProcurementWarehousing), SerialSapBlindReceiptActivity.class));
                break;
            case "595205":
                entitys.add(new ItemEntity(getString(R.string.SapMiscellaneousReceipt), MixedSapBlindHomeActivity.class));
                break;
            case "595104":
                entitys.add(new ItemEntity(getString(R.string.transferIn), SerialTransferInActivity.class));
                break;
            case "595206":
                entitys.add(new ItemEntity(getString(R.string.SAPSerialNumberTransfer), SerialSapBlindReceiptActivity.class));
                break;
            case "595081":
                entitys.add(new ItemEntity(getString(R.string.InventoryQuery), InventorySearchActivity.class));
                break;
            case "595048":
                entitys.add(new ItemEntity(getString(R.string.InboundAllocation), TransferAllocationActivity.class));
                break;
            case "595036":
                entitys.add(new ItemEntity(getString(R.string.PrintShippingLabel), LoadingNoPrintDetailActivity.class));
                break;
            case "595209":
                entitys.add(new ItemEntity(getString(R.string.ReceiveRnDItems), DevelopmentPartActivity.class));
                break;
            case "595301":
                entitys.add(new ItemEntity(getString(R.string.ScanGoodsReceiptFromDeliveryNote), ScanGoodsSapActivity.class));
                break;
            case "595302":
                entitys.add(new ItemEntity(getString(R.string.ReceiveWithDeliveryNoteSN), ReceiveGoodSapActivity.class));
                break;
            case "509700001":
                entitys.add(new ItemEntity(getString(R.string.QCInspection), QcQualityTestingActivity.class));
                break;
            case "595074":
                entitys.add(new ItemEntity(getString(R.string.TrackOrder), InventoryExcelActivity.class));
                break;
            case "595300":
                entitys.add(new ItemEntity(getString(R.string.ReceiveRnDSerialNumber), DevelopmentSerialActivity.class));
                break;
            case "595201":
                entitys.add(new ItemEntity(getString(R.string.pallet_picking), PalletPickingActivity.class));
                break;
            case "595202":
                entitys.add(new ItemEntity(getString(R.string.StockShelving), PrepareGoodsShelvesActivity.class));
                break;
            case "595603":
                entitys.add(new ItemEntity(getString(R.string.TrayConfigurationChange), PalletChangeActivity.class));
                break;
            case "595604":
                entitys.add(new ItemEntity(getString(R.string.stock_search), StockSearchActivity.class));
                break;
            case "595605":
                entitys.add(new ItemEntity(getString(R.string.StockTransfer), PalletMoveActivity.class));
                break;

            case "595800":
                entitys.add(new ItemEntity(getString(R.string.AGVHandover), AGVInterfaceActivity.class));
                break;
//            case "595100":
//                entitys.add(new ItemEntity("装车下楼", PutGoodsGoActivity.class));
//                break;
            case "595099":
                entitys.add(new ItemEntity(getString(R.string.task_cancel), TaskCancelActivity.class));
                break;
            case "595098":
                entitys.add(new ItemEntity(getString(R.string.AGVTransitionZoneException), ExceptionTaskActivity.class));
                break;

            case "595606":
                entitys.add(new ItemEntity(getString(R.string.LoadingDownstairs), PutGoodsGoActivity.class));
                break;

            case "595094":
                entitys.add(new ItemEntity(getString(R.string.load_vehicle), CancelLoadVehicleActivity.class));
                break;
            case "595095":
                entitys.add(new ItemEntity(getString(R.string.ReleasePalletByPallet), CancelLoadVehicleActivity.class));
                break;
            case "595096":
                entitys.add(new ItemEntity(getString(R.string.ReturnToWarehouseWithPalletizing), ReturnLocationPalletActivity.class));
                break;
            case "5950301":
                entitys.add(new ItemEntity(getString(R.string.logistic_no_allocation), LogisticNoAllocationActivity.class));
                break;
            case "5950302":
                entitys.add(new ItemEntity(getString(R.string.wave_no_allocation), WaveNoAllocationActivity.class));
                break;
            case "595037":
                entitys.add(new ItemEntity(getString(R.string.packaging_dispatch), PackagingDispatchActivity.class));
                break;
            case "595038":
                entitys.add(new ItemEntity(getString(R.string.packaging_receipt), PackagingReceiptActivity.class));
                break;
            case "595401":
                entitys.add(new ItemEntity(getString(R.string.CompleteMovement), CompleteMoveActivity.class));
                break;
            case "595402":
                entitys.add(new ItemEntity(getString(R.string.StartLoadingAfterCompletion), CompleteLoadingActivity.class));
                break;
            case "595097":
                entitys.add(new ItemEntity(getString(R.string.AllocationLoading), TransferLoadActivity.class));
                break;
            case "595039":
                entitys.add(new ItemEntity(getString(R.string.PickingForTransfer), TransfersPickingActivity.class));
                break;
            case "595061":
                entitys.add(new ItemEntity(getString(R.string.StandardReplenishment), StrandardRPActivity.class));
                break;
            case "595607":
                entitys.add(new ItemEntity(getString(R.string.AGVAbnormalTaskCancel), ExceptionTaskCancelActivity.class));
                break;
            case "595608":
                entitys.add(new ItemEntity(getString(R.string.ElevatorMouthAbnormal), ElevatorPortAbnormalActivity.class));
                break;
            case "595801":
                entitys.add(new ItemEntity(getString(R.string.StockLabel), StockLabelActivity.class));
                break;
            case "5950400":
                entitys.add(new ItemEntity(getString(R.string.SerialNumberCancellationOfPicking), CancelSerialPickingActivity.class));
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
                item.setTitle(getString(R.string.Receipt));
                item.setStatus(Constants.GOODS);
                dataList.add(item);
                break;
            case "595020":
                item.setTitle(getString(R.string.Shelfing));
                item.setStatus(Constants.SHELVES);
                dataList.add(item);
                break;
            case "595030":
                item.setTitle(getString(R.string.Picking));
                item.setStatus(Constants.PICKING);
                dataList.add(item);
                break;
            case "595040":
                item.setTitle(getString(R.string.Shipping));
                item.setStatus(Constants.DELIVERY);
                dataList.add(item);
                break;
            case "595050":
                item.setTitle(getString(R.string.Moving));
                item.setStatus(Constants.MOVE);
                dataList.add(item);
                break;
            case "595070":
                item.setTitle(getString(R.string.Inventory));
                item.setStatus(Constants.INVENTORY);
                dataList.add(item);
                break;
            case "595080":
                item.setTitle(getString(R.string.InventoryQuery));
                item.setStatus(Constants.INVENTORY_SEARCH);
                dataList.add(item);
                break;
            case "5097000":
                item.setTitle(getString(R.string.QualityCheck));
                item.setStatus(Constants.QUANLITY_TESTING);
                dataList.add(item);
                break;
            case "595200":
                item.setTitle(getString(R.string.Stocking));
                item.setStatus(Constants.PREPARE_GOODS);
                dataList.add(item);
                break;
            case "595090":
                item.setTitle(getString(R.string.Loading));
                item.setStatus(Constants.LOAD_VEHICLE);
                dataList.add(item);
                break;
            case "595300":
                item.setTitle(getString(R.string.Allocation));
                item.setStatus(Constants.ALLOCATION);
                dataList.add(item);
                break;
            case "595400":
                item.setTitle(getString(R.string.NonParkWarehouseCompletion));
                item.setStatus(Constants.NOT_BASE_WH);
                dataList.add(item);
                break;
            case "595060":
                item.setTitle(getString(R.string.Replenishment));
                item.setStatus(Constants.REPLENISH_GOODS);
                dataList.add(item);
                break;
        }
    }

}
