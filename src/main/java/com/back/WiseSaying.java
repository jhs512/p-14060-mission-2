package com.back;

import org.json.simple.JSONObject;

import java.util.LinkedHashMap;
import java.util.Map;

public class WiseSaying {
    int id;
    String content;
    String author;

    public WiseSaying(){

    }

    public WiseSaying(int id, String content, String author) {
        this.id = id;
        this.content = content;
        this.author = author;
    }

    public JSONObject jsonObject(){
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("id", this.id);
        jsonObject.put("content", this.content);
        jsonObject.put("author", this.author);
        return jsonObject;
    }

    public static WiseSaying fromJsonObject(JSONObject jsonObject) {
        WiseSaying wiseSaying = new WiseSaying();
        wiseSaying.id = ((Long) jsonObject.get("id")).intValue();
        wiseSaying.content = (String) jsonObject.get("content");
        wiseSaying.author = (String) jsonObject.get("author");
        return wiseSaying;
    }


}
