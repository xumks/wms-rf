package com.jdkukarf.view;

public interface IRecyclerView extends IBaseNetView {

    void setSRLVisibility(int v);

    void setSRLEnabled(boolean b);

    void setAdapterEnableLoadMore(boolean b);

    void setOnLoadMoreListener(boolean b);

    void setSRLRefreshing(boolean b);

    void moveToPosition(int n);

    void setHintVisibility(int v);

    int getStatus();

    int getPageindex();
}
