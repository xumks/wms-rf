package com.jdkukarf.widget;

import android.content.Context;
import android.content.res.TypedArray;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;

import com.jdkukarf.R;

/**
 * Created by jonny on 2022-09-21
 * 保留指定位数的小数点
 */

public class KeepDecimalEditText extends CleanEditText {
    public int DECIMAL_DIGITS = 5;//可输入小数的位数
    public int defaultDecimal = 5;//显示小数的位数
    public boolean isChangeDecimal = true;//是否转换只输入整数
    public boolean isInput = false;//是否是输入的

    /**
     * 一定一个接口
     */
    public interface ICallBack {
        public void onInputEditText(String str);
    }

    /**
     * 初始化接口变量
     */
    ICallBack icallBack = null;

    /**
     * 自定义控件的自定义事件
     *
     * @param iBack 接口类型
     */
    public void setOnInputEditText(ICallBack iBack) {
        icallBack = iBack;
    }

    public KeepDecimalEditText(Context context) {
        super(context, null);
    }

    public KeepDecimalEditText(Context context, AttributeSet attrs) {
        super(context, attrs);
        TypedArray typedArray = context.getTheme().obtainStyledAttributes(attrs, R.styleable.KeepDecimalEditText, 0, 0);
        typedArray.getIndexCount();
        typedArray.getIndex(0);
        DECIMAL_DIGITS = typedArray.getInteger(R.styleable.KeepDecimalEditText_decimal, 5);
        defaultDecimal = typedArray.getInteger(R.styleable.KeepDecimalEditText_decimal, 5);
        initOnTouchListener();
        initTextChangedListener();
    }

    public void setDECIMAL_DIGITS() {
        this.DECIMAL_DIGITS = defaultDecimal;
        isInput = false;
    }

    public void setDECIMAL_DIGITS(int DECIMAL_DIGITS) {
        this.DECIMAL_DIGITS = DECIMAL_DIGITS;
    }

    public void setDefaultDecimal(int defaultDecimal) {
        this.defaultDecimal = defaultDecimal;
        this.DECIMAL_DIGITS = defaultDecimal;
        isInput = false;
        isChangeDecimal = false;
    }

    public int getDECIMAL_DIGITS() {
        return DECIMAL_DIGITS;
    }

    public void setChangeDecimal(boolean changeDecimal) {
        isChangeDecimal = changeDecimal;
    }

    private void initTextChangedListener() {
        addTextChangedListener(new TextWatcher() {
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (s.toString().contains(".")) {
                    if (s.length() - 1 - s.toString().indexOf(".") == 0 && DECIMAL_DIGITS == 0) {
                        s = s.toString().subSequence(0, s.toString().indexOf("."));
                        setText(s);
                        setSelection(s.length());
                        return;
                    }
                    if (s.length() - 1 - s.toString().indexOf(".") > DECIMAL_DIGITS) {
                        if (DECIMAL_DIGITS == 0) {
                            s = s.toString().subSequence(0,
                                    s.toString().indexOf(".") + DECIMAL_DIGITS);
                        } else {
                            s = s.toString().subSequence(0,
                                    s.toString().indexOf(".") + DECIMAL_DIGITS + 1);
                        }
                        setText(s);
                        setSelection(s.length());
                    }
                }
                if (s.toString().trim().substring(0).equals(".")) {
                    s = "0" + s;
                    setText(s);
                    setSelection(s.length());
                }
//                if (s.toString().startsWith("0")
//                        && s.toString().trim().length() > 1) {
//                    if (DECIMAL_DIGITS == 0) {
//                        setText(s.subSequence(1, 2));
//                        setSelection(1);
//                        return;
//                    } else if (!s.toString().substring(1, s.toString().length()).equals(".")) {
//                        int tempLength = s.toString().length() < defaultDecimal?s.toString().length():defaultDecimal;
//                        setText(s.subSequence(0, tempLength));
//                        setSelection(1);
//                        return;
//                    }
//                }
                if (icallBack != null && isInput) {
                    icallBack.onInputEditText(s.toString());
                }
            }

            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void afterTextChanged(Editable s) {

            }
        });
    }

    private void initOnTouchListener() {
        setOnTouchListener(new OnTouchListener() {
            @Override
            public boolean onTouch(View view, MotionEvent motionEvent) {
                isInput = true;
                if (isChangeDecimal) {
                    DECIMAL_DIGITS = 0;
                } else {
                    DECIMAL_DIGITS = defaultDecimal;
                }
                return false;
            }
        });
    }


}
