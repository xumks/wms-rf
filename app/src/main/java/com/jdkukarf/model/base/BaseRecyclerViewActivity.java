package com.jdkukarf.model.base;

import android.graphics.Color;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.jdkukarf.presenter.BasePresenter;
import com.jdkukarf.view.IRecyclerView;

import java.util.ArrayList;

import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

/**
 * Author: Jimmy Zhou
 * Date:   2018/11/12
 * Description:
 */
public abstract class BaseRecyclerViewActivity<T extends BasePresenter> extends BaseActivity
        implements IRecyclerView, SwipeRefreshLayout.OnRefreshListener, BaseQuickAdapter.RequestLoadMoreListener {

    public int status = 1;
    public int pageindex = 1;
    public RecyclerView mRecyclerView;
    public BaseQuickAdapter adapter;
    public GridLayoutManager layoutManager;
    public ArrayList<Object> listData = new ArrayList<Object>();
    public T presenter;
    public SwipeRefreshLayout mSwipeRefreshLayout;

    protected abstract SwipeRefreshLayout getSwipeRefreshLayout();

    protected abstract RecyclerView getRecyclerView();

    protected abstract T getPresenter();

    protected abstract BaseQuickAdapter getAdapter();

    /**
     * 初始化控件
     */
    protected void initView() {
        adapter = getAdapter();
        presenter = getPresenter();
        mRecyclerView = getRecyclerView();
        mSwipeRefreshLayout = getSwipeRefreshLayout();
        mRecyclerView.setAdapter(adapter);
        layoutManager = new GridLayoutManager(this, 1);
//        layoutManager.setOrientation(LinearLayoutManager.HORIZONTAL);//设置左右划
        mRecyclerView.setLayoutManager(layoutManager);
        mSwipeRefreshLayout.setColorSchemeColors(Color.rgb(47, 223, 189));
    }

    /**
     * 初始化数据
     */
    protected abstract void initData();

    /**
     * 设置监听
     */
    protected void setListener() {
        mSwipeRefreshLayout.setOnRefreshListener(this);
        adapter.setOnLoadMoreListener(this, mRecyclerView);
    }


    @Override
    public void setOnLoadMoreListener(boolean b) {
        if (b) {
            adapter.setOnLoadMoreListener(this, mRecyclerView);
        } else {
            adapter.setOnLoadMoreListener(null, mRecyclerView);
        }
    }

    @Override
    public void moveToPosition(int n) {
        int firstItem = layoutManager.findFirstVisibleItemPosition();
        int lastItem = layoutManager.findLastVisibleItemPosition();
        if (n <= firstItem) {
            mRecyclerView.scrollToPosition(n);
        } else if (n <= lastItem) {
            int top = mRecyclerView.getChildAt(n - firstItem).getTop();
            mRecyclerView.scrollBy(0, top);
        } else {
            mRecyclerView.scrollToPosition(n);
        }

    }

    public void onRefresh() {
        pageindex = 1;
        listData.clear();
        presenter.loadData();
        adapter.disableLoadMoreIfNotFullPage();
    }

    public void onLoadMoreRequested() {
        setSRLEnabled(false);
        pageindex++;
        presenter.loadData();
    }

    @Override
    public void setSRLVisibility(int v) {
        mSwipeRefreshLayout.setVisibility(v);
    }

    @Override
    public void setSRLEnabled(boolean b) {
        mSwipeRefreshLayout.setEnabled(b);
    }

    @Override
    public void setAdapterEnableLoadMore(boolean b) {
        adapter.setEnableLoadMore(b);
    }

    @Override
    public void setSRLRefreshing(boolean b) {
        mSwipeRefreshLayout.setRefreshing(b);
    }

    @Override
    public int getStatus() {
        return status;
    }

    @Override
    public int getPageindex() {
        return pageindex;
    }

}
