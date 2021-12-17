package com.jdkukarf.global;

import android.annotation.TargetApi;
import android.app.Activity;
import android.os.Build;

import com.lzy.okgo.OkGo;
import com.lzy.okgo.cookie.CookieJarImpl;
import com.lzy.okgo.cookie.store.SPCookieStore;
import com.orhanobut.logger.AndroidLogAdapter;
import com.orhanobut.logger.Logger;
import com.tencent.bugly.Bugly;
import com.tencent.bugly.beta.Beta;

import java.io.IOException;
import java.util.ArrayList;
import java.util.concurrent.TimeUnit;

import androidx.multidex.MultiDexApplication;
import okhttp3.Interceptor;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

/**
 * Author: Jimmy Zhou
 * Date:   2018/11/12
 * Description:
 */
public class App extends MultiDexApplication {

    public static App instance;
    public ArrayList<Activity> activitys;
    /**
     * true表示是DeBug签名 false表示正式签名
     */
    public static boolean isDebug = false;
    public static final long TIMEOUT_SECONDS = 60;//网络请求的超时时间(秒)

    @TargetApi(Build.VERSION_CODES.JELLY_BEAN_MR2)
    @Override
    public void onCreate() {
        super.onCreate();
        //初始化okgo，并设置cookie
        OkGo.getInstance().setOkHttpClient(new OkHttpClient.Builder()
                //全局的读取超时时间
                .readTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
                //全局的写入超时时间
                .writeTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
                //全局的连接超时时间
                .connectTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
                .addInterceptor(new RedirectIntercepter(App.this))
                .cookieJar(new CookieJarImpl(new SPCookieStore(this))).build());
        //Bugly初始化
        /**
         * true表示app启动自动初始化升级模块；
         * false不好自动初始化
         * 开发者如果担心sdk初始化影响app启动速度，可以设置为false
         * 在后面某个时刻手动调用
         */
        Beta.autoInit = true;

        /**
         * true表示初始化时自动检查升级
         * false表示不会自动检查升级，需要手动调用Beta.checkUpgrade()方法
         */
        Beta.autoCheckUpgrade = true;
        Bugly.init(getApplicationContext(), "d9f422ad3c", false);

        Logger.addLogAdapter(new AndroidLogAdapter());

    }

    public App() {
        activitys = new ArrayList<Activity>();
    }

    public static App getInstance() {
        if (null == instance) {
            instance = new App();
        }
        return instance;
    }

    // 添加Activity到容器中
    public void addActivity(Activity activity) {
        if (activitys != null && activitys.size() > 0) {
            if (!activitys.contains(activity)) {
                activitys.add(activity);
            }
        } else {
            activitys.add(activity);
        }
    }

    public void close() {
        if (activitys != null && activitys.size() > 0) {
            for (Activity activity : activitys) {
                activity.finish();
            }
        }
    }

    /**
     * 云端响应头拦截器，用来配置缓存策略
     * Dangerous interceptor that rewrites the server's cache-control header.
     */
    private static final Interceptor mRewriteCacheControlInterceptor = new Interceptor() {
        @Override
        public Response intercept(Chain chain) throws IOException {
            Request request = chain.request();
            String cacheControl = request.cacheControl().toString();
            Response originalResponse = chain.proceed(request);
            return originalResponse.newBuilder()
                    .header("Cache-Control", cacheControl)
                    .removeHeader("Pragma")
                    .build();
        }
    };
}
