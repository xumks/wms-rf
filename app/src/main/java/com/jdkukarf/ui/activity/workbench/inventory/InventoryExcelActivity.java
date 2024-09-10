package com.jdkukarf.ui.activity.workbench.inventory;

import android.Manifest;
import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.pm.PackageManager;
import android.os.Build;
import android.text.InputFilter;
import android.text.Spanned;
import android.text.TextUtils;
import android.util.Log;
import android.view.KeyEvent;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.TextView;

import com.jdkukarf.R;
import com.jdkukarf.global.Constants;
import com.jdkukarf.model.base.BaseActivity;
import com.jdkukarf.model.entity.InventoryExcelEntity;
import com.jdkukarf.model.util.ExcelUtils;
import com.jdkukarf.model.util.FileUtil;
import com.jdkukarf.model.util.Utils;
import com.jdkukarf.presenter.InventoryExcelPresenter;
import com.jdkukarf.view.interfaces.AlertDialogListener;
import com.jdkukarf.widget.CleanEditText;

import java.io.File;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import androidx.annotation.NonNull;
import androidx.annotation.RequiresApi;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import butterknife.BindView;
import butterknife.OnClick;

public class InventoryExcelActivity extends BaseActivity implements AlertDialogListener {
    @BindView(R.id.et_location)
    CleanEditText et_location;
    @BindView(R.id.et_goods)
    CleanEditText et_goods;
    @BindView(R.id.tv_scan_num)
    TextView tv_scan_num;
    @BindView(R.id.btn_comfire)
    Button btnComfire;
    @BindView(R.id.saveToDb)
    CheckBox saveToDb;

    private String filePath = "/sdcard/com.jdkukarf";

    String[] permissions = {Manifest.permission.READ_EXTERNAL_STORAGE, Manifest.permission.WRITE_EXTERNAL_STORAGE};
    private int REQUEST_PERMISSION_CODE = 1000;
    private AlertDialog alertDialog;
    private int printNum = 0;
    private String date;

    private Map<String, String> map = new HashMap<>();//key:库位;序列号；value:库位;表格+扫描的内容
    private List<InventoryExcelEntity> scanList = new ArrayList<>();//扫描内容
    private List<InventoryExcelEntity> printList = new ArrayList<>();//正在内容
    private int maxOnePrint = 5;

    private InventoryExcelPresenter inventoryExcelPresenter;

    @Override
    protected int initContentView() {
        return R.layout.activity_inventory_excel;
    }

    @RequiresApi(api = Build.VERSION_CODES.JELLY_BEAN_MR2)
    @Override
    protected void initView() {
        setToolBarTitle(getString(R.string.TrackOrder));
        tv_scan_num.setText(String.format(getString(R.string.already_can_num), String.valueOf(printNum)));
        Utils utils = new Utils();
        utils.setDialogListener(this);
        Long currentTime = new Date().getTime();
        Log.d("跟单", "读取excel+展示：" + (currentTime - Constants.currentTime));
        Constants.currentTime = currentTime;
        Log.d("跟单", "初始化跟单时间：" + currentTime);
    }

    @Override
    protected void onStart() {
        super.onStart();
        requestPermission(null);
        getOriginalDataFileSize(filePath);
        getOriginalData(filePath);
    }

    @Override
    protected void initData() {
        date = Utils.getNetTimeYMD();
        inventoryExcelPresenter = new InventoryExcelPresenter(this);
    }

    @Override
    protected void setListener() {
        et_location.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override
            public boolean onEditorAction(TextView v, int actionId, KeyEvent event) {
                if (TextUtils.isEmpty(getLocation())) {
                    requestFocusLocation();
                    showMsg(R.string.ScanOrInputLocationBarcode);
                    playErrorSoundPool();
                } else {
                    requestFocusGoods();
                }
                et_goods.setText("");
                return false;
            }
        });

        et_goods.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override
            public boolean onEditorAction(TextView v, int actionId, KeyEvent event) {
                requestFocusGoods();
                Constants.currentTime = new Date().getTime();
                Log.d("跟单", "扫描初始化时间：" + Constants.currentTime);

                if (TextUtils.isEmpty(getLocation())) {
                    showMsg(R.string.ScanOrInputLocationBarcode);
                    playErrorSoundPool();
                } else if (TextUtils.isEmpty(getGoods())) {
                    showMsg(getString(R.string.ScanOrEnterBarcode2));
                    playErrorSoundPool();
                } else if (map.get(getLocation() + ";" + getGoods()) != null) {
                    showMsg(getString(R.string.BarcodeInLocation_) + getLocation() + getString(R.string.LocationAlreadyScanned));
                    playErrorSoundPool();
                } else {
                    getInventoryExcelEntity(date);
                    requestPermission(getInventoryExcelEntity(date));
//                    scanOperate(getInventoryExcelEntity(date));
//                    scanOperate(filePath,getInventoryExcelEntity(date));
                }
                // 保存扫描数据到数据库
                saveData(getLocation(), getGoods());
                requestFocusGoods();
                return false;
            }
        });

        et_goods.setFilters(new InputFilter[]{new InputFilter() {
            @Override
            public CharSequence filter(CharSequence source, int start, int end, Spanned dest, int dstart, int dend) {
                return source.toString();
            }
        }});

        toolbar.setNavigationOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Utils utils = new Utils();
                utils.setDialogListener(InventoryExcelActivity.this);
                utils.showAlertDialog(InventoryExcelActivity.this, getString(R.string.Prompt), getString(R.string.ConfirmExit), getString(R.string.Is), getString(R.string.No), R.id.btn_confirmSerial);
            }
        });
    }

    /**
     * 保存数据
     */
    private void saveData(String locCode, String qrCode) {
        if (getChkSaveToDb()) {
            inventoryExcelPresenter.saveDataToDb(locCode, qrCode);
        }
    }

    @OnClick({R.id.btn_comfire})
    void onClick(View v) {
        switch (v.getId()) {
            case R.id.btn_comfire://确认
                requestPermission(getInventoryExcelEntity(date));
                break;

        }
    }

    private String getLocation() {
        return et_location == null ? "" : et_location.getText().toString().trim();
    }

    private String getGoods() {
        return et_goods == null ? "" : et_goods.getText().toString().trim();
    }

    private InventoryExcelEntity getInventoryExcelEntity(String date) {
        InventoryExcelEntity entity = new InventoryExcelEntity(getLocation(), getGoods(), date);
        // 存储扫描得条码
        entity.setBarCode(entity.getGoods());
        // 针对二维码得情况-解析序列号
        String serialNo =  Utils.getSerialNum(entity.getBarCode());
        if (!TextUtils.isEmpty(serialNo)) {
            entity.setGoods(serialNo);
        }
        return entity;
    }

    private void requestPermission(InventoryExcelEntity data) {
        if (Build.VERSION.SDK_INT >= 23) {
            if (ContextCompat.checkSelfPermission(InventoryExcelActivity.this,
                    permissions[0])
                    == PackageManager.PERMISSION_GRANTED) {
                //授予权限
//                exportExcel(InventoryExcelActivity.this, filePath, data);
                scanOperate(getInventoryExcelEntity(date));
//                scanOperate(filePath,getInventoryExcelEntity(date));
                Log.i("requestPermission:", "用户之前已经授予了权限！");
            } else {
                //未获得权限
                Log.i("requestPermission:", "未获得权限，现在申请！");
                requestPermissions(permissions
                        , REQUEST_PERMISSION_CODE);
            }
        }

    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == REQUEST_PERMISSION_CODE) {
            if (grantResults.length > 0
                    && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                Log.i("onPermissionsResult:", "权限" + permissions[0] + "申请成功");
                // permission was granted, yay! Do the
                // contacts-related task you need to do.
//                exportExcel(InventoryExcelActivity.this, filePath, null);
                getOriginalData(filePath);
            } else {
                Log.i("onPermissionsResult:", "用户拒绝了权限申请");
                AlertDialog.Builder builder = new AlertDialog.Builder(InventoryExcelActivity.this);
                builder.setTitle("permission")
                        .setMessage(getString(R.string.ClickAllowToUseOurApp))
                        .setPositiveButton(getString(R.string.GoToAllow), new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialog, int id) {
                                if (alertDialog != null && alertDialog.isShowing()) {
                                    alertDialog.dismiss();
                                }
                                ActivityCompat.requestPermissions(InventoryExcelActivity.this,
                                        new String[]{Manifest.permission.WRITE_EXTERNAL_STORAGE}, 1);
                            }
                        });
                alertDialog = builder.create();
                alertDialog.setCanceledOnTouchOutside(false);
                alertDialog.show();
                // permission denied, boo! Disable the
                // functionality that depends on this permission.
            }
        }
    }

    private void exportExcel(Context context, String filePath, InventoryExcelEntity data) {
        File file = new File(filePath);
        if (!file.exists()) {
            file.mkdirs();
        }
        String excelFileName = "/checkgoods.xlsx";
        filePath = filePath + excelFileName;
        String sheetName = "demoSheetName";

        if (new File(filePath).exists()) {
            if (null == data) {
                map.putAll(getExcelData(filePath, sheetName));
            }
        } else {
            map.clear();
        }

        List<InventoryExcelEntity> demoBeanList = new ArrayList<>();
        if (data == null) {
            return;
        } else if (map.get(data.getLocation() + ";" + getGoods()) != null) {
            showMsg(getString(R.string.BarcodeInLocation_) + getLocation() + getString(R.string.LocationAlreadyScanned));
            playErrorSoundPool();
            return;
        }

        demoBeanList.add(data);


        String[] title = {getString(R.string.Barcode), getString(R.string.Location2), getString(R.string.Time)};

        ExcelUtils.saveExcel(InventoryExcelActivity.this, filePath, sheetName, title, demoBeanList);

        runOnUiThread(new Runnable() {
            @Override
            public void run() {
                printNum++;
                tv_scan_num.setText(String.format(getString(R.string.already_can_num), String.valueOf(printNum)));
                map.put(getLocation() + ";" + getGoods(), getLocation());
                if (map.size() > 0) {
                    showMsg(R.string.ScanSuccess);
                }
            }
        });
    }

    private void scanOperate(InventoryExcelEntity data) {
        if (data == null) {
            return;
        } else if (map.get(data.getLocation() + ";" + getGoods()) != null) {
            showMsg(getString(R.string.BarcodeInLocation_) + getLocation() + getString(R.string.LocationAlreadyScanned));
            playErrorSoundPool();
            return;
        }

        printNum++;
        scanList.add(data);
        if (scanList.size() == maxOnePrint) {
            printList.addAll(scanList);
            scanList.clear();
            writeExcel(filePath, printList, null);
        }
        tv_scan_num.setText(String.format(getString(R.string.already_can_num), String.valueOf(printNum)));
        map.put(getLocation() + ";" + getGoods(), getLocation());
    }

    private void scanOperate(String filePath, InventoryExcelEntity data) {
        if (data == null) {
            return;
        } else if (map.get(data.getLocation() + ";" + getGoods()) != null) {
            showMsg(getString(R.string.BarcodeInLocation_)  + getLocation() + getString(R.string.LocationAlreadyScanned));
            playErrorSoundPool();
            return;
        }

        String excelFileName = "/checkgoods.xlsx";
        filePath = filePath + excelFileName;
        String sheetName = "demoSheetName";
        String[] title = {getString(R.string.Barcode), getString(R.string.Location2), getString(R.string.Time)};

        List<InventoryExcelEntity> demoBeanList = new ArrayList<>();
        demoBeanList.add(data);

        ExcelUtils.saveExcel(InventoryExcelActivity.this, filePath, sheetName, title, demoBeanList);

        runOnUiThread(new Runnable() {
            @Override
            public void run() {
                printNum++;
                tv_scan_num.setText(String.format(getString(R.string.already_can_num), String.valueOf(printNum)));
                map.put(getLocation() + ";" + getGoods(), getLocation());

                Long currentTime = new Date().getTime();
                Log.d("跟单", "存储excel时间：" + (currentTime - Constants.currentTime));
                Constants.currentTime = currentTime;
                Log.d("跟单", "存储excel结束时间：" + currentTime);
            }
        });

    }

    private void writeExcel(String filePath, List<InventoryExcelEntity> demoBeanList, DialogInterface dialog) {
        String excelFileName = "/checkgoods.xlsx";
        filePath = filePath + excelFileName;
        String sheetName = "demoSheetName";
        String[] title = {getString(R.string.Barcode), getString(R.string.Location2), getString(R.string.Time)};

        Constants.currentTime = new Date().getTime();
        Log.d("跟单", "存储excel开始时间：" + Constants.currentTime);

        ExcelUtils.saveExcel(InventoryExcelActivity.this, filePath, sheetName, title, demoBeanList);

        runOnUiThread(new Runnable() {
            @Override
            public void run() {
                Long currentTime = new Date().getTime();
                Log.d("跟单", "存储excel时间：" + (currentTime - Constants.currentTime));
                Constants.currentTime = currentTime;
                Log.d("跟单", "存储excel结束时间：" + currentTime);
                printList.clear();
                if (null != dialog) {
                    dialog.dismiss();
                }
            }
        });
    }

    private void getOriginalDataFileSize(String filePath) {
        try {

            File file = new File(filePath);
            // 如果文件不存在则不检查文件大小
            if (!file.exists()) {
                return;
            }

            String excelFileName = "/checkgoods.xlsx";
            filePath = filePath + excelFileName;

            if (!new File(filePath).exists()) {
                return;
            }

            // 如果文件文件大小超过400K，则重命名原来文件，并重新创建文件
            double filesSize = FileUtil.getFileOrFilesSize(filePath, 2);
            if (BigDecimal.valueOf(filesSize).subtract(BigDecimal.valueOf(300d)).doubleValue() >= 0d) {
                // 重命名原来文件，并重新创建文件
                FileUtil.changeFileName(filePath);
            }
        } catch (Exception e) {
            e.printStackTrace();
            Log.e("获取文件大小", "获取失败");
        }
    }

    private void getOriginalData(String filePath) {
        File file = new File(filePath);
        if (!file.exists()) {
            file.mkdirs();
        }
        String excelFileName = "/checkgoods.xlsx";
        filePath = filePath + excelFileName;
        String sheetName = "demoSheetName";

        if (new File(filePath).exists()) {
            map.putAll(getExcelData(filePath, sheetName));
        } else {
            map.clear();
        }
    }

    private Map getExcelData(String filePath, String sheetName) {
        Map<String, String> dataMap = new HashMap<>();
        List<InventoryExcelEntity> datas = ExcelUtils.getExcel(filePath, sheetName);
        for (int pos = 0; pos < datas.size(); pos++) {
            InventoryExcelEntity item = datas.get(pos);
            dataMap.put(item.getLocation() + ";" + item.getGoods(), item.getLocation());
        }
        return dataMap;
    }

    public void requestFocusLocation() {
        et_location.postDelayed(new Runnable() {
            @Override
            public void run() {
                et_location.clearFocus();
                et_location.requestFocus();
            }
        }, 200);
    }

    public void requestFocusGoods() {
        et_goods.postDelayed(new Runnable() {
            @Override
            public void run() {
                et_goods.clearFocus();
                et_goods.requestFocus();
                et_goods.selectAll();
            }
        }, 100);
    }

    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        //监听返回键
        if ((keyCode == KeyEvent.KEYCODE_BACK)) {
            Utils utils = new Utils();
            utils.setDialogListener(this);
            utils.showAlertDialog(this, getString(R.string.Prompt), getString(R.string.ConfirmExit), getString(R.string.Is), getString(R.string.No), R.id.btn_confirmSerial);
            return false;
        }
        return super.onKeyDown(keyCode, event);
    }

    @Override
    public void comfire(int id, DialogInterface dialog) {
        super.onBackPressed();
        scanList.addAll(printList);
        writeExcel(filePath, scanList, dialog);
        dialog.dismiss();
    }

    @Override
    public boolean isPlaySoundPool() {
        return true;
    }

    public boolean getChkSaveToDb() {
        return saveToDb.isChecked();
    }
}
