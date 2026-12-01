package com.cashgate.chobi.meishe;

import com.meicam.sdk.NvsCaptureVideoFx;
import com.meicam.sdk.NvsStreamingContext;

public class MeisheBeautyManager {

    private static NvsStreamingContext streamingContext;
    private static NvsCaptureVideoFx beautyFx;

    public static void init(NvsStreamingContext context){
        streamingContext = context;
    }

    public static void enableBeauty(String fxName){

        if(beautyFx != null){
            streamingContext.removeCaptureVideoFx(beautyFx.getIndex());
        }

        beautyFx = streamingContext.appendBuiltinCaptureVideoFx(fxName);
    }

    public static void setBeautyIntensity(float value){

        if(beautyFx != null){
            beautyFx.setFloatVal("Intensity", value);
        }

    }

}
