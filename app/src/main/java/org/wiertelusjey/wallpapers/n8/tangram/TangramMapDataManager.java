package org.wiertelusjey.wallpapers.n8.tangram;

import android.content.Context;

import org.wiertelusjey.wallpapers.n8.common.TextResourceReader;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;

/** Positions of the parts in the big texture. The original reads them with Gson. */
public class TangramMapDataManager {
    private final Context context;
    private TangramMapJsonModel data;

    public TangramMapDataManager(Context context) {
        this.context = context;
    }

    public TangramMapModel getFrame(String filename) {
        for (Object frame : data.frames) {
            if (((TangramMapModel) frame).filename.equals(filename)) return (TangramMapModel) frame;
        }
        return null;
    }

    public TangramMapJsonModel loadData(int resourceId) {
        if (data != null) return data;
        try {
            JSONObject json = new JSONObject(TextResourceReader.readTextFileFromResource(context, resourceId));
            TangramMapJsonModel model = new TangramMapJsonModel();
            model.meta = new TangramMapMetaModel();
            model.meta.size = rect(json.getJSONObject("meta").getJSONObject("size"));
            model.frames = new ArrayList<>();
            JSONArray frames = json.getJSONArray("frames");
            for (int i = 0; i < frames.length(); i++) {
                JSONObject frame = frames.getJSONObject(i);
                TangramMapModel part = new TangramMapModel();
                part.filename = frame.getString("filename");
                part.rotated = frame.optBoolean("rotated");
                part.frame = rect(frame.getJSONObject("frame"));
                model.frames.add(part);
            }
            data = model;
            return data;
        } catch (JSONException e) {
            throw new IllegalStateException(e); // part of the APK
        }
    }

    private static TangramMapFrameModel rect(JSONObject json) {
        TangramMapFrameModel rect = new TangramMapFrameModel();
        rect.x = (float) json.optDouble("x", 0);
        rect.y = (float) json.optDouble("y", 0);
        rect.w = (float) json.optDouble("w", 0);
        rect.h = (float) json.optDouble("h", 0);
        return rect;
    }
}
