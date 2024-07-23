package com.jdkukarf.model.util.updateUtil;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.os.IBinder;
import android.provider.Settings;
import android.util.Log;

import androidx.annotation.Nullable;
import androidx.core.app.NotificationCompat;
import androidx.core.content.FileProvider;

import com.jdkukarf.R;
import com.jdkukarf.ui.activity.login.LoginActivity;

import java.io.File;

/**
 * Description:更新下载后台进程
 * User:
 * Date:
 * Time:
 */
public class UpdateService extends Service {

    private String apkUrl;
    private String filePath;
    private NotificationManager notificationManager;
    private Notification notification;
    String channel_id = "com.jdkukarf";
//    String channel_name = getString(R.string.DownloadNewVersion);
    String description = "/KukaAppUpdate/WMSJDC.apk";//新版本路径

    @Override
    public void onCreate() {
//        notificationManager = (NotificationManager) getSystemService(NOTIFICATION_SERVICE);
        createNotificationChannel();//Android8.0(API26)以上需要调用下列方法，但低版本由于支持库旧，不支持调用
        filePath = Environment.getExternalStorageDirectory() + getResources().getString(R.string.apkFile);
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        if (intent == null) {
            notifyUser(getString(R.string.update_download_failed), getString(R.string.update_download_failed), 0);
            stopSelf();
        }
        Log.e("apkUrl",apkUrl +"filePath"+filePath);
        apkUrl = intent.getStringExtra("apkUrl");
//        channel_id = intent.getStringExtra("channel_id");

        notifyUser(getString(R.string.update_download_start), getString(R.string.update_download_start), 0);
        startDownload();
        return super.onStartCommand(intent, flags, startId);
    }

    private void startDownload() {
        UpdateManager.getInstance().startDownloads(apkUrl, filePath, new UpdateDownloadListener() {
            @Override
            public void onStarted() {
            }

            @Override
            public void onProgressChanged(int progress, String downloadUrl) {
//                notifyUser(getString(R.string.update_download_progressing), getString(R.string.update_download_progressing), progress);
                LoginActivity.progressdialog.setProgress(progress);

            }

            @Override
            public void onFinished(float completeSize, String downloadUrl) {
                notifyUser(getString(R.string.update_download_finish), getString(R.string.update_download_finish), 100);
                stopSelf();
                LoginActivity.progressdialog.dismiss();
            }

            @Override
            public void onFailure() {
                notifyUser(getString(R.string.update_download_failed), getString(R.string.update_download_failed), 0);
                stopSelf();
                LoginActivity.progressdialog.dismiss();
            }
        });
    }

    //Android8.0(API26)以上需要调用下列方法，但低版本由于支持库旧，不支持调用
    private void createNotificationChannel() {
        String channel_name = getString(R.string.DownloadNewVersion);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            int importance = NotificationManager.IMPORTANCE_DEFAULT;
            NotificationChannel channel = new NotificationChannel(channel_id, channel_name, importance);
            channel.setDescription(description);
            notificationManager = (NotificationManager)
                    getSystemService(Context.NOTIFICATION_SERVICE);
            notificationManager.createNotificationChannel(channel);
        } else {
            notificationManager = (NotificationManager)
                    getSystemService(Context.NOTIFICATION_SERVICE);
        }

    }

    /**
     * 更新notification
     *
     * @param result
     * @param msg
     * @param progress
     */
    private void notifyUser(String result, String msg, int progress) {
        Notification notification = new NotificationCompat.Builder(getApplicationContext(), channel_id)
                .setContentTitle(getString(R.string.app_name))
                .setContentText("新版本下载")
                .setWhen(System.currentTimeMillis())
                .setSmallIcon(R.mipmap.ic_launcher)
                .setLargeIcon(BitmapFactory.decodeResource(getResources(), R.mipmap.ic_launcher))
//                .setProgress(100, progress, false)
                .setAutoCancel(true)
                .build();
        notificationManager.notify(1, notification);
        if (progress < 100) {
            PendingIntent.getActivity(this, 0, new Intent(), PendingIntent.FLAG_UPDATE_CURRENT);
        } else {
            checkintent();
        }
    }

    private void checkintent() {
        File apkFile = new File(filePath);
        //兼容8.0
        boolean installAllowed;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            installAllowed = getApplicationContext().getPackageManager().canRequestPackageInstalls();
            if (installAllowed) {
                Log.e("checkintent", installAllowed + "");
                installApk(apkFile);
            } else {
                Intent intent = new Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES, Uri.parse("package:" + getPackageName()));
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(intent);
                installApk(apkFile);
                return;
            }
        } else {
            installApk(apkFile);
        }
    }


//    /**
//     * 进入apk安装程序
//     * @return
//     */
//    private PendingIntent getContentIntent() {
//        File apkFile = new File(filePath);
//        Intent intent = new Intent(Intent.ACTION_VIEW);
//        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
//        intent.setDataAndType(Uri.parse("file://"+apkFile.getAbsolutePath()),
//                "application/vnd.android.package-archive");
//        startActivity(intent);
//        PendingIntent pendingIntent = PendingIntent.getActivity(this, 0, intent, PendingIntent.FLAG_UPDATE_CURRENT);
//        return pendingIntent;
//    }

    //安装apk，兼容7.0
    public void installApk(File file) {
        File apkFile = new File(filePath);
        if (!file.exists()) {
            return;
        }
        Intent intent = new Intent(Intent.ACTION_VIEW);
        // 由于没有在Activity环境下启动Activity,设置下面的标签   setFlags要放在addFlags之前
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        //版本在7.0以上是不能直接通过uri访问的ACTION_MANAGE_UNKNOWN_APP_SOURCES
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) { //版本>24
            //参数1 上下文, 参数2 Provider主机地址和清单文件中保持一致   参数3 共享的文件
            Uri apkUri = FileProvider.getUriForFile(getApplicationContext(), "com.jdkukarf.fileProvider", apkFile);
            //添加这一句表示对目标应用临时授权该Uri所代表的文件
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            Log.e("installApk", Build.VERSION.SDK_INT + "  版本>24  " + apkUri);
            intent.setDataAndType(apkUri, "application/vnd.android.package-archive");
        } else {
            Log.e("installApk", Build.VERSION.SDK_INT + "  版本!>24 " + apkFile.getAbsolutePath());
            intent.setDataAndType(Uri.fromFile(new File(apkFile.getAbsolutePath())), "application/vnd.android.package-archive");
        }
//        intent.setDataAndType(Uri.parse("file://" + file.toString()), "application/vnd.android.package-archive");
        startActivity(intent);
    }

    @Nullable
    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

}
