package com.jdkukarf.ui.activity.personal;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.net.http.SslError;
import android.os.Build;
import android.util.Log;
import android.view.View;
import android.webkit.SslErrorHandler;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;

import androidx.annotation.RequiresApi;

import com.jdkukarf.R;
import com.jdkukarf.model.base.BaseActivity;

import butterknife.BindView;

public class WebViewActivity extends BaseActivity {

    @BindView(R.id.webview)
    WebView webview;
    String remark;
    String Web;

    @Override
    protected int initContentView() {
        return R.layout.activity_webview;
    }

    @Override
    protected void initView() {
        setToolBarTitle(getString(R.string.KnowledgeBase));
        webview.setWebViewClient(new WebViewClient() {
            @RequiresApi(api = Build.VERSION_CODES.LOLLIPOP)
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                String url = request.getUrl().toString();
                if (url.startsWith("http:") || url.startsWith("https:")) {
                    webview.loadUrl(url);
                    return false;
                } else {
                    Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
                    startActivity(intent);
                    return true;
                }
            }
        });
    }

    @Override
    protected void initData() {
        remark = getIntent().getStringExtra("remark");
        Web = getIntent().getStringExtra("Web");
        if (Web != null) {
            webview.setWebViewClient(new WebViewClient() {
                //重写此方法，查看浏览器内部跳转
                public boolean shouldOverrideUrlLoading(WebView v, String u) {
                    String urlStr = u;
                    Log.i(String.valueOf(WebViewActivity.this), urlStr);
                    if (u == null) {
                        return false;
                    }
                    try {
                        if (u.startsWith("aaa://") || u.startsWith("aaa://") ) {
                            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(Web));
                            startActivity(intent);
                            return true;
                        }
                    } catch (Exception e) {
                        return false;
                    }
                    v.loadUrl(u);
                    return true;
                }

                @Override
                public void onPageFinished(WebView view, String u) {
                    super.onPageFinished(view, Web);
//                loadingWindow.dismiss();
                }

                public void onReceivedSslError(WebView view, SslErrorHandler handler, SslError error) {
                    handler.cancel(); //默认的处理方式，WebView变成空白页
//                handler.process();//接受证书
//                handleMessage(Message msg);// 其他处理
                }

            });
            webview.loadUrl(Web);
        } else {
            webview.setVisibility(View.GONE);
        }
    }

    @Override
    protected void setListener() {

    }

    public static void toWebViewActivity(Activity activity, String remark, String Web) {
        activity.startActivity(new Intent(activity, WebViewActivity.class)
                .putExtra("remark", remark)
                .putExtra("Web", Web));
    }

    @Override
    protected void onResume() {
        super.onResume();


    }

    /**
     * 加载html标签
     *
     * @param bodyHTML
     * @return
     */
    private String getHtmlData(String bodyHTML) {
        String head = "<head>" +
                "<meta name=\"viewport\" content=\"width=device-width, initial-scale=1.0, user-scalable=no\"> " +
                "<style>img{max-width: 100%; width:auto; height:auto!important;}</style>" +
                "</head>";
        return "<html>" + head + "<body>" + bodyHTML + "</body></html>";
    }


}
