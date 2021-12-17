package com.jdkukarf.model.util;

import android.content.Context;
import android.content.res.AssetFileDescriptor;
import android.media.AudioManager;
import android.media.SoundPool;
import android.os.Build;
import android.util.Log;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;


/**
 * Author: Jimmy Zhou
 * Date:   2019/06/24
 * Description:使用单例模式解决：
 * #6202 java.lang.RuntimeException
 * Could not read input channel file descriptors from parcel.
 * android.view.InputChannel.nativeReadFromParcel(Native Method)
 */
public class SoundPoolUtil {

    private static SoundPoolUtil soundPoolUtil;
    private static SoundPool soundPool;
    private static List<AssetFileDescriptor> FileDescriptors;

    private SoundPoolUtil() {

        FileDescriptors = new ArrayList<>();
        if (android.os.Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            soundPool = new SoundPool.Builder().build();
        } else {
            soundPool = new SoundPool(10, AudioManager.STREAM_MUSIC, 100);
        }
    }

    /**
     * 单例模式
     *
     * @return
     */
    public static SoundPoolUtil newInstance() {
        if (soundPoolUtil == null) {
            soundPoolUtil = new SoundPoolUtil();
        }
        //清除soundpool资源，防止加载超过300次后没声音
        if (soundPool != null) {
            soundPool.release();
            if (android.os.Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                soundPool = new SoundPool.Builder().build();
            } else {
                soundPool = new SoundPool(10, AudioManager.STREAM_MUSIC, 5);
            }
        }
        return soundPoolUtil;

    }

    /**
     * 播放声音
     *
     * @param resid   资源id
     * @param context 上下文对象
     */
    public void playSoundPool(int resid, Context context) {

        try {

            AssetFileDescriptor afd = context.getResources().openRawResourceFd(resid);
            final int soundid = soundPool.load(afd, 1);
            FileDescriptors.add(afd);
            soundPool.setOnLoadCompleteListener(new SoundPool.OnLoadCompleteListener() {
                @Override
                public void onLoadComplete(SoundPool soundPool, int sampleId, int status) {
                    soundPool.play(soundid, 1, 1, 0, 0, 1f);
                    Log.w("sound_play", soundid + "");
                    soundPool.unload(soundid);
                }
            });
        } catch (Exception e) {
            e.printStackTrace();
        }

    }

    //释放FD资源，防止出现句柄超过1024泄露
    public void releaseFileDescriptor() {
        for (AssetFileDescriptor item : FileDescriptors) {
            try {
                //释放FileDescriptor句柄
                item.close();
                item = null;
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        //清空列表
        FileDescriptors.clear();
    }
}