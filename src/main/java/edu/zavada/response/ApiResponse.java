package edu.zavada.response;

import java.util.List;

public class ApiResponse<M extends BaseMetaData, T> {
    private M meta;
    private List<T> data;

    public ApiResponse() {
    }

    public ApiResponse(M meta, List<T> data) {
        this.meta = meta;
        this.data = data;
    }

    public M getMeta() { return meta; }
    public void setMeta(M meta) { this.meta = meta; }
    public List<T> getData() { return data; }
    public void setData(List<T> data) { this.data = data; }
}
