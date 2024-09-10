package com.jdkukarf.model.util;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.SharedPreferences.Editor;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.res.AssetManager;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Matrix;
import android.os.Build;
import android.os.Bundle;
import android.preference.PreferenceManager;
import android.provider.Settings;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.Toast;

import com.alibaba.fastjson.JSON;
import com.jdkukarf.R;
import com.jdkukarf.global.Constants;
import com.jdkukarf.model.entity.DataEntity;
import com.jdkukarf.view.interfaces.AlertDialogListener;
import com.orhanobut.logger.Logger;

import org.apache.http.message.BasicNameValuePair;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.Serializable;
import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;

import static com.jdkukarf.ui.activity.workbench.picking.NumberPickingComfireActivity.TAG;

public class Utils {
    private static AlertDialogListener dialogListener;

    public void setDialogListener(AlertDialogListener dialogListener) {
        Utils.dialogListener = dialogListener;
    }

    private static Toast toast;

    public static void showLongToast(Context context, int pMsg) {
        if (toast != null) {
            toast.cancel();
        }
        toast = Toast.makeText(context, pMsg, Toast.LENGTH_LONG);
        toast.show();
    }

    public static void showLongToast(Context context, String pMsg) {
        if (toast != null) {
            toast.cancel();
        }
        toast = Toast.makeText(context, pMsg, Toast.LENGTH_LONG);
        toast.show();
    }

    public static void showShortToast(Context context, int pMsg) {
        if (toast != null) {
            toast.cancel();
        }
        toast = Toast.makeText(context, pMsg, Toast.LENGTH_SHORT);
        toast.show();
    }

    public static void showShortToast(Context context, String pMsg) {
        if (toast != null) {
            toast.cancel();
        }
        toast = Toast.makeText(context, pMsg, Toast.LENGTH_SHORT);
        toast.show();
    }

    public static String getTime(Date date) {
        //可根据需要自行截取数据显示
        @SuppressLint("SimpleDateFormat") SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        return format.format(date);
    }

    /**
     * *把自定义的布局文件转成Bitmap
     */
    public static Bitmap view2Bitmap(View view) {
        view.setDrawingCacheEnabled(true);
        view.measure(
                View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED),
                View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED));
        view.layout(0, 0, view.getMeasuredWidth(), view.getMeasuredHeight());
        view.buildDrawingCache();
        view.setDrawingCacheBackgroundColor(Color.WHITE);
        //获取到图片，这样就可以添加到Map上

        return Bitmap.createBitmap(view.getDrawingCache());
    }

    /**
     * *把自定义的布局文件转成Bitmap
     */
    public static Bitmap view2BitmapRotate90(View view) {
        view.setDrawingCacheEnabled(true);
        view.measure(
                View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED),
                View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED));
        view.layout(0, 0, view.getMeasuredWidth(), view.getMeasuredHeight());
        view.buildDrawingCache();
        view.setDrawingCacheBackgroundColor(Color.WHITE);

        // 获取这个图片的宽和高
        float width = view.getDrawingCache().getWidth();
        float height = view.getDrawingCache().getHeight();

        Matrix matrix = new Matrix();

        // 设置缩放
        matrix.postScale(770 / width, 470 / height);

        // 设置旋转角度
        matrix.postRotate(90);

        Bitmap bitmap = Bitmap.createBitmap(view.getDrawingCache(), 0, 0, view.getDrawingCache().getWidth(),
                view.getDrawingCache().getHeight(), matrix, true);
        view.setDrawingCacheEnabled(false);
        return bitmap;
    }

    public static Bitmap loadBitmapFromView(View v) {
        if (v == null) {
            return null;
        }
        Bitmap screenshot;
        screenshot = Bitmap.createBitmap(v.getWidth(), v.getHeight(), Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(screenshot);
        c.translate(-v.getScrollX(), -v.getScrollY());
        v.draw(c);
        return screenshot;
    }

    /**
     * 判断用户是否开启定位
     */
    public static boolean isLocationEnabled(Activity activity) {
        int locationMode = 0;
        String locationProviders;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.KITKAT) {
            try {
                locationMode = Settings.Secure.getInt(activity.getContentResolver(), Settings.Secure.LOCATION_MODE);
            } catch (Settings.SettingNotFoundException e) {
                e.printStackTrace();
                return false;
            }
            return locationMode != Settings.Secure.LOCATION_MODE_OFF;
        } else {
            locationProviders = Settings.Secure.getString(activity.getContentResolver(), Settings.Secure.LOCATION_PROVIDERS_ALLOWED);
            return !TextUtils.isEmpty(locationProviders);
        }
    }

    /**
     * 读取系统时间
     */
    public static String getSystemDateTime() {
        @SuppressLint("SimpleDateFormat") SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        Date curDate = new Date(System.currentTimeMillis());// 获取当前时间
        return formatter.format(curDate);
    }

    public static int compareDate(String DATE1, String DATE2) {
        @SuppressLint("SimpleDateFormat") DateFormat df = new SimpleDateFormat("yyyy-MM-dd");
        try {
            Date dt1 = df.parse(DATE1);
            Date dt2 = df.parse(DATE2);// 1472214480000 1472214480000
            if (dt1.getTime() > dt2.getTime()) {
                return 1;
            } else if (dt1.getTime() < dt2.getTime()) {
                return -1;
            } else {
                return 0;
            }
        } catch (Exception exception) {
            exception.printStackTrace();
        }
        return 0;
    }

    /**
     * 打开Activity
     */
    public static void start_ActivityForResult(Activity activity, Class<?> cls, int code,
                                               BasicNameValuePair... name) {
        Intent intent = new Intent();
        intent.setClass(activity, cls);
        if (name != null)
            for (int i = 0; i < name.length; i++) {
                intent.putExtra(name[i].getName(), name[i].getValue());
            }
        activity.startActivityForResult(intent, code);
        activity.overridePendingTransition(R.anim.push_left_in,
                R.anim.push_left_out);

    }

    /**
     * 打开Activity
     */
    public static void start_Activity(Activity activity, Class<?> cls,
                                      BasicNameValuePair... name) {
        Intent intent = new Intent();
        intent.setClass(activity, cls);
        if (name != null)
            for (int i = 0; i < name.length; i++) {
                intent.putExtra(name[i].getName(), name[i].getValue());
            }
        activity.startActivity(intent);
        activity.overridePendingTransition(R.anim.push_left_in,
                R.anim.push_left_out);

    }

    //获取二维码中的序列号
    public static String getSerialNum(String serialNum) {
        String serialNo = "";            //序列号的值
        String[] serialNums = serialNum.split(";");
        for (String str : serialNums) {
            if (str.contains("(04)")) {
                serialNo = str.substring(str.indexOf(")") + 1);
                break;
            } else if (str.contains("(07)")) {
                for (String str1 : serialNums) {
                    if (str1.contains("(01)")) {
                        serialNo = str1.substring(str1.indexOf(")") + 1);
                        serialNo = serialNo.replace("*", "x").toUpperCase();
                    } else if (str1.contains("(07)")) {
                        serialNo = serialNo + str1.substring(str1.indexOf(")") + 1);
                    } else if (str1.contains("(05)")) {
                        serialNo = serialNo + str1.substring(str1.indexOf(")") + 1);
                    }
                }
                break;
            } else if (str.contains("(09)")) {
                for (String str1 : serialNums) {
                    if (str1.contains("(09)")) {
                        serialNo = str1.substring(str1.indexOf(")") + 1);
                    } else if (str1.contains("(05)")) {
                        serialNo = serialNo + str1.substring(str1.indexOf(")") + 1);
                    }
                }
                break;
            } else {
                serialNo = serialNum;
            }
        }
        return serialNo.trim();
    }

    //获取商品编码(生产代码)
    public static String getProductCode(String serialNum) {
        String productCode = "";             //商品编码
        String[] serialNums = serialNum.split(";");
        for (String str : serialNums) {
            if (str.contains("(01)")) {
                try {
                    productCode = str.substring(str.indexOf(")") + 1);
                } catch (Exception e) {
                    productCode = str.substring(str.indexOf(")") + 1, str.indexOf("(", 2));
                }
                productCode = productCode.replace("*", "x").toUpperCase();
                return productCode;
            }
        }
        return serialNum.trim();
    }

    //获取序列号中的工单号(生产代码)
    public static String getWorkCode(String serialNum) {
        String workCode = "";             //序列号的值
        String[] serialNums = serialNum.split(";");
        for (String str : serialNums) {
            if (str.contains("(09)")) {
                try {
                    workCode = str.substring(str.indexOf(")") + 1);
                } catch (Exception e) {
                    workCode = str.substring(str.indexOf(")") + 1, str.indexOf("(", 2));
                }
                return workCode;
            }
        }
        return workCode.trim();
    }

    //获取序列号中的流水号
    public static String getTransitionNum(String serialNum) {
        String transitionNum = "";             //序列号的值
        String[] serialNums = serialNum.split(";");
        for (String str : serialNums) {
            if (str.contains("(05)")) {
                try {
                    transitionNum = str.substring(str.indexOf(")") + 1);
                } catch (Exception e) {
                    transitionNum = str.substring(str.indexOf(")") + 1, str.indexOf("(", 2));
                }
                return transitionNum;
            }
        }
        return transitionNum.trim();
    }

    //获取序列号中的番号
    public static String getModelNo(String serialNum) {
        String modelNo = "";             //序列号的值
        String[] serialNums = serialNum.split(";");
        for (String str : serialNums) {
            if (str.contains("(02)")) {
                try {
                    modelNo = str.substring(str.indexOf(")") + 1);
                } catch (Exception e) {
                    modelNo = str.substring(str.indexOf(")") + 1, str.indexOf("(", 2));
                }
                return modelNo;
            }
        }
        return modelNo.trim();
    }

    //获取序列号中的批号
    public static String getLotNum(String serialNum) {
        String lotNum = "";            //序列号的值
        String[] serialNums = serialNum.split(";");
        for (String str : serialNums) {
            if (str.contains("(06)")) {
                try {
                    lotNum = str.substring(str.indexOf(")") + 1);
                } catch (Exception e) {
                    lotNum = str.substring(str.indexOf(")") + 1, str.indexOf("(", 2));
                }
                return lotNum;
            }
        }
        return lotNum.trim();
    }

    //获取序列号中的数量
    public static Double getGoodsQuantity(String serialNum) {
        Double goodsQuantity = 0.0;            //序列号的值
        String[] serialNums = serialNum.split(";");
        for (String str : serialNums) {
            if (str.contains("(03)")) {
                try {
                    String qtyStr = str.substring(str.indexOf(")") + 1);
                    if (TextUtils.isEmpty(qtyStr)) {
                        goodsQuantity = 1.0;
                    } else {
                        goodsQuantity = Double.valueOf(str.substring(str.indexOf(")") + 1));
                    }
                } catch (Exception e) {
                    goodsQuantity = Double.valueOf(str.substring(str.indexOf(")") + 1, str.indexOf("(", 2)));
                }
                return goodsQuantity;
            }
        }
        return goodsQuantity;
    }

    public static boolean chkGoodsQuantityIsNumber(String serialNum) {
        Double goodsQuantity = 0.0;            //序列号的值
        String[] serialNums = serialNum.split(";");
        for (String str : serialNums) {
            if (str.contains("(03)")) {
                try {
                    String qtyStr = str.substring(str.indexOf(")") + 1);
                    if (TextUtils.isEmpty(qtyStr)) {
                        goodsQuantity = 1.0;
                    } else {
                        goodsQuantity = Double.valueOf(str.substring(str.indexOf(")") + 1));
                    }
                } catch (Exception e) {
                    try {
                        goodsQuantity = Double.valueOf(str.substring(str.indexOf(")") + 1, str.indexOf("(", 2)));
                    } catch (Exception ex) {
                        return false;
                    }
                }
                return true;
            }
        }
        return false;
    }

    /**
     * 打开Activity,传递对象
     */
    public static void start_Activity(Activity activity, Class<?> cls, String key, Serializable value) {
        Intent intent = new Intent();
        intent.setClass(activity, cls);
        Bundle bundle = new Bundle();
        bundle.putSerializable(key, value);
        intent.putExtras(bundle);
        activity.startActivity(intent);
        activity.overridePendingTransition(R.anim.push_left_in,
                R.anim.push_left_out);

    }

    /**
     * 打开Activity,传递对象,传递内容
     */
    public static void start_Activity(Activity activity, Class<?> cls, String key, Serializable value,
                                      BasicNameValuePair... name) {
        Intent intent = new Intent();
        intent.setClass(activity, cls);
        Bundle bundle = new Bundle();
        bundle.putSerializable(key, value);
        if (name != null) {
            for (BasicNameValuePair basicNameValuePair : name) {
                bundle.putSerializable(basicNameValuePair.getName(), basicNameValuePair.getValue());
            }
        }
        intent.putExtras(bundle);
        activity.startActivity(intent);
        activity.overridePendingTransition(R.anim.push_left_in,
                R.anim.push_left_out);

    }

    //获取一个BasicNameValuePair对象
    public static BasicNameValuePair getBasicNameValuePair(String key, int value) {
        return new BasicNameValuePair(key, String.valueOf(value));
    }

    //获取一个BasicNameValuePair对象
    public static BasicNameValuePair getBasicNameValuePair(String key, String value) {
        return new BasicNameValuePair(key, value);
    }

    /**
     * 移除SharedPreference
     */
    public static void RemoveValue(Context context, String key) {
        Editor editor = getSharedPreference(context).edit();
        editor.remove(key);
        boolean result = editor.commit();
        if (!result) {
            Logger.e("Remove Shared", "save " + key + " failed");
        }
    }

    private static SharedPreferences getSharedPreference(Context context) {
        return PreferenceManager.getDefaultSharedPreferences(context);
    }

    /**
     * 获取SharedPreference 值
     */
    public static String getValue(Context context, String key) {
        return getSharedPreference(context).getString(key, "");
    }

    public static Boolean getBooleanValue(Context context, String key) {
        return getSharedPreference(context).getBoolean(key, false);
    }

    public static void putBooleanValue(Context context, String key, boolean bl) {
        Editor edit = getSharedPreference(context).edit();
        edit.putBoolean(key, bl);
        edit.apply();
    }

    public static void putStringValue(Context context, String key, String value) {
        Editor edit = getSharedPreference(context).edit();
        edit.putString(key, value);
        edit.apply();
    }

    public static String getStringValue(Context context, String key) {
        return getSharedPreference(context).getString(key, "");
    }

    public static int getIntValue(Context context, String key) {
        return getSharedPreference(context).getInt(key, 0);
    }

    public static long getLongValue(Context context, String key, long default_data) {
        return getSharedPreference(context).getLong(key, default_data);
    }

    public static boolean putLongValue(Context context, String key, Long value) {
        Editor editor = getSharedPreference(context).edit();
        editor.putLong(key, value);
        return editor.commit();
    }

    public static Boolean hasValue(Context context, String key) {
        return getSharedPreference(context).contains(key);
    }

    /**
     * 设置SharedPreference 值
     */
    public static boolean putValue(Context context, String key, String value) {
        value = value == null ? "" : value;
        Editor editor = getSharedPreference(context).edit();
        editor.putString(key, value);
        return editor.commit();
    }

    /**
     * 设置SharedPreference 值
     */
    public static boolean putIntValue(Context context, String key, int value) {
        Editor editor = getSharedPreference(context).edit();
        editor.putInt(key, value);
        return editor.commit();
    }

    /**
     * 计算相差的小时
     */
    public static float getTimeDifferenceHour(String starTime, String endTime) {
        float hour1 = 0;
        @SuppressLint("SimpleDateFormat") SimpleDateFormat dateFormat = new SimpleDateFormat("HH:mm:ss");

        try {
            Date parse = dateFormat.parse(starTime);
            Date parse1 = dateFormat.parse(endTime);

            long diff = parse1.getTime() - parse.getTime();
            String string = Long.toString(diff);

            float parseFloat = Float.parseFloat(string);

            hour1 = parseFloat / (60 * 60 * 1000);
        } catch (ParseException e) {
            e.printStackTrace();
        }
        return hour1;

    }

    /**
     * 通过时间格式获取星期几
     *
     * @param str 例：2017-03-23
     */
    public static String stringToWeek(String str) {
        String[] weekOfDays = {"周日", "周一", "周二", "周三", "周四", "周五", "周六"};
        @SuppressLint("SimpleDateFormat") DateFormat format = new SimpleDateFormat("yyyy-MM-dd");
        int week = 0;
        try {
            // Fri Feb 24 00:00:00 CST 2012
            Date date = format.parse(str);
            Calendar calendar = Calendar.getInstance();
            if (date != null) {
                calendar.setTime(date);
            }
            week = calendar.get(Calendar.DAY_OF_WEEK) - 1;
            if (week < 0) {
                week = 0;
            }
        } catch (ParseException e) {
            e.printStackTrace();
        }
        return weekOfDays[week];
    }

    /**
     * 获取传入时间与当前时间的天数差
     *
     * @param date 例：2017-03-23
     */
    public static int getDayNumberfromNow(String date) {
        int numebr = 0;
        try {
            Calendar calendar = Calendar.getInstance();

            @SuppressLint("SimpleDateFormat") DateFormat format = new SimpleDateFormat("yyyy-MM-dd");
            Date dateNow = format.parse(getNetTimeYMD());
            calendar.setTime(dateNow);
            int yearNow = calendar.get(Calendar.YEAR);
            int monthNow = calendar.get(Calendar.MONTH) + 1;
            int dayNow = calendar.get(Calendar.DAY_OF_MONTH);

            Date dateNew = format.parse(date);
            calendar.setTime(dateNew);
            int monthNew = calendar.get(Calendar.MONTH) + 1;
            int dayNew = calendar.get(Calendar.DAY_OF_MONTH);

            numebr = (monthNew - monthNow) * getMonthDays(getNetTimeYMD()) + (dayNew - dayNow);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return numebr;
    }

    /**
     * 获取该月最大天数
     */
    private static int getMonthDays(String date) {
        Calendar cal = Calendar.getInstance();

        //设置date
        SimpleDateFormat oSdf = new SimpleDateFormat("", Locale.ENGLISH);
        oSdf.applyPattern("yyyy-MM-dd");
        try {
            cal.setTime(oSdf.parse(date));
        } catch (ParseException e) {
            e.printStackTrace();
        }
        //开始用的这个方法获取实际月的最大天数
        return cal.getActualMaximum(Calendar.DAY_OF_MONTH);
    }

    /**
     * 获取北京时间
     *
     * @return 返回时分秒
     */
    public static String getNetTime() {
        @SuppressLint("SimpleDateFormat") SimpleDateFormat dff = new SimpleDateFormat("HH:mm:ss");
        dff.setTimeZone(TimeZone.getTimeZone("GMT+08"));
        return dff.format(new Date());
    }

    /**
     * 获取北京时间
     *
     * @return 返回时分秒
     */
    public static String getNetTimeYMDHMS() {
        @SuppressLint("SimpleDateFormat") SimpleDateFormat dff = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        dff.setTimeZone(TimeZone.getTimeZone("GMT+08"));
        return dff.format(new Date());
    }

    /**
     * 获取北京时间
     *
     * @return 返回年月日
     */
    public static String getNetTimeYMD() {
        @SuppressLint("SimpleDateFormat") SimpleDateFormat dff = new SimpleDateFormat("yyyy-MM-dd");
        dff.setTimeZone(TimeZone.getTimeZone("GMT+08"));
        return dff.format(new Date());
    }

    /**
     * 获取版本号
     *
     * @return 当前应用的版本号名称
     */
    public static String getVersionName(Context context) {
        try {
            PackageManager manager = context.getPackageManager();
            PackageInfo info = manager.getPackageInfo(context.getPackageName(), 0);
            return info.versionName;
        } catch (Exception e) {
            e.printStackTrace();
            return "";
        }
    }

    /**
     * 获取版本号
     *
     * @return 当前应用的版本号
     */
    public static int getVersionCode(Context context) {
        try {
            PackageManager manager = context.getPackageManager();
            PackageInfo info = manager.getPackageInfo(context.getPackageName(), 0);
            return info.versionCode;
        } catch (Exception e) {
            e.printStackTrace();
            return 0;
        }
    }

    /**
     * 获取应用名称
     *
     * Hyl
     * @param context
     * @return
     */
    public static String getApplicationId(Context context) {
        try {
            PackageManager manager = context.getPackageManager();
            PackageInfo info = manager.getPackageInfo(context.getPackageName(), 0);
            return info.packageName;
        } catch (Exception e) {
            e.printStackTrace();
            return "";
        }
    }

    public static void showAlertDialog(Context context, String title, String message, String comfire, String cancle, final int id) {
        AlertDialog.Builder builder = new AlertDialog.Builder(context);
        builder.setTitle(title);
        builder.setMessage(message);
        builder.setCancelable(false);
        if (!TextUtils.isEmpty(comfire)) {
            builder.setPositiveButton(comfire, new DialogInterface.OnClickListener() {
                @Override
                public void onClick(DialogInterface dialog, int which) {
                    dialogListener.comfire(id, dialog);
                }
            });
        }

        if (!TextUtils.isEmpty(cancle)) {
            builder.setNegativeButton(cancle, new DialogInterface.OnClickListener() {
                @Override
                public void onClick(DialogInterface dialog, int which) {
                    dialogListener.cancle(id, dialog);
                }
            });
        }
        builder.create().show();
    }

    public static String getJson(Context context, String fileName) {
        StringBuilder stringBuilder = new StringBuilder();
        try {
            AssetManager assetManager = context.getAssets();
            BufferedReader bf = new BufferedReader(new InputStreamReader(assetManager.open(fileName)));
            String line;
            while ((line = bf.readLine()) != null) {
                stringBuilder.append(line);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return stringBuilder.toString();
    }

    public static String getNewWorkCode(Context context, String oldWorkCode, long startTime) {
        String jsonData = getJson(context, "workcode.json");
        String newWorkCode = oldWorkCode;
        if (JSON.parseObject(jsonData).get(oldWorkCode) != null) {
            newWorkCode = JSON.parseObject(jsonData).get(oldWorkCode).toString();
        }
        Log.d(TAG, "工单转换时间：" + (new Date().getTime() - startTime));
        return newWorkCode;
    }

    public static String getNewInput(Context context, String oldInput) {
        long startTime = new Date().getTime();
        String workCode = "";             //序列号的值
        String newInput = oldInput;             //输入值
        String[] serialNums = oldInput.split(";");
        for (String str : serialNums) {
            if (str.contains("(09)")) {
                try {
                    workCode = str.substring(str.indexOf(")") + 1);
                } catch (Exception e) {
                    workCode = str.substring(str.indexOf(")") + 1, str.indexOf("(", 2));
                }
                newInput = oldInput.replace(workCode, getNewWorkCode(context, workCode, startTime));
            }
        }

        return newInput;
    }

    public static String getProjectId(Context context) {//仓库编码
        DataEntity dataEntity = JSON.parseObject(Utils.getStringValue(context, Constants.USER), DataEntity.class);
        return dataEntity.getDefaultWareHouseCode();
    }

    public static String getDefaultWareHouseId(Context context) {//仓库id
        DataEntity dataEntity = JSON.parseObject(Utils.getStringValue(context, Constants.USER), DataEntity.class);
        return dataEntity.getDefaultWareHouseId();
    }

    public static void showLog(String tag, String content) {
        Log.d(tag, content + new Date().getTime());
    }

    /**
     * 去除 字符串收尾的 特殊的Unicode [ "\uFEFF" ]
     * csv 文件可能会带有该编码
     * @param str
     * @return
     */
    public static String specialUnicode(String str){
        if (str.startsWith("\uFEFF")){
            str = str.replace("\uFEFF", "");
        }else if (str.endsWith("\uFEFF")){
            str = str.replace("\uFEFF","");
        }
        return str;
    }

    // strTime要转换的string类型的时间，formatType要转换的格式yyyy-MM-dd HH:mm:ss//yyyy年MM月dd日
    // HH时mm分ss秒，
    // strTime的时间格式必须要与formatType的时间格式相同
    public static Date stringToDate(String strTime, String formatType) throws ParseException {
        SimpleDateFormat formatter = new SimpleDateFormat(formatType);
        Date date = null;
        date = formatter.parse(strTime);
        return date;
    }

    /**
     * 检查序列号是否存在多个01，02
     * @param serialNum
     * @return
     */
    public static String checkBarcode(String serialNum) {
        if (!TextUtils.isEmpty(serialNum)) {
            if (serialNum.contains("(01)")) {
                if (checkIsRepeat(serialNum, "(01)")) {
                    return "二维码中(01)不能重复";
                }
            }

            if (serialNum.contains("(02)")) {
                if (checkIsRepeat(serialNum, "(02)")) {
                    return "二维码中(02)不能重复";
                }
            }

            if (serialNum.contains("(04)")) {
                if (checkIsRepeat(serialNum, "(04)")) {
                    return "二维码中(04)不能重复";
                }
            }

            if (serialNum.contains("(09)")) {
                if (checkIsRepeat(serialNum, "(09)")) {
                    return "二维码中(09)不能重复";
                }
            }
        }
        return null;
    }

    public static boolean checkIsRepeat(String str, String target) {
        int count = 0;
        int index = 0;
        while ((index = str.indexOf(target, index)) != -1) {
            count++;
            index += target.length();
        }

        if (count > 1) {
            return true;
        }

        return false;
    }
}
