package com.jdkukarf.global;

import android.content.Context;
import android.text.TextUtils;

import com.alibaba.fastjson.JSON;
import com.jdkukarf.R;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

import okhttp3.Interceptor;
import okhttp3.Response;
import okhttp3.ResponseBody;

public class RedirectIntercepter implements Interceptor {
    private Context context;
    public RedirectIntercepter(Context context) {
        this.context = context;
    }
    @Override
    public Response intercept(Chain chain) throws IOException {
        Response response = chain.proceed(chain.request());
        if (!TextUtils.equals(chain.request().url().toString(),response.request().url().toString())) {
            Map<String, Object> paramsMap = new HashMap<>();
            paramsMap.put("httpCode", response.code());
            paramsMap.put("returnCode", "302");
            paramsMap.put("returnMessage", context.getString(R.string.identification_has_expired));
            Response.Builder builder = response.newBuilder();
            builder.code(200);
            builder.message("OK");
            builder.body(ResponseBody.create(response.body().contentType(), JSON.toJSONString(paramsMap)));
            response = builder.build();
        }
        return response;
    }
}
