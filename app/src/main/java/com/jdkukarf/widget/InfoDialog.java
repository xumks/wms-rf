package com.jdkukarf.widget;

import android.app.Dialog;
import android.content.Context;
import android.content.DialogInterface;
import android.os.Bundle;
import android.view.View;
import android.view.Window;
import android.widget.Button;
import android.widget.TextView;

import com.jdkukarf.R;


public class InfoDialog extends Dialog implements View.OnClickListener {
	int layoutRes;// 布局文件
	Context context;
	/** 确定按钮 **/
	private Button confirmBtn;
	/** 取消按钮 **/
	private Button cancelBtn;
	/** 对话框消息标题 **/
	private String title="";
	/** 对话框消息内容 **/
	private String content="";
	/** 确定按钮文本 **/
	private String confirmButtonText= "确定";
	/** 取消按钮文本 **/
	private String cancelButtonText= "取消";
	
	private boolean cancelViible=true;
	
	private OnClickListener cancelButtonClickListener;
	private OnClickListener confirmButtonClickListener;

	public InfoDialog(Context context) {
		super(context);
		this.context = context;
	}

	/**
	 * 自定义布局的构造方法
	 * 
	 * @param context
	 * @param resLayout
	 */
	public InfoDialog(Context context, int resLayout) {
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
	public InfoDialog(Context context, int theme, int resLayout) {
		super(context, theme);
		this.context = context;
		this.layoutRes = resLayout;
	}
	
	public InfoDialog(Context context, String title, String content){
		super(context, R.style.dialogStyle);
		this.context = context;
		this.layoutRes = R.layout.layout_dialog;
		this.title = title;
		this.content = content;
	}
	
	public void setCancelButtonClickListener(OnClickListener listener){
		this.cancelButtonClickListener = listener;
	}
	
	public void setConfirmButtonClickListener(OnClickListener listener){
		this.confirmButtonClickListener = listener;
	}
	
	public void setConfirmButtonText(String text){
		confirmButtonText = text;
	}
	
	public void setCancelButtonText(String text){
		cancelButtonText = text;
	}
	
	public void setCancelButtonVisible(boolean value){
		cancelViible = value;
	}
	
	public void setTitle(String text){
		title = text;
	}
	
	public void setContent(String text){
		content = text;
	}
	
	public void setViewGone(){
		cancelBtn.setVisibility(View.GONE);
	}

	@Override
	protected void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		this.setContentView(layoutRes);
		
		Window win = this.getWindow();
		
/*	    WindowManager m =((Activity)context).getWindowManager();
        Display d = m.getDefaultDisplay(); 
        WindowManager.LayoutParams p = win.getAttributes(); 
        p.width = (int) (d.getWidth() * 0.8); 
        win.setAttributes(p);*/
		
		// 根据id在布局中找到控件对象
		confirmBtn = (Button) findViewById(R.id.confirm_btn);
		cancelBtn = (Button) findViewById(R.id.cancel_btn);
		
		confirmBtn.setText(this.confirmButtonText);
		cancelBtn.setText(this.cancelButtonText);
		
		cancelBtn.setVisibility(cancelViible? View.VISIBLE: View.GONE);
		
		// 设置按钮的文本颜色
		confirmBtn.setTextColor(0xff1E90FF);
		cancelBtn.setTextColor(0xff1E90FF);
		
		// 为按钮绑定点击事件监听器
		confirmBtn.setOnClickListener(this);
		cancelBtn.setOnClickListener(this);
		
		if(!this.title.equals("")){
			TextView lblTitle =  (TextView) findViewById(R.id.lblTitle1);
			lblTitle.setText(this.title);
		}
		
		if(!this.content.equals("")){
			TextView lblContent =  (TextView) findViewById(R.id.lblContent);
			lblContent.setText(this.content);
		}
	}

	@Override
	public void onClick(View v) {
		
		switch(v.getId()){
		case R.id.confirm_btn:
			this.confirmButtonClickListener.onClick(this, DialogInterface.BUTTON_POSITIVE);
			break;
		case R.id.cancel_btn:
			this.cancelButtonClickListener.onClick(this, DialogInterface.BUTTON_POSITIVE);
			break;
		}
	}
}