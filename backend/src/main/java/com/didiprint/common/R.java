package com.didiprint.common;

import java.util.HashMap;

public class R extends HashMap<String, Object> {
    public static R ok(Object data) {
        R r = new R();
        r.put("code", 200);
        r.put("msg", "success");
        r.put("data", data);
        return r;
    }

    public static R ok(String msg) {
        R r = new R();
        r.put("code", 200);
        r.put("msg", msg);
        return r;
    }

    public static R error(String msg) {
        R r = new R();
        r.put("code", 500);
        r.put("msg", msg);
        return r;
    }
}
