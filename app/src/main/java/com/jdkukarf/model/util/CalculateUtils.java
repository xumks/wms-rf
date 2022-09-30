package com.jdkukarf.model.util;

import android.text.TextUtils;

import com.jdkukarf.model.response.PackageConfigsBean;

import java.text.DecimalFormat;
import java.util.List;

/**
 * Created by jonny on 2022-09-20
 * 计算工具类
 */
public class CalculateUtils {

    //保留五位小数
    public static String keepTwoDecimal(double data) {
        return new DecimalFormat("#0.00000").format(data);
    }

    //获取件的数量
    public static Double getPieceCount(Double currentCount, List<PackageConfigsBean> packageConfigsBeen) {
        int pieceUom = 1;
        for (PackageConfigsBean packageConfigsBean : packageConfigsBeen) {
            if ("EA".equals(packageConfigsBean.getPackageCode())) {
                pieceUom = packageConfigsBean.getContainerValue();
            }
        }
        return currentCount / pieceUom;
    }

    //字符串转换成double类型
    public static Double stringToDouble(String value) {
        if (TextUtils.isEmpty(value)) {
            return 0d;
        }
        Double result = 0d;
        try {
            result = Double.valueOf(value);
        } catch (Exception e) {

        }
        return result;
    }

    public static String controlDecimal(String data) {
        if (TextUtils.isEmpty(data)) {
            return "";
        }
        if (data.contains(".")) {

        }
        return data;
    }

    //保留五位小数
    public static String keepDecimal(double data, int decimalNumber) {
        String pattern = "#0";
        if (decimalNumber > 0) {
            pattern += ".";
            for (int decimalPos = 0; decimalPos < decimalNumber; decimalPos++) {
                pattern += "0";
            }
        }
        return new DecimalFormat(pattern).format(data);
    }
}
