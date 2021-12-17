package com.jdkukarf.widget;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.os.Bundle;
import android.view.Display;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.TextView;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.jdkukarf.R;
import com.jdkukarf.model.entity.ItemEntity;
import com.jdkukarf.ui.adapter.Adapter_ListSelect;

import java.util.ArrayList;
import java.util.List;

import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

public class ListSelectDialog extends Dialog implements View.OnClickListener {
    int layoutRes;// 布局文件
    Context context;
    /**
     * 确定按钮
     **/
    private Button confirmBtn;
    /**
     * 取消按钮
     **/
    private Button cancelBtn;
    /**
     * 对话框消息标题
     **/
    private String title = "";
    /**
     * 对话框消息内容
     **/
    private List<ItemEntity> list;
    private BaseQuickAdapter.OnItemClickListener itemClickListener;

    public ListSelectDialog(Context context) {
        super(context);
        this.context = context;
    }

    /**
     * 自定义布局的构造方法
     *
     * @param context
     * @param resLayout
     */
    public ListSelectDialog(Context context, int resLayout) {
        super(context);
        this.context = context;
        this.layoutRes = resLayout;
    }

    /**
     * 自定义主题及布局的构造方法
     *
     * @param context
     * @param theme
     * @param resLayout
     */
    public ListSelectDialog(Context context, int theme, int resLayout) {
        super(context, theme);
        this.context = context;
        this.layoutRes = resLayout;
    }

    public ListSelectDialog(Context context, String title, List<ItemEntity> list) {
        super(context, R.style.dialogStyle);
        this.context = context;
        this.layoutRes = R.layout.layout_list;
        this.title = title;
        this.list = list;
    }

    public ListSelectDialog(Context context, String title, List<ItemEntity> list, int resLayout) {
        super(context, R.style.dialogStyle);
        this.context = context;
        this.layoutRes = resLayout;
        this.title = title;
        this.list = list;
    }

    public void setItemClickListener(BaseQuickAdapter.OnItemClickListener listener) {
        this.itemClickListener = listener;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        this.setContentView(layoutRes);

        RecyclerView recyclerView = (RecyclerView) findViewById(R.id.recyclerview);
        recyclerView.addItemDecoration(new DividerGridItemDecoration(context, 1));
        GridLayoutManager lyoutManager = new GridLayoutManager(context, 1);
        Adapter_ListSelect adapter = new Adapter_ListSelect(R.layout.item_text, context);
        recyclerView.setAdapter(adapter);
        recyclerView.setLayoutManager(lyoutManager);
        adapter.setNewData(new ArrayList<Object>(list));

        adapter.setOnItemClickListener(new BaseQuickAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(BaseQuickAdapter adapter, View view, int position) {
                itemClickListener.onItemClick(adapter, view, position);
            }
        });

        if (!this.title.equals("")) {
            TextView lblTitle = (TextView) findViewById(R.id.textViewTitle);
            lblTitle.setText(this.title);
        }

        Window dialogWindow = this.getWindow();
        //dialogWindow.setBackgroundDrawable(context.getResources().getDrawable(R.drawable.corners_bg));
        /*
         * 将对话框的大小按屏幕大小的百分比设置
         */
        WindowManager m = ((Activity) context).getWindowManager();
        Display d = m.getDefaultDisplay(); // 获取屏幕宽、高用
        WindowManager.LayoutParams p = dialogWindow.getAttributes(); // 获取对话框当前的参数值
        //p.height = (int) (d.getHeight() * 0.5); // 高度设置为屏幕的0.6
        p.width = (int) (d.getWidth() * 0.8); // 宽度设置为屏幕的0.65
        dialogWindow.setAttributes(p);

        adapter.notifyDataSetChanged();
    }

    @Override
    public void onClick(View v) {

        switch (v.getId()) {

        }
    }

//	@Override
//	public void show(){
//
//		 
//		 super.show();
//	}
}