package com.redmineapi;

import com.redmineapi.internal.RequestParam;

import java.util.ArrayList;
import java.util.List;

public final class Params {
    private List<RequestParam> list = new ArrayList<>();

    public Params add(String name, String value) {
        list.add(new RequestParam(name, value));
        return this;
    }

    public List<RequestParam> getList() {
        return list;
    }
}
