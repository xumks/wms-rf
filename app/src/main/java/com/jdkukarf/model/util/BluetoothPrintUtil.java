package com.jdkukarf.model.util;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.content.Intent;
import android.graphics.Bitmap;
import android.provider.Settings;
import android.view.View;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.jdkukarf.R;
import com.jdkukarf.global.Constants;
import com.jdkukarf.model.entity.ItemEntity;
import com.jdkukarf.widget.ListSelectDialog;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import cn.pedant.SweetAlert.SweetAlertDialog;
import zp_print_bigdataSDK.zpPrinter;

public class BluetoothPrintUtil {
    private List<ItemEntity> bluetoothEntity = new ArrayList<>();
    public BluetoothAdapter myBluetoothAdapter;
    public String selectedBDAddress;
    private boolean isInitBluetooth = true;
    private Thread thread;

    public interface ICallBack {
        public void onPrintSuccess();
    }
    ICallBack icallBack = null;

    public void setOnPrintSuccess(ICallBack iBack) {
        icallBack = iBack;
    }

    public void initBluetoothDevice(Activity activity,Bitmap bmp) {
        bluetoothEntity.clear();
        if ((BluetoothAdapter.getDefaultAdapter()) == null) {
            Utils.showLongToast(activity,  activity.getString(R.string.BluetoothPrinterNotFound));
            return;
        } else {
            myBluetoothAdapter = BluetoothAdapter.getDefaultAdapter();
        }

        if (activity == null){
            return;
        }
        if (!myBluetoothAdapter.isEnabled()) {
            Intent enableBtIntent = new Intent(BluetoothAdapter.ACTION_REQUEST_ENABLE);
            activity.startActivityForResult(enableBtIntent, Constants.BLUETOOTH_CODE);
            return;
        }

        Set<BluetoothDevice> pairedDevices = myBluetoothAdapter.getBondedDevices();
        if (pairedDevices.size() <= 0) {
            new SweetAlertDialog(activity, SweetAlertDialog.WARNING_TYPE)
                    .setTitleText(activity.getString(R.string.EmptyListGoToSettings))
                    .setCancelText(activity.getString(R.string.cancel))
                    .setConfirmText(activity.getString(R.string.confirm))
                    .showCancelButton(true)
                    .setConfirmClickListener(new SweetAlertDialog.OnSweetClickListener() {
                        @Override
                        public void onClick(final SweetAlertDialog sDialog) {
                            Intent enableBtIntent = new Intent(Settings.ACTION_BLUETOOTH_SETTINGS);
                            activity.startActivity(enableBtIntent);
                            sDialog.dismiss();
                        }
                    })
                    .show();
            return;
        } else {
            for (BluetoothDevice device : pairedDevices) {
                bluetoothEntity.add(new ItemEntity(device.getName(), device.getAddress()));
            }
        }

        if (bluetoothEntity.size() == 1) {
            selectedBDAddress = bluetoothEntity.get(0).getCode();
        }

        if (!isInitBluetooth) {
            if (selectedBDAddress != null) {
                print(activity,bmp);
            } else {
                showSelectDialog(activity,bmp);
            }
        }
    }

    private void showSelectDialog(Activity activity,Bitmap bmp) {
        if (bluetoothEntity.size() != 0) {
            final ListSelectDialog dialog = new ListSelectDialog(activity, activity.getString(R.string.hint_select), bluetoothEntity);
            dialog.setCanceledOnTouchOutside(false);
            dialog.setItemClickListener(new BaseQuickAdapter.OnItemClickListener() {
                @Override
                public void onItemClick(BaseQuickAdapter adapter, View view, int position) {
                    dialog.dismiss();
                    selectedBDAddress = bluetoothEntity.get(position).getCode();
                    print(activity,bmp);
                }
            });
            dialog.show();
        } else {
            initBluetoothDevice(activity,bmp);
        }
    }

    public void print(Activity activity,Bitmap bmp){
        thread = new Thread(new Runnable() {
            @Override
            public void run() {
                bluetoothPrint(selectedBDAddress,activity,bmp);
            }
        });
        thread.start();
    }

    @SuppressLint("SetTextI18n")
    public void bluetoothPrint(String BDAddress,Activity activity,Bitmap bmp) {
        zpPrinter zpSDK = new zpPrinter(activity);
        if (!zpSDK.connect(BDAddress)) {
            activity.runOnUiThread(new Runnable() {
                @Override
                public void run() {
                    Utils.showLongToast(activity,  activity.getString(R.string.FailedToConnect));
                }
            });
            selectedBDAddress = null;
            return;
        }

        //前2个参数直接为0，就是从原点开始打印，最好不要改动。后面的参数是图片的尺寸。
//        BigP.drawGraphic(0, 0, 450, 830, bmp);
        //0是打完就停 ，1是打印后停止在标签，2-3是左右黑标
        zpSDK.Draw_Page_Bitmap_(bmp, 1);//打印标签，打印大数据图片，宽度不要超过576
        try {
            Thread.sleep(500);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        zpSDK.disconnect();
        bmp.recycle();
        icallBack.onPrintSuccess();
    }

    public void setInitBluetooth(boolean initBluetooth) {
        isInitBluetooth = initBluetooth;
    }



}
