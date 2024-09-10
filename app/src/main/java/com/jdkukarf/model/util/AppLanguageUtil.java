package com.jdkukarf.model.util;

import android.annotation.TargetApi;
import android.content.Context;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.os.Build;
import android.os.LocaleList;
import android.text.TextUtils;
import android.util.DisplayMetrics;

import com.jdkukarf.global.Constants;

import java.util.HashMap;
import java.util.Locale;


/**
 * 切换语言管理类
 */

public class AppLanguageUtil {

    /**
     * 支持的语言集合
     */
    private static HashMap<String, Locale> mAllLanguages = new HashMap<String, Locale>() {{
        put(Constants.SystemLanguage.EN, Locale.ENGLISH);
        put(Constants.SystemLanguage.ZH, Locale.SIMPLIFIED_CHINESE);
        put(Constants.SystemLanguage.VI, new Locale("vi"));
        put(Constants.SystemLanguage.ES, new Locale("es"));
    }};


    /**
     * 改变系统语言
     * @param context 上下文
     * @param newLanguage 要设置的语言
     */
    public static void changeAppLanguage(Context context, String newLanguage) {
        Resources resources = context.getResources();
        Configuration configuration = resources.getConfiguration();

        // app locale
        Locale locale = getLocaleByLanguage(newLanguage);
        //Android 7.0以上的方法
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            configuration.setLocale(locale);
            configuration.setLocales(new LocaleList(locale));
            context.createConfigurationContext(configuration);
        }else
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN_MR1) {
            configuration.setLocale(locale);
        } else {
            configuration.locale = locale;
        }

        // updateConfiguration
        DisplayMetrics dm = resources.getDisplayMetrics();
        resources.updateConfiguration(configuration, dm);
    }

    /**
     * 判断是否支持当前语言
     * @param language 当前语言
     * @return true：是；false：否
     */
    private static boolean isSupportLanguage(String language) {
        return mAllLanguages.containsKey(language);
    }

    /**
     * 获取要设置的语言
     * @param language 要设置的语言
     * @return 语言
     */
    public static String getSupportLanguage(String language) {
        if (isSupportLanguage(language)) {
            return language;
        }

        return Constants.SystemLanguage.ZH;
    }

    /**
     * 获取指定语言的locale信息，如果指定语言不存在{@link #mAllLanguages}，返回本机语言，
     * 如果本机语言不是语言集合中的一种{@link #mAllLanguages}，返回中文
     *
     * @param language language
     * @return
     */
    public static Locale getLocaleByLanguage(String language) {
        if (isSupportLanguage(language)) {
            return mAllLanguages.get(language);
        } else {
            Locale locale =  getSysPreferredLocale();
            for (String key : mAllLanguages.keySet()) {
                if (TextUtils.equals(mAllLanguages.get(key).getLanguage(), locale.getLanguage())) {
                    return locale;
                }
            }
        }
        return Locale.SIMPLIFIED_CHINESE;
    }


    public static Context attachBaseContext(Context context, String language) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            return updateResources(context, language);
        } else {
            return context;
        }
    }


    @TargetApi(Build.VERSION_CODES.N)
   	private static Context updateResources(Context context, String language) {
        Resources resources = context.getResources();
        Locale locale = getLocaleByLanguage(language);

   		Configuration configuration = resources.getConfiguration();
   		configuration.setLocale(locale);
   		configuration.setLocales(new LocaleList(locale));
   		return context.createConfigurationContext(configuration);
   	}

    /**
     * 获取系统首选语言
     * 注意：该方法获取的是用户实际设置的不经API调整的系统首选语言
     * @return
     */
    public static Locale getSysPreferredLocale() {
        Locale locale;
        //7.0以下直接获取系统默认语言
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.N) {
            // 等同于context.getResources().getConfiguration().locale;
            locale = Locale.getDefault();
            // 7.0以上获取系统首选语言
        } else {
            /*
             * 以下两种方法等价，都是获取经API调整过的系统语言列表（可能与用户实际设置的不同）
             * 1.context.getResources().getConfiguration().getLocales()
             * 2.LocaleList.getAdjustedDefault()
             */
            // 获取用户实际设置的语言列表
            locale = LocaleList.getDefault().get(0);
        }
        return locale;
    }

    /**
     * 获取系统首选语言
     * 注意：该方法获取的是用户实际设置的不经API调整的系统首选语言
     * @return
     */
    public static Locale getSysPreferredLocale(Configuration newConfig) {
        Locale locale;
        //7.0以下直接获取系统默认语言
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.N) {
            // 等同于context.getResources().getConfiguration().locale;
            locale = newConfig.locale;
            // 7.0以上获取系统首选语言
        } else {
            /*
             * 以下两种方法等价，都是获取经API调整过的系统语言列表（可能与用户实际设置的不同）
             * 1.context.getResources().getConfiguration().getLocales()
             * 2.LocaleList.getAdjustedDefault()
             */
            // 获取用户实际设置的语言列表
            locale = newConfig.getLocales().get(0);
        }
        return locale;
    }

}
